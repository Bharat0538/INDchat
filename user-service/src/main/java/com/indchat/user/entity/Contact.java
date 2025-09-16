package com.indchat.user.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contacts", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "contact_user_id"})
})
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "contact_user_id", nullable = false)
    private UUID contactUserId;

    @Column(name = "contact_name")
    private String contactName; // Custom name for the contact

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    @PrePersist
    public void prePersist() {
        this.addedAt = Instant.now();
    }

    // Constructors
    public Contact() {}

    public Contact(UUID userId, UUID contactUserId, String contactName) {
        this.userId = userId;
        this.contactUserId = contactUserId;
        this.contactName = contactName;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getContactUserId() { return contactUserId; }
    public void setContactUserId(UUID contactUserId) { this.contactUserId = contactUserId; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public Instant getAddedAt() { return addedAt; }
    public void setAddedAt(Instant addedAt) { this.addedAt = addedAt; }
}
