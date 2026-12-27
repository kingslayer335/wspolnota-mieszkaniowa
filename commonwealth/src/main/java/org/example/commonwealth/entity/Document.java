package org.example.commonwealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.commonwealth.entity.enums.DocumentType;
import org.example.commonwealth.entity.interfaces.Attachable;
import org.example.commonwealth.entity.interfaces.Ownable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Document implements Attachable, Ownable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    @Column(nullable = false)
    private LocalDateTime documentDate;

    @NotNull
    private DocumentType documentType;

    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
            name = "document_attachments",
            joinColumns = @JoinColumn(name = "document_id"),
            inverseJoinColumns = @JoinColumn(name = "attachment_id")
    )
    private List<Attachment> attachments = new ArrayList<>();

    @Override
    public void addAttachment(Attachment attachment) {
        attachments.add(attachment);
    }

    @Override
    public void removeAttachment(Attachment attachment) {
        this.attachments.remove(attachment);
    }

    @Override
    public User getOwner() {
        return this.owner;
    }

    @PrePersist
    protected void onCreate() {
        documentDate = LocalDateTime.now();
    }
}

