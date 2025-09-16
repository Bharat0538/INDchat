package com.indchat.user.repository;

import com.indchat.user.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContactRepository extends JpaRepository<Contact, UUID> {

    @Query("SELECT c FROM Contact c WHERE c.userId = :userId ORDER BY c.addedAt DESC")
    List<Contact> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT c FROM Contact c WHERE c.userId = :userId AND c.contactUserId = :contactUserId")
    Optional<Contact> findByUserIdAndContactUserId(@Param("userId") UUID userId, @Param("contactUserId") UUID contactUserId);

    boolean existsByUserIdAndContactUserId(UUID userId, UUID contactUserId);

    void deleteByUserIdAndContactUserId(UUID userId, UUID contactUserId);
}
