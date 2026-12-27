package org.example.commonwealth.entity;

import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.example.commonwealth.entity.enums.payment.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import org.example.commonwealth.entity.interfaces.Ownable;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Payment implements Ownable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double amount;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User payer;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Apartment apartment;

    @Column(nullable = false)
    private LocalDateTime createdDate;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    // dane do przelewu, starsze płatności ich nie mają
    private String recipientName;
    private String accountNumber;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentType type;

    @Builder.Default
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.NOT_PAID;

    @Override
    public User getOwner() {
        return this.payer;
    }

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
    }
}