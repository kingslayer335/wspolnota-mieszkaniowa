package org.example.commonwealth.repository;

import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
        Optional<User> findByEmail (String email);
        Optional<User> findById (String id);
        Boolean existsByEmail (String email);
        Boolean existsByPhone (String phone);
        @Query("SELECT u FROM User u WHERE :role MEMBER OF u.roles AND size(u.roles) = 1")
        List<User> findAllExclusivelyByRole(@Param("role") UserRole role);
        User findFirstByRolesContainingOrderByCreatedAtAsc(UserRole role);

        @Query("SELECT u FROM User u WHERE (:role IS NULL OR :role MEMBER OF u.roles)")
        List<User> findByOptionalUserRole(@Param("role") UserRole role);
        @Query("SELECT u FROM User u WHERE (:userId IS NULL OR u.id = :userId)")
        User findByOptionalUserId(@Param("userId") Long userId);
}