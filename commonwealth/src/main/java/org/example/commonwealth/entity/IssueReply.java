package org.example.commonwealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.commonwealth.entity.enums.issue.IssueReplyStatus;
import org.example.commonwealth.entity.interfaces.Attachable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "issue_replies")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class IssueReply implements Attachable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Issue issue;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private IssueReplyStatus status;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User responder;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false)
    private LocalDateTime replyDate;

    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
            name = "issue_replies_attachments",
            joinColumns = @JoinColumn(name = "issue_reply_id"),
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

    @PrePersist
    protected void onCreate() {
        replyDate = LocalDateTime.now();
    }

}