package com.supportflow.customers.dto;

import com.supportflow.customers.enums.SupportPlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank(message = "El nombre legal es obligatorio.")
        @Size(max = 180, message = "El nombre legal no debe exceder 180 caracteres.")
        String legalName,
        @NotBlank(message = "El nombre comercial es obligatorio.")
        @Size(max = 180, message = "El nombre comercial no debe exceder 180 caracteres.")
        String tradeName,
        @NotBlank(message = "El RUC o Tax ID es obligatorio.")
        @Size(max = 40, message = "El RUC o Tax ID no debe exceder 40 caracteres.")
        String rucOrTaxId,
        @NotNull(message = "El plan de soporte es obligatorio.")
        SupportPlan supportPlan
) {
}
