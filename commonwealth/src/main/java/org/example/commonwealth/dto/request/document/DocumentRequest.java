package org.example.commonwealth.dto.request.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.commonwealth.entity.enums.DocumentType;

public record DocumentRequest(

        @NotBlank
        String name,

        @NotNull
        DocumentType documentType,

        @NotNull
        Long userId

) {

}
