package org.example.commonwealth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record ApartmentRequest(

        @NotBlank
        String country,
        @NotBlank
        String postalCode,
        @NotBlank
        String street,
        @NotBlank
        String city,
        @NotBlank
        String houseNumber,
        @NotNull
        String apartmentNumber,

        Integer floor,
        @Positive
        Double m2,

        LocalDate propertyOfOwnerSince,

        Long ownerId
) {

}
