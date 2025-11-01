package uk.lset.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "password")
public class RegisterNewUser {

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 256, message = "Password must be between 8 and 256 characters" )
    @Schema(description = "User password", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @NotBlank @Email(message = "Email is required")
    @Email(message = "Invalid email")
    @Schema(example = "user@example.com", description = "User email address")
    private String email;

    @NotBlank(message = "First name is required")
    @Schema(description = "User first name")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "User last name")
    @Size(max = 50)
    private String lastName;
}
