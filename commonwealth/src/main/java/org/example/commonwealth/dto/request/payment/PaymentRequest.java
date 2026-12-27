package org.example.commonwealth.dto.request.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.example.commonwealth.entity.enums.payment.PaymentType;

import java.time.LocalDate;

public record PaymentRequest(

        @NotBlank(message = "{payment.name_required}")
        String name,

        @NotNull(message = "{payment.invalid_amount}")
        @Positive(message = "{payment.invalid_amount}")
        Double amount,

        @NotNull
        PaymentType type,

        @NotNull(message = "{payment.due_date_required}")
        LocalDate dueDate,

        @NotNull(message = "{payment.apartment_required}")
        Long apartmentId,

        @NotBlank(message = "{payment.recipient_required}")
        String recipientName,

        // 26 cyfr, spacje i PL na początku są dozwolone
        @NotNull(message = "{payment.invalid_account_number}")
        @Pattern(regexp = "(PL)? ?(\\d ?){26}", message = "{payment.invalid_account_number}")
        String accountNumber

) {
}
