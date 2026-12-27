package org.example.commonwealth.service;

import org.example.commonwealth.dto.request.payment.PaymentRequest;
import org.example.commonwealth.entity.Apartment;
import org.example.commonwealth.entity.Payment;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.entity.enums.payment.PaymentType;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.exception.UnauthorizedException;
import org.example.commonwealth.mapper.PaymentMapper;
import org.example.commonwealth.repository.PaymentRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private ApartmentService apartmentService;
    @Mock private UserService userService;
    @Mock private PaymentMapper paymentMapper;
    @Mock private NotificationService notificationService;

    private PaymentService paymentService;

    private final User admin = User.builder().id(1L).email("admin@example.com").roles(Set.of(UserRole.ROLE_USER, UserRole.ROLE_ADMIN)).build();
    private final User tenant = User.builder().id(2L).email("user@example.com").roles(Set.of(UserRole.ROLE_USER)).build();
    private final User stranger = User.builder().id(3L).email("obcy@example.com").roles(Set.of(UserRole.ROLE_USER)).build();

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, apartmentService, userService, paymentMapper, new SecurityService(), notificationService);
    }

    @Test
    void tenantCanReportPayment() {
        Payment payment = givenPayment(PaymentStatus.NOT_PAID, tenant);

        paymentService.updateStatus(10L, PaymentStatus.PENDING, tenant.getEmail());

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        verify(notificationService).sendNotification(NotificationType.PAYMENT_REPORTED_ADMIN, 10L);
    }

    @Test
    void tenantCannotConfirmOwnPayment() {
        Payment payment = givenPayment(PaymentStatus.PENDING, tenant);

        assertThrows(ConflictException.class, () -> paymentService.updateStatus(10L, PaymentStatus.PAID, tenant.getEmail()));
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
    }

    @Test
    void strangerHasNoAccessToPayment() {
        givenPayment(PaymentStatus.NOT_PAID, stranger);

        assertThrows(UnauthorizedException.class, () -> paymentService.updateStatus(10L, PaymentStatus.PENDING, stranger.getEmail()));
    }

    @Test
    void adminConfirmsPaymentAndPayerIsNotified() {
        Payment payment = givenPayment(PaymentStatus.PENDING, admin);

        paymentService.updateStatus(10L, PaymentStatus.PAID, admin.getEmail());

        assertEquals(PaymentStatus.PAID, payment.getStatus());
        verify(notificationService).sendNotification(tenant.getId(), NotificationType.PAYMENT_STATUS_CHANGE, 10L);
    }

    @Test
    void cannotCreatePaymentForApartmentWithoutOwner() {
        when(apartmentService.findById(5L)).thenReturn(Apartment.builder().id(5L).build());
        PaymentRequest request = new PaymentRequest("Czynsz", 850.0, PaymentType.RENT, LocalDate.now(), 5L, "Wspólnota", "12345678901234567890123456");

        assertThrows(ConflictException.class, () -> paymentService.createPayment(request));
        verify(paymentRepository, never()).save(any());
    }

    private Payment givenPayment(PaymentStatus status, User currentUser) {
        Payment payment = Payment.builder().id(10L).status(status).payer(tenant).build();
        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(userService.findUserByEmail(currentUser.getEmail())).thenReturn(currentUser);
        return payment;
    }
}
