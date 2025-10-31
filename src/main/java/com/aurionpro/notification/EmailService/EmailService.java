package com.aurionpro.notification.EmailService;

import org.springframework.core.io.ByteArrayResource;

import jakarta.mail.MessagingException;

public interface EmailService {
	String generateVerificationToken(String email);

	void sendVerificationEmail(String toEmail, String orgName) throws MessagingException;

	void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException;

	String verifyToken(String token);

	void sendHtmlEmailWithAttachment(String to, String subject, String htmlBody, ByteArrayResource attachment,
			String attachmentName) throws MessagingException;

}
