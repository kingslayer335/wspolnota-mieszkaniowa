package org.example.commonwealth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.payment.PaymentRequest;
import org.example.commonwealth.dto.request.payment.PaymentStatusRequest;
import org.example.commonwealth.dto.response.PaymentResponse;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> editPayment(@PathVariable Long paymentId,
                                                       @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.editPayment(paymentId, request));
    }

    @PatchMapping("/{paymentId}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long paymentId,
                                             @Valid @RequestBody PaymentStatusRequest request,
                                             Principal principal) {
        paymentService.updateStatus(paymentId, request.status(), principal.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long paymentId) {
        paymentService.deletePayment(paymentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getPayments(@RequestParam(required = false) Long userId,
                                                             @RequestParam(required = false) PaymentStatus status,
                                                             Principal principal) {
        return ResponseEntity.ok(paymentService.getFilteredPayments(userId, status, principal.getName()));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long paymentId,
                                                          Principal principal) {
        return ResponseEntity.ok(paymentService.getPaymentById(paymentId, principal.getName()));
    }
}
