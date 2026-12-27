package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.payment.PaymentRequest;
import org.example.commonwealth.dto.response.PaymentResponse;
import org.example.commonwealth.entity.Apartment;
import org.example.commonwealth.entity.Payment;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.exception.ResourceNotFoundException;
import org.example.commonwealth.mapper.PaymentMapper;
import org.example.commonwealth.repository.PaymentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final ApartmentService apartmentService;
    private final UserService userService;
    private final PaymentMapper paymentMapper;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.NOT_PAID);
        assignApartment(payment, request.apartmentId());
        fillFromRequest(payment, request);
        Payment saved = paymentRepository.save(payment);
        notificationService.sendNotification(saved.getPayer().getId(), NotificationType.PAYMENT_CREATE, saved.getId());
        return paymentMapper.toResponse(saved);
    }

    @Transactional
    public PaymentResponse editPayment(Long paymentId, PaymentRequest request) {
        Payment payment = findById(paymentId);
        // płatnik zostaje ten sam, chyba że zmieniło się mieszkanie
        if (!payment.getApartment().getId().equals(request.apartmentId())) {
            assignApartment(payment, request.apartmentId());
        }
        fillFromRequest(payment, request);
        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    @Transactional
    public void updateStatus(Long paymentId, PaymentStatus status, String email) {
        User user = userService.findUserByEmail(email);
        Payment payment = findById(paymentId);
        securityService.validateOwnershipByResource(user, payment);
        validateStatusChange(payment, status, user);

        payment.setStatus(status);
        paymentRepository.save(payment);

        if (securityService.isAdmin(user)) {
            notificationService.sendNotification(payment.getPayer().getId(), NotificationType.PAYMENT_STATUS_CHANGE, payment.getId());
        } else {
            notificationService.sendNotification(NotificationType.PAYMENT_REPORTED_ADMIN, payment.getId());
        }
    }

    @Transactional
    public void deletePayment(Long paymentId) {
        paymentRepository.delete(findById(paymentId));
    }

    // fetchery

    public List<PaymentResponse> getFilteredPayments(Long userId, PaymentStatus status, String email) {
        User currentUser = userService.findUserByEmail(email);
        Long payerId;

        if (securityService.isAdmin(currentUser)) {
            payerId = userId;
        } else {
            payerId = currentUser.getId();
        }

        return paymentRepository.findByOptionalPayerIdAndStatusOrderByDueDateDesc(payerId, status).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    public PaymentResponse getPaymentById(Long paymentId, String email) {
        Payment payment = findById(paymentId);
        User user = userService.findUserByEmail(email);
        securityService.validateOwnershipByResource(user, payment);
        return paymentMapper.toResponse(payment);
    }

    // walidacje

    private void validateStatusChange(Payment payment, PaymentStatus status, User user) {
        if (payment.getStatus() == status) {
            throw new ConflictException("payment.bad_status");
        }
        // lokator może tylko zgłosić wpłatę, zatwierdza ją admin
        if (!securityService.isAdmin(user) && (payment.getStatus() != PaymentStatus.NOT_PAID || status != PaymentStatus.PENDING)) {
            throw new ConflictException("payment.bad_status");
        }
    }

    // helpery

    private void assignApartment(Payment payment, Long apartmentId) {
        Apartment apartment = apartmentService.findById(apartmentId);
        if (apartment.getOwner() == null) {
            throw new ConflictException("payment.apartment_without_owner");
        }
        payment.setApartment(apartment);
        payment.setPayer(apartment.getOwner());
    }

    private void fillFromRequest(Payment payment, PaymentRequest request) {
        payment.setName(request.name());
        payment.setAmount(request.amount());
        payment.setType(request.type());
        payment.setRecipientName(request.recipientName());
        payment.setAccountNumber(request.accountNumber().replaceAll("\\D", ""));
        payment.setDueDate(request.dueDate().atTime(23, 59));
    }

    public Payment findById(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("payment.not_exists_by_id"));
    }
}
