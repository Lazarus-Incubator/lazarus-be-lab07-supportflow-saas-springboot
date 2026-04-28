package com.supportflow.customers.dto;

import com.supportflow.customers.enums.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCustomerStatusRequest(
        @NotNull(message = "El estado es obligatorio.")
        CustomerStatus status
) {
}
