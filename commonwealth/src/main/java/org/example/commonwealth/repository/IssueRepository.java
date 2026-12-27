package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByStatus(IssueStatus status);
    List<Issue> findAllByOrderByIssueDateAsc();
    @Query("""
    SELECT i FROM Issue i
    WHERE (:userId IS NULL OR i.sender.id = :userId OR i.recipient.id = :userId OR i.category = ANNOUNCEMENT)
      AND (:status IS NULL OR i.status = :status)
""")
    List<Issue> findByOptionalSenderIdOrRecipientIdAndStatus(@Param("userId") Long userId,
                                              @Param("status") IssueStatus status);
    List<Issue> findAllByStatusOrderByIssueDateAsc(IssueStatus status);
    List<Issue> findBySenderIdOrderByIssueDateDesc(Long userId);
    List<Issue> findBySenderIdOrRecipientIdOrderByIssueDateDesc(Long userId, Long recipientId);
    List<Issue> findByRecipientIdOrderByIssueDateDesc(Long userId);
    Boolean existsBySenderOrRecipient(User sender, User recipient);
    Boolean existsBySenderAndTitle(User createdBy, String title);
    Boolean existsBySenderAndIssueDateAfter(User createdBy, LocalDateTime createdAt);
    Integer countBySenderAndStatusIn(User createdBy, List<IssueStatus> statuses);
    List<Issue> findByCategory(IssueCategory category);
    List<Issue> findByCategoryAndStatus(IssueCategory category, IssueStatus status);
    List<Issue> findByCategoryAndRelatedEntityId(IssueCategory category, Long relatedEntityId);

}