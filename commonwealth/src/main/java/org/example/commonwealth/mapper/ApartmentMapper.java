package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.request.ApartmentRequest;
import org.example.commonwealth.dto.response.ApartmentResponse;
import org.example.commonwealth.entity.Apartment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = CommonMapper.class)
public interface ApartmentMapper {

    @Mapping(source= "owner", target = "owner")
    @Mapping(target = "attachments", source = "attachments")
    ApartmentResponse toResponse(Apartment apartment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    Apartment toEntity(ApartmentRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "propertyOfOwnerSince", ignore = true)
    void updateApartmentFromRequest(ApartmentRequest request, @MappingTarget Apartment apartment);
}



