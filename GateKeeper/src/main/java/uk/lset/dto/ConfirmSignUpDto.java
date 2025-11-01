package uk.lset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString(exclude = "code")
public class ConfirmSignUpDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    @Schema(example = "user@example.com", description = "User email address")
    private String email;

    @NotBlank(message = "Code is required")
    @Pattern(regexp = "\\d{6}", message = "Code must be 6 digits")
    @Schema(example = "123456", accessMode = Schema.AccessMode.WRITE_ONLY, description = "One Time confirmation code")
    private String code;


    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase();
    }

    public void setCode(String code) {
        this.code = code == null ? null : code.trim();
    }

}
