package uk.lset.request;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class SetInactiveRequest {

    @NotNull
    Boolean active;
}
