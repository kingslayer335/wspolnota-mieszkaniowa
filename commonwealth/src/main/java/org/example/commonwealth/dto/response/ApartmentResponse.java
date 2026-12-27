package org.example.commonwealth.dto.response;

import org.example.commonwealth.dto.response.user.UserSummaryResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ApartmentResponse(

        String country,
        String postalCode,
        String street,
        String city,
        String houseNumber,
        String apartmentNumber,

        Integer floor,
        Double m2,
        Long id,

        UserSummaryResponse owner,

        LocalDate propertyOfOwnerSince,
        LocalDateTime createdAt,

        List<AttachmentResponse> attachments


) {

}
