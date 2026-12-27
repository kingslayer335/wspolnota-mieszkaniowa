package org.example.commonwealth.service;

import org.example.commonwealth.dto.request.ApartmentRequest;
import org.example.commonwealth.entity.Apartment;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.mapper.ApartmentMapper;
import org.example.commonwealth.repository.ApartmentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApartmentServiceTest {

    @Mock private ApartmentRepository apartmentRepository;
    @Mock private UserService userService;
    @Mock private ApartmentMapper apartmentMapper;
    @Mock private NotificationService notificationService;
    @Mock private AttachmentService attachmentService;
    @Mock private SecurityService securityService;

    @InjectMocks private ApartmentService apartmentService;

    private final LocalDate ownedSince = LocalDate.of(2024, 5, 1);
    private final User owner = User.builder().id(2L).build();
    private final Apartment apartment = Apartment.builder().id(5L).owner(owner).propertyOfOwnerSince(ownedSince).build();

    @Test
    void ownershipDateStaysWhenOwnerIsNotChanged() {
        when(apartmentRepository.findById(5L)).thenReturn(Optional.of(apartment));

        apartmentService.changeApartmentData(5L, requestWithOwner(2L), null);

        assertEquals(ownedSince, apartment.getPropertyOfOwnerSince());
    }

    @Test
    void newOwnerGetsNewOwnershipDate() {
        User newOwner = User.builder().id(3L).build();
        when(apartmentRepository.findById(5L)).thenReturn(Optional.of(apartment));
        when(userService.findUserById(3L)).thenReturn(newOwner);

        apartmentService.changeApartmentData(5L, requestWithOwner(3L), null);

        assertEquals(newOwner, apartment.getOwner());
        assertEquals(LocalDate.now(), apartment.getPropertyOfOwnerSince());
    }

    @Test
    void cannotCreateSecondApartmentWithSameAddress() {
        when(apartmentRepository.findByAddress(any(), any(), any(), any(), any(), any())).thenReturn(Optional.of(apartment));

        assertThrows(ConflictException.class, () -> apartmentService.createApartment(requestWithOwner(2L), null));
        verify(apartmentRepository, never()).save(any());
    }

    private ApartmentRequest requestWithOwner(Long ownerId) {
        return new ApartmentRequest("Polska", "71-001", "Bursztynowa", "Szczecin", "2", "1", 0, 48.5, null, ownerId);
    }
}
