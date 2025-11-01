package uk.lset.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateFieldAccount {

    @NotBlank(message = "Account name is required")
    @Size(min = 3, max = 30, message = "Name between 3 and 30 characters")
    private String updateName;


    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "[A-Z]{3}$", message = "Currency must be a 3-letter code")
    private String updateCurrency;

    @NotNull(message = "Null is not allowed")
    private BigDecimal updateSold;
}
