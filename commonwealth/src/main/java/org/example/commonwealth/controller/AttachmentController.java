package org.example.commonwealth.controller;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.service.AttachmentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/attachments")
@RequiredArgsConstructor
public class AttachmentController {
    private final AttachmentService attachmentService;

    @GetMapping("/{attachmentId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long attachmentId,
                                                 Principal principal) {
        Resource fileResource = attachmentService.downloadFile(attachmentId, principal.getName());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileResource.getFilename() + "\"")
                .body(fileResource);
    }
}
