package org.example.commonwealth.entity;

import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import jakarta.persistence.*;
import lombok.*;
import org.example.commonwealth.entity.interfaces.Attachable;
import org.example.commonwealth.entity.interfaces.Ownable;
import org.example.commonwealth.entity.interfaces.Receivable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "issues")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Issue implements Attachable, Ownable, Receivable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT") // pozwala na długi opis
    private String description;

    @Column(nullable = false)
    private LocalDateTime issueDate;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User sender;

    @ManyToOne
    @JoinColumn(nullable = true)
    private User recipient;

    private Long relatedEntityId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private IssueCategory category;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private IssueStatus status;

    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
            name = "issue_attachments",
            joinColumns = @JoinColumn(name = "issue_id"),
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

    public boolean isAnnouncement() {
        return category == IssueCategory.ANNOUNCEMENT;
    }

    @Override
    public User getOwner() {
        return this.sender;
    }

    @Override
    public User getRecipient() {
        return this.recipient;
    }

    @PrePersist
    protected void onCreate() {
        issueDate = LocalDateTime.now();
    }

}