package uk.lset.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.dto.AssignUserToGroupDto;
import uk.lset.dto.ConfirmSignUpDto;
import uk.lset.dto.RegisterNewUser;
import uk.lset.dto.RegisterResponse;
import uk.lset.service.AuthService;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authorization controller", description = "APIs for user login and registration.")
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping( path = "/register", consumes = "application/json", produces = "text/plain")
    @Operation(summary = "User registration endpoint",  description = "Endpoint for securely creating and registering new users in the system")
    @ApiResponses({
        @ApiResponse(
                responseCode ="200",
                description = "User registered successfully",
                content = @Content(mediaType = "application/json")
        ),
         @ApiResponse(
                 responseCode = "400",
                 description = "Validation failed",
                 content = @Content(mediaType = "application/json")
         ),
         @ApiResponse(
                 responseCode = "409",
                 description = "Validation failed",
                 content = @Content(mediaType = "application/json")
         )
    })
    public ResponseEntity<Map<String, Object>>userRegister(@Valid @RequestBody(required = false) RegisterNewUser newUser) throws BadRequestException, InvalidKeyException, NoSuchAlgorithmException {
        RegisterResponse registerResponse = authService.registerUser(newUser);
        Map<String,Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("data", registerResponse);

        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }


    @PostMapping(path = "/confirm-signup")
    public ResponseEntity<String> confirmSignUp(@Valid @RequestBody ConfirmSignUpDto confirmSignUpDto) throws  InvalidKeyException, NoSuchAlgorithmException {
        authService.confirmUserSignUp(confirmSignUpDto.getEmail(), confirmSignUpDto.getCode() );
        return ResponseEntity.ok("User confirmation successfully");
    }

    @PostMapping(path = "/adminUserToGroup")
    public ResponseEntity<String> assignUserToGroup(@Valid @RequestBody AssignUserToGroupDto assignUserToGroupDto) throws NoSuchAlgorithmException, InvalidKeyException {
        authService.adminAssignUserToGroup(assignUserToGroupDto.getUsername(), assignUserToGroupDto.getGroupName());
        return ResponseEntity.ok("User assignment successfully");
    }



//    @PostMapping(value = "/login")
//    @Operation(summary = "User login endpoint", description = "Secure API for authenticating users and initiating authorized sessions.")
//    public ResponseEntity<LoginResponse> userLogin(@Valid @RequestBody LoginRequest loginRequest) {
//        try {
//            LoginResponse loginResponse = authService.login(loginRequest.getEmail(), loginRequest.getPassword());
//            return ResponseEntity.ok(loginResponse);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
//        }
//    }
}
