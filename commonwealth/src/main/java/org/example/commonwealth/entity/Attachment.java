package org.example.commonwealth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "attachments")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Attachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileType;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "content_id")
    private AttachmentContent content;

    // tylko starsze załączniki, które leżą jeszcze na dysku
    private String filePath;

    @Column(nullable = false)
    private Double fileSize;

    private LocalDateTime uploadDate;

    @PrePersist
    protected void onUpload() {
        this.uploadDate = LocalDateTime.now();
    }
}