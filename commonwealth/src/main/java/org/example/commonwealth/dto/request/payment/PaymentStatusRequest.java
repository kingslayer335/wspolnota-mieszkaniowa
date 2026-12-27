package org.example.commonwealth.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;

public record PaymentStatusRequest(

        @NotNull
        PaymentStatus status

) {
}
