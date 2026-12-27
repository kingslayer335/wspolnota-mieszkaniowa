package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.ApartmentRequest;
import org.example.commonwealth.dto.response.ApartmentResponse;
import org.example.commonwealth.entity.Apartment;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.mapper.ApartmentMapper;
import org.example.commonwealth.repository.ApartmentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApartmentService {
    public final ApartmentRepository apartmentRepository;
    public final UserService userService;
    public final ApartmentMapper apartmentMapper;
    private final NotificationService notificationService;
    private final AttachmentService attachmentService;
    private final SecurityService securityService;

    @Transactional
    public ApartmentResponse createApartment(ApartmentRequest request, List<MultipartFile> files) {
        validateAddressUniqueness(request, null);
        Apartment apartment = apartmentMapper.toEntity(request);
        attachmentService.handleAttachments(apartment, files);
        Apartment saved = apartmentRepository.save(apartment);
        assignOrChangeOwner(saved.getId(), request.ownerId());
        return apartmentMapper.toResponse(saved);

    }

    @Transactional
    public ApartmentResponse changeApartmentData(Long apartmentId, ApartmentRequest request, List<MultipartFile> files) {
        Apartment apartment = findById(apartmentId);
        validateAddressUniqueness(request, apartmentId);
        updateOwner(apartment, request.ownerId());
        attachmentService.handleAttachments(apartment, files);
        apartmentMapper.updateApartmentFromRequest(request, apartment);
        Apartment saved = apartmentRepository.save(apartment);
        return apartmentMapper.toResponse(saved);
    }

    @Transactional
    public void assignOrChangeOwner(Long apartmentId, Long ownerId) {
        if (ownerId != null) {
            Apartment apartment = findById(apartmentId);
            User owner = userService.findUserById(ownerId);
            apartment.setOwner(owner);
            apartment.setPropertyOfOwnerSince(LocalDate.now());
            apartmentRepository.save(apartment);
            notificationService.sendNotification(owner.getId(), NotificationType.APARTMENT_OWNER_ASSIGNMENT, apartment.getId());
        }
    }

    private void updateOwner(Apartment apartment, Long ownerId) {
        Long currentOwnerId = apartment.getOwner() != null ? apartment.getOwner().getId() : null;

        if (ownerId == null) {
            apartment.setOwner(null);
            apartment.setPropertyOfOwnerSince(null);
        } else if (ownerId.equals(currentOwnerId)) {
            notificationService.sendNotification(ownerId, NotificationType.APARTMENT_UPDATE, apartment.getId());
        } else {
            assignOrChangeOwner(apartment.getId(), ownerId);
        }
    }

    // fetchery

    public List<ApartmentResponse> getFilteredApartments(Long userId, String email) {
        User currentUser = userService.findUserByEmail(email);
        Long ownerId;
        if (securityService.isAdmin(currentUser)) {
            ownerId = userId;
        } else {
            ownerId = currentUser.getId();
        }
        List<Apartment> apartments;
        if (ownerId != null) {
            apartments = apartmentRepository.findByOptionalOwnerIdOrderByCreatedAtDesc(ownerId);
        } else {
            apartments = apartmentRepository.findAllByOrderByCreatedAtDesc();
        }
        return mapToResponse(apartments);
    }

    public ApartmentResponse getApartmentById(Long apartmentId, String email) {
        Apartment apartment = findById(apartmentId);
        User user = userService.findUserByEmail(email);
        securityService.validateOwnershipByResource(user, apartment);
        return apartmentMapper.toResponse(apartment);
    }

    // walidacje

    private void validateAddressUniqueness(ApartmentRequest request, Long currentId) {
        apartmentRepository.findByAddress(
                request.country(),
                request.city(),
                request.postalCode(),
                request.street(),
                request.houseNumber(),
                request.apartmentNumber()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ConflictException("apartment.already_exists_by_address");
            }
        });
    }
    // helpery

    private List<ApartmentResponse> mapToResponse(List<Apartment> apartments) {
        return apartments.stream()
                .map(apartmentMapper::toResponse)
                .toList();
    }

    public Apartment findById(Long id) {
        return apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("apartment.not_exists_by_id"));
    }

}
