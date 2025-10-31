package com.aurionpro.service;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.VendorPaymentRequestDTO;
import com.aurionpro.dto.VendorPaymentResponseDTO;
import com.aurionpro.entity.PaymentStatus;
import com.aurionpro.entity.VendorPayment;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.VendorPaymentMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.VendorPaymentRepository;
import com.aurionpro.repository.VendorRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VendorPaymentServiceImpl implements VendorPaymentService {

	private final VendorPaymentRepository paymentRepo;
	private final VendorRepository vendorRepo;
	private final VendorPaymentMapper mapper;
	private final ModelMapper modelMapper;
	private final EmailService emailService;

	@Override
	public VendorPaymentResponseDTO createPaymentRequest(VendorPaymentRequestDTO dto, Long vendorId) {
		VendorPayment payment = mapper.toEntity(dto, vendorId);
		payment.setStatus(PaymentStatus.PENDING);
		VendorPayment savedPayment = paymentRepo.save(payment);
		sendPaymentRequestToOrg(savedPayment);
		VendorPaymentResponseDTO res = mapper.toDTO(savedPayment);

		return res;
	}

	@Override
	public List<VendorPaymentResponseDTO> getPaymentsByVendor(Long vendorId) {
		return paymentRepo.findByVendorVendorId(vendorId).stream().map(mapper::toDTO).collect(Collectors.toList());
	}

	@Override
	public VendorPaymentResponseDTO getPaymentById(Long paymentId) {
		VendorPayment payment = paymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("Payment not found"));
		return mapper.toDTO(payment);
	}

	@Override
	public VendorPaymentResponseDTO orgApproveRequest(Long paymentId) {
		VendorPayment payment = paymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("Payment not found"));
		payment.setStatus(PaymentStatus.ORG_APPROVED);

		VendorPayment savedPayment = paymentRepo.save(payment);

		sendStatusToVendor(savedPayment, "Your payment request has been approved by the organization.");
//		sendOrgApprovalToBank(savedPayment);

		return mapper.toDTO(savedPayment);
	}

	@Override
	public VendorPaymentResponseDTO orgRejectRequest(Long paymentId, String reason) {
		VendorPayment payment = paymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("Payment not found"));
		payment.setStatus(PaymentStatus.ORG_REJECTED);

		VendorPayment savedPayment = paymentRepo.save(payment);
		sendStatusToVendor(savedPayment,
				"Your payment request has been rejected by the organization. Reason: " + reason);

		VendorPaymentResponseDTO res = mapper.toDTO(savedPayment);
		res.setRejectionReason(reason);
		return res;
	}

	@Override
	public VendorPaymentResponseDTO bankApproveRequest(Long paymentId) {
		VendorPayment payment = paymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("Payment not found"));
		payment.setStatus(PaymentStatus.PAID);

		payment.setPaymentDate(LocalDate.now());

		VendorPayment savedPayment = paymentRepo.save(payment);
		sendStatusToVendor(savedPayment, "Your payment request has been approved and processed by the bank.");
		return mapper.toDTO(savedPayment);
	}

	@Override
	public VendorPaymentResponseDTO bankRejectRequest(Long paymentId, String reason) {
		VendorPayment payment = paymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("Payment not found"));
		payment.setStatus(PaymentStatus.BANK_REJECTED);
		payment.setServiceDescription(reason);

		VendorPayment savedPayment = paymentRepo.save(payment);

		sendStatusToVendor(savedPayment, "Your payment was rejected by the bank. Reason: " + reason);
		return mapper.toDTO(savedPayment);
	}

	@Override
	public List<VendorPaymentResponseDTO> getAllPendingRequestsForBank() {
		return paymentRepo.findByStatus(PaymentStatus.ORG_APPROVED).stream().map(mapper::toDTO)
				.collect(Collectors.toList());
	}

	@Override
	public List<VendorPaymentResponseDTO> getAllRequestsForOrg(Long orgId) {
		return paymentRepo.findByOrganizationOrgId(orgId).stream().map(mapper::toDTO).collect(Collectors.toList());
	}

	private void sendPaymentRequestToOrg(VendorPayment payment) {
		String orgEmail = payment.getOrganization().getEmail();
		String subject = "New Vendor Payment Request";
		String body = "<p>Dear " + payment.getOrganization().getOrgName() + ",</p>"
				+ "<p>A new payment request has been submitted by vendor <b>" + payment.getVendor().getVendorName()
				+ "</b>.</p>" + "<p>Amount: " + payment.getAmount() + "</p>"
				+ "<p>Please review and take appropriate action in the portal.</p>";
		try {
			emailService.sendHtmlEmail(orgEmail, subject, body);
		} catch (MessagingException e) {

			e.printStackTrace();
		}
	}

//	private void sendOrgApprovalToBank(VendorPayment payment) {
//		String bankEmail = principal.getName(); 
//		String subject = "Payment Request Approved by Organization";
//		String body = "<p>Dear Bank Admin,</p>" + "<p>Organization <b>" + payment.getOrganization().getOrgName()
//				+ "</b> has approved a payment request.</p>" + "<p>Vendor: " + payment.getVendor().getVendorName()
//				+ "<br>" + "Amount: " + payment.getAmount() + "</p>" + "<p>Please review for payment processing.</p>";
//		try {
//			emailService.sendHtmlEmail(bankEmail, subject, body);
//		} catch (MessagingException e) {
//
//			e.printStackTrace();
//		}
//	}

	private void sendStatusToVendor(VendorPayment payment, String message) {
		String vendorEmail = payment.getVendor().getEmail();
		String subject = "Payment Request Update";
		String body = "<p>Dear " + payment.getVendor().getVendorName() + ",</p>" + "<p>" + message + "</p>"
				+ "<p>Payment ID: " + payment.getVendorPaymentId() + "</p>";
		try {
			emailService.sendHtmlEmail(vendorEmail, subject, body);
		} catch (MessagingException e) {

			e.printStackTrace();
		}
	}

}
