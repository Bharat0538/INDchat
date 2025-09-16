package com.indchat.user.service;

import com.indchat.user.dto.ContactDto;
import com.indchat.user.dto.AddContactRequest;
import com.indchat.user.entity.Contact;
import com.indchat.user.entity.User;
import com.indchat.user.repository.ContactRepository;
import com.indchat.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public ContactService(ContactRepository contactRepository, UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    public ContactDto addContact(UUID userId, AddContactRequest request) {
        // Check if user exists
        User contactUser = userRepository.findById(request.contactUserId())
            .orElseThrow(() -> new RuntimeException("User not found with id: " + request.contactUserId()));

        // Check if contact already exists
        if (contactRepository.existsByUserIdAndContactUserId(userId, request.contactUserId())) {
            throw new RuntimeException("Contact already exists");
        }

        // Don't allow adding yourself as contact
        if (userId.equals(request.contactUserId())) {
            throw new RuntimeException("Cannot add yourself as contact");
        }

        Contact contact = new Contact(userId, request.contactUserId(), request.contactName());
        Contact savedContact = contactRepository.save(contact);

        return mapToContactDto(savedContact, contactUser);
    }

    @Transactional(readOnly = true)
    public List<ContactDto> getUserContacts(UUID userId) {
        List<Contact> contacts = contactRepository.findByUserId(userId);

        return contacts.stream()
            .map(contact -> {
                User contactUser = userRepository.findById(contact.getContactUserId())
                    .orElse(null);
                return mapToContactDto(contact, contactUser);
            })
            .collect(Collectors.toList());
    }

    public void removeContact(UUID userId, UUID contactUserId) {
        if (!contactRepository.existsByUserIdAndContactUserId(userId, contactUserId)) {
            throw new RuntimeException("Contact not found");
        }
        contactRepository.deleteByUserIdAndContactUserId(userId, contactUserId);
    }

    public ContactDto updateContactName(UUID userId, UUID contactUserId, String newName) {
        Contact contact = contactRepository.findByUserIdAndContactUserId(userId, contactUserId)
            .orElseThrow(() -> new RuntimeException("Contact not found"));

        contact.setContactName(newName);
        Contact savedContact = contactRepository.save(contact);

        User contactUser = userRepository.findById(contactUserId).orElse(null);
        return mapToContactDto(savedContact, contactUser);
    }

    private ContactDto mapToContactDto(Contact contact, User contactUser) {
        return new ContactDto(
            contact.getId(),
            contact.getContactUserId(),
            contact.getContactName(),
            contactUser != null ? contactUser.getName() : "Unknown",
            contactUser != null ? contactUser.getPhoneNumber() : "Unknown",
            contactUser != null ? contactUser.getAvatarUrl() : null,
            contactUser != null && contactUser.getStatus() != null ? contactUser.getStatus().name() : "OFFLINE",
            contact.getAddedAt()
        );
    }
}
