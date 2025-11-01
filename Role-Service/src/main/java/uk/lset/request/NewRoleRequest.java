package uk.lset.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class NewRoleRequest {

    @NotEmpty(message = "Role name is required")
    private String name;
}
