package org.example.commonwealth.dto.response;

import java.time.LocalDateTime;

public record AttachmentResponse(

        Long id,
        String fileName,
        String fileType,
        String filePath,
        Double fileSize,
        LocalDateTime uploadDate

) {

}
