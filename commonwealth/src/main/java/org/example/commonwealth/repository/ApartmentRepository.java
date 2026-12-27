package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Apartment;
import org.example.commonwealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    List<Apartment> findByOwnerId(Long ownerId);
    @Query("SELECT a FROM Apartment a WHERE a.country = :country AND a.city = :city " +
            "AND a.postalCode = :postalCode AND a.street = :street " +
            "AND a.houseNumber = :houseNumber AND a.apartmentNumber = :apartmentNumber")
    Optional<Apartment> findByAddress(String country, String city, String postalCode, String street, String houseNumber, String apartmentNumber);
    @Query("SELECT a FROM Apartment a WHERE a.owner.id = :ownerId ORDER BY a.createdAt DESC")
    List<Apartment> findByOptionalOwnerIdOrderByCreatedAtDesc(@Param("ownerId") Long ownerId);
    List<Apartment> findAllByOrderByCreatedAtDesc();
    Boolean existsByOwner(User owner);
}