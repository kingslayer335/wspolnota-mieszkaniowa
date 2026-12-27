package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.entity.*;
import org.example.commonwealth.entity.interfaces.Attachable;
import org.example.commonwealth.exception.BadRequestException;
import org.example.commonwealth.exception.FileStorageException;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.exception.UnauthorizedException;
import org.example.commonwealth.repository.AttachmentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final UserService userService;
    private final SecurityService securityService;

    @Transactional
    public void attachFile(Attachable target, MultipartFile file) {
        try {
            attachFile(target, file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new FileStorageException(e);
        }
    }

    public void attachFile(Attachable target, String originalName, String contentType, byte[] content) {
        double sizeInMB = Math.round((double) content.length / (1024 * 1024) * 100.0) / 100.0;

        Attachment attachment = Attachment.builder()
                .fileName(originalName)
                .fileType(contentType)
                .content(new AttachmentContent(content))
                .fileSize(sizeInMB)
                .build();

        target.addAttachment(attachment);
    }

    // fetchery

    @Transactional
    public Resource downloadFile(Long attachmentId, String email) {
        Attachment attachment = findById(attachmentId);
        validateAccess(userService.findUserByEmail(email), attachmentId);
        if (attachment.getContent() == null) {
            return readFromDisk(attachment);
        }
        return new ByteArrayResource(attachment.getContent().getData()) {
            @Override
            public String getFilename() {
                return attachment.getFileName();
            }
        };
    }

    // walidacje

    private void validateAccess(User user, Long attachmentId) {
        if (securityService.isAdmin(user)) return;
        if (!attachmentRepository.isAvailableForUser(attachmentId, user.getId())) {
            throw new UnauthorizedException("sys.access_denied");
        }
    }

    // helpery

    private Resource readFromDisk(Attachment attachment) {
        Resource resource = new FileSystemResource(attachment.getFilePath());
        if (!resource.exists()) {
            throw new ResourceNotFoundException("attachment.file_not_exists");
        }
        return resource;
    }

    @Transactional
    public void handleAttachments(Attachable target, List<MultipartFile> files) {
        if (target.getAttachments() != null && !target.getAttachments().isEmpty()) {
            var iterator = target.getAttachments().iterator();
            while (iterator.hasNext()) {
                Attachment attachment = iterator.next();
                try {
                    if (attachment.getFilePath() != null) {
                        Files.deleteIfExists(Paths.get(attachment.getFilePath()));
                    }
                    attachmentRepository.delete(attachment);
                    iterator.remove();
                } catch (IOException e) {
                    throw new BadRequestException("attachment.delete_failed");
                }
            }
        }
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                attachFile(target, file);
            }
        }
    }

    public Attachment findById(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("attachment.not_exists_by_id"));
    }
}