package com.example.muggleflix.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email", columnList = "email", unique = true)
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
/**
 * Persistent user account record for MuggleFlix authentication and profile data.
 *
 * <p>This entity stores only the minimum user information needed by the backend:
 * email, hashed password, and masked payment metadata. Raw card numbers and CVC
 * are intentionally not persisted.</p>
 */
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Unique login identifier for the user.
     */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * BCrypt-hashed password. Never store raw passwords.
     */
    @Column(nullable = false, length = 255)
    private String passwordHash;

    /**
     * Cardholder name captured from the registration form.
     */
    @Column(nullable = false, length = 120)
    private String cardHolderName;

    /**
     * Last four digits of the card number only.
     */
    @Column(nullable = false, length = 4)
    private String cardLast4;

    /**
     * Card expiry month in MM format.
     */
    @Column(nullable = false, length = 4)
    private String cardExpiryMonth;

    /**
     * Card expiry year in YYYY format.
     */
    @Column(nullable = false, length = 4)
    private String cardExpiryYear;

    /**
     * Record creation timestamp.
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Record last update timestamp.
     */
    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
