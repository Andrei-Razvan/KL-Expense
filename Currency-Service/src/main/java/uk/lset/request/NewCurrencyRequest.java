package uk.lset.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import uk.lset.entities.CurrencyCodes;

@Getter @Setter
public class NewCurrencyRequest {

    @NotNull(message = "Currency code is required")
    //@Pattern(regexp = "[A-Z]{3}", message = "Currency code must be a 3-letter code")
    CurrencyCodes code;

}
