package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.document.DocumentRequest;
import org.example.commonwealth.dto.response.DocumentResponse;
import org.example.commonwealth.entity.Document;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.DocumentType;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.mapper.DocumentMapper;
import org.example.commonwealth.repository.DocumentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final UserService userService;
    private final AttachmentService attachmentService;
    private final DocumentMapper documentMapper;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    @Transactional
    public DocumentResponse createDocument(DocumentRequest request, String email, List<MultipartFile> files) {
        User currentUser = userService.findUserByEmail(email);
        Document document = documentMapper.toEntity(request);
        document.setOwner(currentUser);
        if (securityService.isAdmin(currentUser) && request.userId() != null) {
            document.setOwner(userService.findUserById(request.userId()));
        }
        document.setDocumentType(request.documentType());
        attachmentService.handleAttachments(document, files);
        Document savedDocument = documentRepository.save(document);
        notificationService.sendNotification(savedDocument.getOwner().getId(), NotificationType.DOCUMENT_CREATE, savedDocument.getId());
        return documentMapper.toResponse(savedDocument);
    }

    @Transactional
    public DocumentResponse editDocument(Long documentId, DocumentRequest request, String email, List<MultipartFile> files) {
        User currentUser = userService.findUserByEmail(email);
        Document document = findById(documentId);
        securityService.validateOwnershipByResource(currentUser, document);
        document.setName(request.name());
        document.setOwner(currentUser);
        // tylko admin może zmieniać własciciela dokumentu
        if (securityService.isAdmin(currentUser) && request.userId() != null) {
            document.setOwner(userService.findUserById(request.userId()));
        }
        document.setDocumentType(request.documentType());
        attachmentService.handleAttachments(document, files);
        documentRepository.save(document);
        notificationService.sendNotification(document.getOwner().getId(), NotificationType.DOCUMENT_UPDATE, document.getId());
        return documentMapper.toResponse(document);
    }

    @Transactional
    public void deleteDocument(Long documentId, String email) {
        Document document = findById(documentId);
        securityService.validateOwnershipByResource(userService.findUserByEmail(email), document);
        documentRepository.delete(document);
        notificationService.sendNotification(document.getOwner().getId(), NotificationType.DOCUMENT_DELETE, document.getId());
    }

    // fetchers

    public List<DocumentResponse> getFilteredDocuments(Long userId, DocumentType type, String email) {
        User currentUser = userService.findUserByEmail(email);
        Long ownerId;
        if (securityService.isAdmin(currentUser)) {
            ownerId = userId;
        } else {
            ownerId = currentUser.getId();
        }
        List<Document> documents;
        documents = documentRepository.findByOptionalOwnerIdAndTypeOrderByDocumentDateDesc(ownerId, type);

        return mapToResponse(documents);
    }

    public DocumentResponse getDocumentById(Long documentId, String email) {
        Document document = findById(documentId);
        User user = userService.findUserByEmail(email);
        securityService.validateOwnershipByResource(user, document);
        return documentMapper.toResponse(document);
    }

    // helpers

    private List<DocumentResponse> mapToResponse(List<Document> documents) {
        return documents.stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    public Document findById(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("doc.not_exists_by_id"));
    }

}
