package org.example.commonwealth.repository;
import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.IssueReply;
import org.example.commonwealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IssueReplyRepository extends JpaRepository<IssueReply, Long> {
    Boolean existsByResponder(User responder);
    Boolean existsByResponderAndReplyDateAfter(User responder, java.time.LocalDateTime date);
    Optional<IssueReply> findFirstByIssueOrderByReplyDateDesc(Issue issue);
    List<IssueReply> findByIssueOrderByReplyDateAsc(Issue issue);
}