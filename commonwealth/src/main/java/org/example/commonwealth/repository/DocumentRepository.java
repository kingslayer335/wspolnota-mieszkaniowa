package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Document;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByOwnerId(Long ownerId);
    List<Document> findByOwnerEmail(String email);
    Boolean existsByOwner(User owner);

    @Query("SELECT d FROM Document d WHERE (:ownerId IS NULL OR d.owner.id = :ownerId) AND (:type IS NULL OR d.documentType = :type) ORDER BY d.documentDate DESC")
    List<Document> findByOptionalOwnerIdAndTypeOrderByDocumentDateDesc(@Param("ownerId") Long ownerId, @Param("type") DocumentType type);

}