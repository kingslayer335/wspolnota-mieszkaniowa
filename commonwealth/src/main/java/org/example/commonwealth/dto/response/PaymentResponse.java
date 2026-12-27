package org.example.commonwealth.dto.response;

import org.example.commonwealth.dto.response.user.UserSummaryResponse;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.entity.enums.payment.PaymentType;

import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        String name,
        Double amount,
        PaymentType type,
        String recipientName,
        String accountNumber,
        PaymentStatus status,
        LocalDateTime createdDate,
        LocalDateTime dueDate,
        UserSummaryResponse payer,
        ApartmentSummaryResponse apartment
) {
}
