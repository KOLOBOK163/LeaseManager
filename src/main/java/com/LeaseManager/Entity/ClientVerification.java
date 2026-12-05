package com.LeaseManager.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "client_verifications")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClientVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "inn", length = 20)
    private String inn;

    @Column(name = "source", length = 20, nullable = false)
    private String source;

    @Column(name = "payload")
    private String payload;

    @Column(name = "verified_at", nullable = false)
    private LocalDateTime verifiedAt;

    public enum Source {
        DATADATA,
        MANUAL
    }
}
