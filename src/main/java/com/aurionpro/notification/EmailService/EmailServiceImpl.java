package com.aurionpro.notification.EmailService;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

	private final JavaMailSender mailSender;
	private final String fromEmail;
	private final String verificationBaseUrl;
	private final String jwtSecret;

	@Autowired
	public EmailServiceImpl(JavaMailSender mailSender, @Value("${app.email.from}") String fromEmail,
			@Value("${app.verification.url}") String verificationBaseUrl, @Value("${jwt.secret}") String jwtSecret) {
		this.mailSender = mailSender;
		this.fromEmail = fromEmail;
		this.verificationBaseUrl = verificationBaseUrl;
		this.jwtSecret = jwtSecret;

		System.out.println("EmailServiceImpl initialized");
		System.out.println("fromEmail=" + fromEmail);
		System.out.println("verificationBaseUrl=" + verificationBaseUrl);

	}


	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
	}

	@Override
	public String generateVerificationToken(String email) {

		return Jwts.builder().setSubject(email).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) 
				.signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();

	}

	@Override
	public void sendVerificationEmail(String toEmail, String orgName) throws MessagingException {
		System.out.println("Sending verification email to: " + toEmail);
		System.out.println("Using fromEmail: " + fromEmail);

		String token = generateVerificationToken(toEmail);
		String verificationLink = verificationBaseUrl + token;
		System.out.println("Verification Link: "+verificationLink);

		String subject = "Verify Your Organization Registration";
		String content = "<p>Dear " + orgName + ",</p>"
				+ "<p>Please click the link below to verify your email address:</p>" + "<p><a href=\""
				+ verificationLink + "\">VERIFY EMAIL</a></p>";

		sendHtmlEmail(toEmail, subject, content);
	}

	
	@Override
	public void sendHtmlEmail(String to, String subject, String htmlBody) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
			helper.setFrom(fromEmail);
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlBody, true);
			mailSender.send(mimeMessage);
			System.out.println("Email sent successfully to " + to);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Failed to send email: " + e.getMessage());
		}
	}

	@Override
	public String verifyToken(String token) {
	    try {
	        System.out.println("Token received: " + token);
	        Claims claims = Jwts.parserBuilder()
	                            .setSigningKey(getSigningKey())
	                            .build()
	                            .parseClaimsJws(token)
	                            .getBody();
	        System.out.println("Token parsed, subject: " + claims.getSubject());
	        return claims.getSubject();
	    } catch (ExpiredJwtException e) {
	        throw new RuntimeException("Verification link expired. Please request a new one.");
	    } catch (SignatureException e) {
	        throw new RuntimeException("Invalid token signature.");
	    } catch (Exception e) {
	        e.printStackTrace(); 
	        throw new RuntimeException("Invalid verification token.");
	    }
	}
	
	
	@Override
	public void sendHtmlEmailWithAttachment(String to, String subject, String htmlBody, 
	                                        ByteArrayResource attachment, String attachmentName) throws MessagingException {
	    MimeMessage mimeMessage = mailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "utf-8");
	    helper.setFrom(fromEmail);
	    helper.setTo(to);
	    helper.setSubject(subject);
	    helper.setText(htmlBody, true);
	    helper.addAttachment(attachmentName, attachment);
	    mailSender.send(mimeMessage);
	}


}
