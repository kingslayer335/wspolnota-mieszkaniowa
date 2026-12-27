package org.example.commonwealth.entity;
import jakarta.persistence.*;
import lombok.*;
import org.example.commonwealth.entity.interfaces.Attachable;
import org.example.commonwealth.entity.interfaces.Ownable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apartments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Apartment implements Attachable, Ownable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String postalCode;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String houseNumber;

    @Column(nullable = false)
    private String apartmentNumber;

    private Integer floor;

    @Column(nullable = false)
    private Double m2;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDate propertyOfOwnerSince;

    @ManyToOne
    private User owner;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
            name = "apartment_attachments",
            joinColumns = @JoinColumn(name = "apartment_id"),
            inverseJoinColumns = @JoinColumn(name = "attachment_id")
    )
    private List<Attachment> attachments = new ArrayList<>();

    @Override
    public User getOwner() {
        return this.owner;
    }

    @Override
    public void addAttachment(Attachment attachment) {
        attachments.add(attachment);
    }

    @Override
    public void removeAttachment(Attachment attachment) {
        this.attachments.remove(attachment);
    }

}