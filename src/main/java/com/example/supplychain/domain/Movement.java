package com.example.supplychain.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "movements")
public class Movement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Column(name = "from_location", nullable = false, updatable = false, length = 128)
    private String fromLocation;

    @Column(name = "to_location", nullable = false, updatable = false, length = 128)
    private String toLocation;

    /** Domain timestamp when move occurred; required input. */
    @Column(name = "moved_at", nullable = false, updatable = false)
    private Instant movedAt;

    /** DB insert time; server generated. */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
