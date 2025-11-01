package uk.lset.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class NewUserRequest {

    @NotBlank(message = "User first name is required")
    private String firstName;

    @NotBlank(message = "User surname is required")
    private String lastName;

    @NotBlank(message = "User e-mail is required")
    @Email
    private String email;

//    @NotNull(message = "Company id is required")
    private int newCompanyId;

//    @NotNull(message = "Role Type is required")
    private int newRoleType;

    @NotBlank()
    private Boolean verifiedEmail;

    private String username;

}
