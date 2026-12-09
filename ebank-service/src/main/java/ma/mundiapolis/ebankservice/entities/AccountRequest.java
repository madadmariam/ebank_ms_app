package ma.mundiapolis.ebankservice.entities;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountRequest(
        @NotNull @DecimalMin(value = "0.00") BigDecimal balance,
        @NotBlank String type,
        @NotNull Long customerId) { }
