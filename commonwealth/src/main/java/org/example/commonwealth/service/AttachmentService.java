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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final UserService userService;
    private final SecurityService securityService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public void attachFile(Attachable target, MultipartFile file) {
        try {
            attachFile(target, file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new FileStorageException(e);
        }
    }

    public void attachFile(Attachable target, String originalName, String contentType, byte[] content) {
        try {
            String fileName = UUID.randomUUID() + "_" + originalName;
            Path copyLocation = Paths.get(uploadDir).resolve(fileName);
            Files.createDirectories(copyLocation.getParent());
            Files.write(copyLocation, content);
            double sizeInMB = Math.round((double) content.length / (1024 * 1024) * 100.0) / 100.0;

            Attachment attachment = Attachment.builder()
                    .fileName(originalName)
                    .fileType(contentType)
                    .filePath(copyLocation.toString())
                    .fileSize(sizeInMB)
                    .build();

            target.addAttachment(attachment);
        } catch (IOException e) {
            throw new FileStorageException(e);
        }
    }

    // fetchery

    public Resource downloadFile(Long attachmentId, String email) {
        Attachment attachment = findById(attachmentId);
        validateAccess(userService.findUserByEmail(email), attachmentId);
        try {
            Path file = Paths.get(attachment.getFilePath());
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("attachment.file_not_exists");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("attachment.download_failed", e);
        }
    }

    // walidacje

    private void validateAccess(User user, Long attachmentId) {
        if (securityService.isAdmin(user)) return;
        if (!attachmentRepository.isAvailableForUser(attachmentId, user.getId())) {
            throw new UnauthorizedException("sys.access_denied");
        }
    }

    // helpery

    @Transactional
    public void handleAttachments(Attachable target, List<MultipartFile> files) {
        if (target.getAttachments() != null && !target.getAttachments().isEmpty()) {
            var iterator = target.getAttachments().iterator();
            while (iterator.hasNext()) {
                Attachment attachment = iterator.next();
                try {
                    Files.deleteIfExists(Paths.get(attachment.getFilePath()));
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