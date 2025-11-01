package uk.lset.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor

public class InactiveUserRequest {

    @NotBlank
    private int id;

    @NotNull
    private String firstName;

    @NotNull
    private String lastName;

    @NotBlank
    private int roleTypeId;

    @NotBlank
    private int companyId;

    @NotNull
    private String email;

    @NotNull
    private String username;

    @NotNull
    private Boolean active;

}
