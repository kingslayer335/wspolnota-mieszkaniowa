package org.example.commonwealth.dto.response;

import java.time.LocalDateTime;

public record AttachmentResponse(

        Long id,
        String fileName,
        String fileType,
        Double fileSize,
        LocalDateTime uploadDate

) {

}
