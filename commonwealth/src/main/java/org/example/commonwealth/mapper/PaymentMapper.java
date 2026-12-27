package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.response.PaymentResponse;
import org.example.commonwealth.entity.Payment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentResponse toResponse(Payment payment);
}
