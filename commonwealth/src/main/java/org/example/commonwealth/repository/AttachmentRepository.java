package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    // załącznik nie zna swojego rodzica, więc sprawdzamy każdą encję, do której może być podpięty
    @Query("""
    SELECT COUNT(a) > 0 FROM Attachment a
    WHERE a.id = :attachmentId AND (
        EXISTS (SELECT ap.id FROM Apartment ap JOIN ap.attachments x WHERE x.id = a.id AND ap.owner.id = :userId)
        OR EXISTS (SELECT d.id FROM Document d JOIN d.attachments x WHERE x.id = a.id AND d.owner.id = :userId)
        OR EXISTS (SELECT i.id FROM Issue i JOIN i.attachments x WHERE x.id = a.id
                   AND (i.sender.id = :userId OR i.recipient.id = :userId OR i.category = ANNOUNCEMENT))
        OR EXISTS (SELECT r.id FROM IssueReply r JOIN r.attachments x WHERE x.id = a.id
                   AND (r.issue.sender.id = :userId OR r.issue.recipient.id = :userId))
    )
""")
    Boolean isAvailableForUser(@Param("attachmentId") Long attachmentId, @Param("userId") Long userId);
}
