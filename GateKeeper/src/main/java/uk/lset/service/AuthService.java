package uk.lset.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpResponse;
import uk.lset.dto.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

import static org.apache.logging.log4j.util.Strings.isBlank;

@Service
public class AuthService {

    Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final CognitoIdentityProviderClient cognitoClient;

    public AuthService(CognitoIdentityProviderClient cognitoClient) {
        this.cognitoClient = cognitoClient;
    }

    @Value("${aws.cognito.clientId}")
    private String cognitoClientId;

    @Value("${aws.cognito.userPoolId}")
    private String userPoolId;

    @Value("${aws.cognito.clientSecret}")
    private String userPoolClientSecret;


    public RegisterResponse registerUser(RegisterNewUser registerNewUser) throws InvalidKeyException, NoSuchAlgorithmException {
        try {

            SignUpRequest signUpRequest = SignUpRequest.builder()
                    .clientId(cognitoClientId)
                    .secretHash(calculateSecretHash(registerNewUser.getEmail(), cognitoClientId, userPoolClientSecret))
                    .username(registerNewUser.getEmail())
                    .password(registerNewUser.getPassword())
                    .userAttributes(
                            AttributeType.builder().name("email").value(registerNewUser.getEmail()).build(),
                            AttributeType.builder().name("given_name").value(registerNewUser.getFirstName()).build(),
                            AttributeType.builder().name("family_name").value(registerNewUser.getLastName()).build()
                    )
                    .build();


            SignUpResponse signUpResponse = cognitoClient.signUp(signUpRequest);
            CodeDeliveryDetailsType code = signUpResponse.codeDeliveryDetails();
            logger.info("Registered user: {} " , registerNewUser.getEmail());

            return new RegisterResponse(
                    signUpResponse.userConfirmed(),
                    code != null ? code.destination() : null,
                    code != null? code.deliveryMediumAsString() : null
            );

        } catch (UsernameExistsException exception) {
            logger.warn("SignUp failed for {}", hideEmail(registerNewUser.getEmail()));
            throw exception;
        } catch (InvalidPasswordException exception) {
            logger.warn("SignUp failed - Password does not meet policy requirements for {}", hideEmail(registerNewUser.getEmail()));
            throw exception;
        } catch (InvalidParameterException exception) {
            logger.warn("SignUp failed - invalid parameters for {}", hideEmail(registerNewUser.getEmail()));
            throw exception;
        } catch (TooManyRequestsException exception ) {
            logger.warn("SignUp failed - too many requests for {}", hideEmail(registerNewUser.getEmail()));
            throw exception;
        } catch (NoSuchAlgorithmException exception) {
            logger.error("Secret hash algorithm missing for user {}", hideEmail(registerNewUser.getEmail()));
            throw exception;
        } catch (CognitoIdentityProviderException | InvalidKeyException exception) {
            logger.error("Cognito error during registration for {}", hideEmail(registerNewUser.getEmail()), exception);
            throw exception;
        }
    }


    public void confirmUserSignUp(String email, String code) throws NoSuchAlgorithmException, InvalidKeyException {
        try {
            ConfirmSignUpRequest confirmSignUpRequest = ConfirmSignUpRequest.builder()
                    .clientId(cognitoClientId)
                    .username(email)
                    .confirmationCode(code)
                    .secretHash(calculateSecretHash(email, cognitoClientId, userPoolClientSecret))
                    .build();

            cognitoClient.confirmSignUp(confirmSignUpRequest);
            logger.info("User {} successfully confirmed", hideEmail(email));

        } catch (CodeMismatchException exception) {
            logger.warn("Code mismatch for user {}. Try again: ", hideEmail(email), exception);
            throw exception;
        } catch (ExpiredCodeException exception) {
            logger.warn("Expired code for user {}. Resend the code",  hideEmail(email), exception);
            throw exception;
        } catch (UserNotFoundException exception) {
            logger.warn("User not found : {}",  hideEmail(email), exception);
            throw exception;
        } catch (NotAuthorizedException exception) {
            logger.warn("User already confirmed : {}", hideEmail(email), exception);
            throw  exception;
        } catch (CognitoIdentityProviderException exception) {
            logger.warn("Unexpected error. Try again later", exception);
           throw exception;
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            logger.warn("Secret hash algorithm missing for user {}", hideEmail(email), exception);
            throw exception;
        }


        try {
            AdminAddUserToGroupRequest addUserToGroupRequest = AdminAddUserToGroupRequest.builder()
                    .userPoolId(userPoolId)
                    .username(email)
                    .groupName("USER")
                    .build();
            cognitoClient.adminAddUserToGroup(addUserToGroupRequest);
            logger.info("User {} successfully added to group", email);
        } catch (ResourceNotFoundException exception) {
            logger.warn("Group does not exist : {} (user {}) ", "USER",  hideEmail(email), exception);
            throw exception;
        } catch (UserNotFoundException exception) {
            logger.warn("User {} not found when adding to group : {}",  hideEmail(email), "USER", exception);
            throw exception;
        } catch (CognitoIdentityProviderException exception) {
            logger.warn("Cognito error during adding {} to group : {}",  hideEmail(email), "USER", exception);
            throw exception;
        }
    }


    public void adminAssignUserToGroup(String email, String groupName) throws NoSuchAlgorithmException, InvalidKeyException {
        try {
            AdminAddUserToGroupRequest addUserToGroupRequest = AdminAddUserToGroupRequest.builder()
                    .userPoolId(userPoolId)
                    .username(email)
                    .groupName(groupName)
                    .build();
            cognitoClient.adminAddUserToGroup(addUserToGroupRequest);
            logger.info("User {} successfully added to group: {}", email,groupName);
        } catch (ResourceNotFoundException exception) {
            logger.warn("Group does not exist : {} (user {}) ",groupName,  hideEmail(email), exception);
            throw exception;
        } catch (UserNotFoundException exception) {
            logger.warn("User {} not found when adding to group : {}",  hideEmail(email), "USER", exception);
            throw exception;
        } catch (CognitoIdentityProviderException exception) {
            logger.warn("Cognito error during adding {} to group : {}",  hideEmail(email), "USER", exception);
            throw exception;
        }
    }

    public LoginResponse login(String email, String password) throws NoSuchAlgorithmException, InvalidKeyException {
        if (email == null || isBlank(email) || password == null || isBlank(password)) {
            return LoginResponse.error("Invalid request");
        }


        Map<String, String> userParams = new HashMap<>();
        userParams.put("USERNAME", email);
        userParams.put("PASSWORD", password);
        userParams.put("SECRET_HASH", calculateSecretHash(email, cognitoClientId, userPoolClientSecret));


        AdminInitiateAuthRequest request = AdminInitiateAuthRequest.builder()
                .userPoolId(userPoolId)
                .clientId(cognitoClientId)
                .authFlow(AuthFlowType.ADMIN_NO_SRP_AUTH)
                .authParameters(userParams)
                .build();
        try {

            AdminInitiateAuthResponse response = cognitoClient.adminInitiateAuth(request);

            AuthenticationResultType authenticationResult = response.authenticationResult();
            if (authenticationResult == null) {
                return LoginResponse.error("Authentication incomplete");
            }
            Tokens tokens = Tokens.builder()
                    .idToken((authenticationResult.idToken()))
                    .accessToken(authenticationResult.accessToken())
                    .refreshToken(authenticationResult.refreshToken())
                    .build();
            return LoginResponse.success(tokens);

        } catch (NotAuthorizedException | UserNotFoundException | UserNotConfirmedException exception) {//*
            logger.warn("Sign in failed. Try again");
            throw exception;
        } catch (PasswordResetRequiredException exception) {
            logger.warn("Password reset required. Try again");
            throw exception;
        } catch (TooManyRequestsException | LimitExceededException exception) {
            logger.warn("Too many requests. Try again");
            throw exception;
        } catch (InvalidParameterException exception) {
            logger.warn("Invalid request. Try again");
            throw exception;
        } catch (ResourceNotFoundException exception) {
            logger.warn("Resource not found.");
            throw exception;
        } catch (InvalidUserPoolConfigurationException exception) {
            logger.error("Identity provider misconfigured. Try again");
            throw exception;
        } catch (InternalErrorException exception) {
            logger.error("Internal error. Try again");
            throw exception;
        } catch (CognitoIdentityProviderException exception) {
            logger.error("Unknown error. Try again");
            throw exception;
        }
    }





//    public LoginResponse newPasswordRequiredResponse (String email, String oldPassword, String newPassword, String session, String secretHash) {
//        Map<String,String> responses = new HashMap<>();
//        responses.put("USERNAME", email);
//        responses.put("PASSWORD", oldPassword);
//        responses.put("NEW PASSWORD", newPassword);
//        if (secretHash != null && !secretHash.isBlank()) responses.put("SECRET_HASH", secretHash);
//
//        AdminRespondToAuthChallengeRequest request = AdminRespondToAuthChallengeRequest.builder()
//                .challengeName(String.valueOf(RequiredActionType.NEW_PASWORD_REQUIRED))
//                .clientId(cognitoClientId)
//                .userPoolId(userPoolId)
//                .session(session)
//                .challengeResponses(responses)
//                .build();
//
//        try {
//            AdminRespondToAuthChallengeResponse response = cognitoClient.adminRespondToAuthChallenge(request);
//            AuthenticationResultType authenticationResult = response.authenticationResult();
//            Tokens t = Tokens.builder()
//                    .idToken(authenticationResult.idToken())
//                    .accessToken(authenticationResult.accessToken())
//                    .refreshToken(authenticationResult.refreshToken())
//                    .build();
//            return LoginResponse.success(t);
//        } catch (Exception e) {
//            return mapException(e);
//        }
//    }

//        return new LoginResponse(
//                response.authenticationResult().idToken(),
//                response.authenticationResult().accessToken(),
//                response.authenticationResult().refreshToken()
//        );

    

    public static String calculateSecretHash(String username, String clientId, String clientSecret ) throws NoSuchAlgorithmException, InvalidKeyException {
        final String HMAC_SHA256_ALGORITHM = "HmacSHA256";
        SecretKeySpec signingKey = new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256_ALGORITHM);
        Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
        mac.init(signingKey);
        String message = username + clientId;
        byte[] rawHmac = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        return java.util.Base64.getEncoder().encodeToString(rawHmac);
    }

    public static String hideEmail(String email) {
        if (email == null || !email.contains("@")) return email;
        String[] parts = email.split("@", 2);
        String firstPart = parts[0];
        String maskEmail = firstPart.length() <=1 ? "*" : (firstPart.charAt(0) + "***");

        return maskEmail + "@" + parts[1];
    }

    private boolean validPassword(String password) {
        if(password == null) return false;
        if(password.length() < 8) return false;

        boolean upper = false;
        boolean lower = false;
        boolean digit = false;
        boolean special = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if(Character.isLowerCase(c)) lower = true;
            else if(Character.isDigit(c)) digit = true;
            else if("!@#$%^&*()_+-=[]{}|;:'\",.<>?/`~".indexOf(c) >=0 ) special = true;
        }
        return upper && lower && digit && special;
    }
}
