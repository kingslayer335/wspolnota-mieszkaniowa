package org.example.commonwealth.mapper;

import org.example.commonwealth.entity.Attachment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CommonMapper {

    default String mapAttachmentToString(Attachment attachment) {
        if (attachment == null) return null;
        return "/attachments/" + attachment.getId();
    }
}
