package org.example.commonwealth.dto.response;

public record ApartmentSummaryResponse(
        Long id,
        String city,
        String street,
        String houseNumber,
        String apartmentNumber
) {
}
