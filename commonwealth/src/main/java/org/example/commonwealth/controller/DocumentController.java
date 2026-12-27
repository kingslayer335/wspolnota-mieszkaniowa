package org.example.commonwealth.controller;

import org.example.commonwealth.entity.enums.DocumentType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.document.DocumentRequest;
import org.example.commonwealth.dto.response.*;
import org.example.commonwealth.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor

public class DocumentController {
    private final DocumentService documentService;

    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(@Valid @RequestPart DocumentRequest request,
                                                           @RequestPart(value = "files", required = true) List<MultipartFile> files,
                                                           Principal principal) {
        DocumentResponse response = documentService.createDocument(request, principal.getName(), files);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> editDocument(
            @PathVariable Long documentId,
            @Valid @RequestPart DocumentRequest request,
            Principal principal,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        DocumentResponse response = documentService.editDocument(documentId, request, principal.getName(), files);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long documentId,
                                               Principal principal) {
        documentService.deleteDocument(documentId, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getDocuments(@RequestParam(required = false) Long userId,
                                                               @RequestParam(required = false) DocumentType type,
                                                               Principal principal) {
        return ResponseEntity.ok(documentService.getFilteredDocuments(userId, type, principal.getName()));
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> getDocumentById(@PathVariable Long documentId,
                                                            Principal principal) {
        return ResponseEntity.ok(documentService.getDocumentById(documentId, principal.getName()));
    }
}

