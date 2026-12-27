package org.example.commonwealth.entity;

import jakarta.persistence.*;
import lombok.*;

// osobna tabela, żeby lista załączników nie wczytywała od razu całych plików
@Entity
@Table(name = "attachment_contents")
@Getter @Setter
@NoArgsConstructor
public class AttachmentContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private byte[] data;

    public AttachmentContent(byte[] data) {
        this.data = data;
    }
}
