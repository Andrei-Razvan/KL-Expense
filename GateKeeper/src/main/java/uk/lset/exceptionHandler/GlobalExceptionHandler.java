package uk.lset.exceptionHandler;


import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomErrorResponse> validationExceptionsHandle(MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->errors.put(error.getField(), error.getDefaultMessage()));

        logger.warn("Validation Errors: {} -> {}",request.getRequestURI(), errors);
        CustomErrorResponse customErrorResponse = CustomErrorResponse.builder()
                .message("Validation failed")
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();
        
        return ResponseEntity.badRequest().body(customErrorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CustomErrorResponse> handleGenericException(Exception exception, HttpServletRequest request) {
        CustomErrorResponse customErrorResponse = CustomErrorResponse.builder()
                .message(exception.getMessage())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(customErrorResponse);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<CustomErrorResponse> noHandlerFoundExceptionHandler(NoHandlerFoundException exception, HttpServletRequest request) {
        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Requested resource not found")
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .status(HttpStatus.NOT_FOUND.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<CustomErrorResponse> handleNoResourceFound(NoResourceFoundException exception, HttpServletRequest request) {
        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Requested resource not found")
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .status(HttpStatus.NOT_FOUND.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(InvalidKeyException.class)
    public ResponseEntity<CustomErrorResponse> handleInvalidKey(InvalidKeyException exception, HttpServletRequest request) {
        Map<String, String> errors = Map.of("password", exception.getLocalizedMessage());
        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Validation failed")
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }


    //USERNAME EXISTS
    @ExceptionHandler(UsernameExistsException.class)
    public ResponseEntity<CustomErrorResponse> usernameExists(UsernameExistsException exception, HttpServletRequest request) {
        Map<String, String> errors = Map.of("email", "Validation failed ");
        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Validation failed")
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .status(HttpStatus.CONFLICT.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }


    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<CustomErrorResponse> handleNoResourceFound(BadRequestException exception, HttpServletRequest request) {
        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Registration failed")
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }


    //invalid password
    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<CustomErrorResponse> handleInvalidPassword(InvalidPasswordException exception, HttpServletRequest request) {
        Map<String, String> errors = Map.of("password", "Password does not meet policy requirements.");
        logger.warn("AWS Cognito error: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null ? exception.awsErrorDetails().errorCode(): "InvalidPasswordException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Registration failed")
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }


    //invalid parameters
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<CustomErrorResponse> handleInvalidParameter(InvalidParameterException  exception, HttpServletRequest request) {
        Map<String, String> errors = Map.of("invalid parameters", "Invalid parameters");

        logger.warn("AWS Cognito error: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null ? exception.awsErrorDetails().errorCode(): "InvalidParameterException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getLocalizedMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Registration failed")
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    //too many request exception, limitExceeded
    @ExceptionHandler({TooManyRequestsException.class , LimitExceededException.class})
    public ResponseEntity<CustomErrorResponse> handleTooManyRequests(AwsServiceException exception, HttpServletRequest request) {
        Map<String, String> errors = Map.of("too many requests", "Too many requests");

        logger.warn("AWS Cognito error: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null ? exception.awsErrorDetails().errorCode(): "TooManyRequestsException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        int retryAfter = 60;
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Too many requests")
                .error(HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase())
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(errors)
                .build();

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .headers(headers)
                .body(errorResponse);
    }

    //secretHash error
    @ExceptionHandler(NoSuchAlgorithmException.class)
    public ResponseEntity<CustomErrorResponse> handleNoSuchAlgorithm(NoSuchAlgorithmException exception, HttpServletRequest request) {

        logger.error("Setup error at :{}, error: {}", request.getRequestURI(), exception.getLocalizedMessage(), exception);

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Internal error")
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    //Cognito error
    @ExceptionHandler(CognitoIdentityProviderException.class)
    public ResponseEntity<CustomErrorResponse> handleCognitoException(CognitoIdentityProviderException exception, HttpServletRequest request) {
        logger.error("Unexpected Cognito error code: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "unknown",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Unknown error. Try again later")
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    //code mismatch confirm signup
    @ExceptionHandler(CodeMismatchException.class)
    public ResponseEntity<CustomErrorResponse> handleCodeMismatch(CodeMismatchException exception, HttpServletRequest request) {
        logger.warn("AWS Cognito error: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "Unknown",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Invalid verification code. Try again !")
                .error(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase())
                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(Map.of("Code", "Invalid verification code."))
                .build();

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse);
    }

    //expired verification code
    @ExceptionHandler(ExpiredCodeException.class)
    public ResponseEntity<CustomErrorResponse> handleExpiredCodeException(ExpiredCodeException exception, HttpServletRequest request) {
        logger.warn("AWS Cognito error: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "Unknown",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Verification code expired. Request another one !")
                .error(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase())
                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(Map.of("Code", "Verification code expired. Request another one !"))
                .build();

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse);
    }

    //user not found !
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<CustomErrorResponse> handleUserNotFoundException(UserNotFoundException exception, HttpServletRequest request) {
        logger.warn("AWS warn: {}, status: {}, requestId: {}, path: {}, reason: {}",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "UserNotFoundException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("If an account with this email exists, the process will continue.")
                .error(HttpStatus.ACCEPTED.getReasonPhrase())
                .status(HttpStatus.ACCEPTED.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(errorResponse);
    }


    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<CustomErrorResponse> handleNotAuthorizedException(NotAuthorizedException exception, HttpServletRequest request) {
        logger.warn("AWS warn: {}, status: {}, requestId: {}, path: {}, ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "NotAuthorizedException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI());

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("If an account with this email exists, the process will continue.")
                .error(HttpStatus.ACCEPTED.getReasonPhrase())
                .status(HttpStatus.ACCEPTED.value())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(errorResponse);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<CustomErrorResponse> handleResourceNotFoundException(ResourceNotFoundException exception, HttpServletRequest request) {
        logger.warn("AWS warn: {}, status: {}, requestId: {}, path: {}, reason: {} ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "ResourceNotFoundException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Resource not found.")
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .status(HttpStatus.NOT_FOUND.value())
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC))
                .path(request.getRequestURI())
                .fieldErrors(Map.of("tenant", "Tenant not found"))
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UserNotConfirmedException.class)
    public ResponseEntity<CustomErrorResponse> handleUserNotConfirmed (UserNotConfirmedException exception, HttpServletRequest request) {
        logger.warn("AWS warn: {}, status: {}, requestId: {}, path: {}, reason: {} ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "UserNotConfirmedException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Account not confirmed. Please verify your email before signing in!")
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .status(HttpStatus.CONFLICT.value())
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC))
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(PasswordResetRequiredException.class)
    public ResponseEntity<CustomErrorResponse> handlePasswordResetRequiredException(PasswordResetRequiredException exception, HttpServletRequest request) {
        logger.warn("AWS warn: {}, status: {}, requestId: {}, path: {}, reason: {} ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "PasswordResetRequiredException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Password reset required")
                .error("PASSWORD_RESET_REQUIRED")
                .status(HttpStatus.FORBIDDEN.value())
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC))
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler(InvalidUserPoolConfigurationException.class)
    public ResponseEntity<CustomErrorResponse> handleInvalidUserPoolConfigurationException(InvalidUserPoolConfigurationException exception, HttpServletRequest request) {
        logger.error("AWS error: {}, status: {}, requestId: {}, path: {}, reason: {} ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "IDENTITY_PROVIDER_MISCONFIGURED",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Identity provider misconfigured")
                .error("IDENTITY_PROVIDER_MISCONFIGURED")
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC))
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }


    @ExceptionHandler(InternalErrorException.class)
    public ResponseEntity<CustomErrorResponse> handleInternalErrorException(InternalErrorException exception, HttpServletRequest request) {
        logger.error("AWS error: {}, status: {}, requestId: {}, path: {}, reason: {} ",
                exception.awsErrorDetails() != null? exception.awsErrorDetails().errorCode(): "InternalErrorException",
                exception.statusCode(),
                exception.requestId(),
                request.getRequestURI(),
                awsMessageFormat(exception.getMessage()));

        CustomErrorResponse errorResponse = CustomErrorResponse.builder()
                .message("Internal Server Error")
                .error("Internal error")
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC))
                .path(request.getRequestURI())
                .fieldErrors(null)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }



    private String awsMessageFormat(String awsErrorDetails) {
        if (awsErrorDetails == null) return null;
        return awsErrorDetails.replaceAll("\\s*\\(Service:.*\\)\\s*$", "").trim();
    }
}
