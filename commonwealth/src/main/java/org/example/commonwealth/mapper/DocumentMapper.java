package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.request.document.DocumentRequest;
import org.example.commonwealth.dto.response.*;
import org.example.commonwealth.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring", uses = CommonMapper.class)
public interface DocumentMapper {
    @Mapping(target = "attachments", source = "attachments")
    DocumentResponse toResponse(Document document);

    @Mapping(target = "documentType", ignore = true)
    @Mapping(target = "owner", ignore = true)
    Document toEntity(DocumentRequest documentRequest);
}