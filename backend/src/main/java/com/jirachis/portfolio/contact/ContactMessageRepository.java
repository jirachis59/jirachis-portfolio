package com.jirachis.portfolio.contact;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {
	long countByStatus(ContactMessageStatus status);
	Page<ContactMessage> findByStatus(ContactMessageStatus status, Pageable pageable);
}
