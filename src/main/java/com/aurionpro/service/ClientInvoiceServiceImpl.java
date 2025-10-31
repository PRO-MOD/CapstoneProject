package com.aurionpro.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.ClientInvoiceActionDTO;
import com.aurionpro.dto.ClientInvoiceRequestDTO;
import com.aurionpro.dto.ClientInvoiceResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.entity.ClientInvoice;
import com.aurionpro.entity.InvoiceStatus;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.ClientInvoiceMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.ClientInvoiceRepository;
import com.aurionpro.repository.ClientRepository;
import com.aurionpro.repository.OrganizationRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientInvoiceServiceImpl implements ClientInvoiceService {

    private final ClientInvoiceRepository invoiceRepo;
    private final OrganizationRepository orgRepo;
    private final ClientRepository clientRepo;
    private final ClientInvoiceMapper mapper;
    private final EmailService emailService;


    @Override
    public ClientInvoiceResponseDTO createInvoiceRequest(ClientInvoiceRequestDTO dto, Long orgId) {
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));
        Client client = clientRepo.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFound("Client not found"));

        ClientInvoice invoice = mapper.toEntity(dto);
        invoice.setOrganization(org);
        invoice.setClient(client);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setStatus(InvoiceStatus.PENDING);
        ClientInvoice savedInvoice= invoiceRepo.save(invoice);
        
        try {
            String subject = "Invoice Payment Request from " + org.getOrgName();
            String body = "<p>Dear " + client.getClientName() + ",</p>"
                    + "<p>You have received a new invoice from <b>" + org.getOrgName() + "</b>.</p>"
                    + "<p><b>Invoice Details:</b></p>"
                    + "<ul>"
                    + "<li><b>Invoice ID:</b> " + savedInvoice.getInvoiceId() + "</li>"
                    + "<li><b>Amount:</b> ₹" + dto.getAmount() + "</li>"
                    + "<li><b>Due Date:</b> " + dto.getDueDate() + "</li>"
                    + "</ul>"
                    + "<p>Please log in to your client portal to approve or reject this payment.</p>"
                    + "<p>Thank you,<br/>" + org.getOrgName() + " Team</p>";

            emailService.sendHtmlEmail(client.getEmail(), subject, body);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send invoice email to client: " + e.getMessage());
        }
        

        return mapper.toResponseDTO(savedInvoice);
    }

//    @Override
//    public ClientInvoiceResponseDTO clientAction(Long invoiceId, ClientInvoiceActionDTO dto) {
//        ClientInvoice invoice = invoiceRepo.findById(invoiceId)
//                .orElseThrow(() -> new ResourceNotFound("Invoice not found"));
//
//        invoice.setStatus(dto.getStatus());
//
//        if (dto.getStatus() == InvoiceStatus.PAID) {
//            invoice.setPaymentDate(dto.getPaymentDate());
//           
//        }
//
//        if (dto.getStatus() == InvoiceStatus.REJECTED ) {
//            invoice.setRejectionReason(dto.getRejectionReason());
//        }
//
//        if (dto.getDocumentUrl() != null) invoice.setDocumentUrl(dto.getDocumentUrl());
//        
//        
//        ClientInvoice updatedInvoice = invoiceRepo.save(invoice);
//        
//        
//        try {
//            String subject = "Client Action on Invoice #" + updatedInvoice.getInvoiceId();
//            String statusMsg = (dto.getStatus() == InvoiceStatus.PAID)
//                    ? "<p>The client <b>" + invoice.getClient().getClientName() + "</b> has <b>approved and paid</b> the invoice.</p>"
//                    : "<p>The client <b>" + invoice.getClient().getClientName() + "</b> has <b>rejected</b> the invoice.</p>";
//
//            String reason = (dto.getStatus() == InvoiceStatus.REJECTED)
//                    ? "<p><b>Rejection Reason:</b> " + dto.getRejectionReason() + "</p>"
//                    : "";
//
//            String body = "<p>Dear " + invoice.getOrganization().getOrgName() + " Team,</p>"
//                    + statusMsg
//                    + reason
//                    + "<p><b>Invoice ID:</b> " + invoice.getInvoiceId() + "</p>"
//                    + "<p>Client: " + invoice.getClient().getClientName() + "</p>"
//                    + "<p>Amount: ₹" + invoice.getAmount() + "</p>"
//                    + "<p>Regards,<br/>Automated Billing System</p>";
//
//            emailService.sendHtmlEmail(invoice.getOrganization().getEmail(), subject, body);
//        } catch (MessagingException e) {
//            throw new RuntimeException("Failed to send notification email to organization: " + e.getMessage());
//        }
//        
//
//        return mapper.toResponseDTO(updatedInvoice);
//    }

    @Override
    public ClientInvoiceResponseDTO getInvoiceById(Long invoiceId) {
        ClientInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFound("Invoice not found"));
        return mapper.toResponseDTO(invoice);
    }

    @Override
    public List<ClientInvoiceResponseDTO> getInvoicesByOrg(Long orgId) {
        return invoiceRepo.findByOrganizationOrgId(orgId).stream()
                .map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    public List<ClientInvoiceResponseDTO> getInvoicesByClient(Long clientId) {
        return invoiceRepo.findByClientClientId(clientId).stream()
                .map(mapper::toResponseDTO).collect(Collectors.toList());
    }
    
    
    
    @Override
    public ClientInvoiceResponseDTO approveInvoice(Long invoiceId) {
        ClientInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFound("Invoice not found"));

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaymentDate(LocalDate.now());

        ClientInvoice updated = invoiceRepo.save(invoice);

      
        try {
            String subject = "Invoice Approved & Paid - #" + invoice.getInvoiceId();
            String body = "<p>Dear " + invoice.getOrganization().getOrgName() + " Team,</p>"
                    + "<p>The client <b>" + invoice.getClient().getClientName() + "</b> has <b>approved and paid</b> the invoice.</p>"
                    + "<p><b>Amount:</b> ₹" + invoice.getAmount() + "</p>"
                    + "<p>Payment Date: " + invoice.getPaymentDate() + "</p>"
                    + "<p>Thank you,<br/>Automated Billing System</p>";

            emailService.sendHtmlEmail(invoice.getOrganization().getEmail(), subject, body);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send approval email: " + e.getMessage());
        }

        return mapper.toResponseDTO(updated);
    }

    @Override
    public ClientInvoiceResponseDTO rejectInvoice(Long invoiceId, String reason) {
        ClientInvoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFound("Invoice not found"));

        invoice.setStatus(InvoiceStatus.REJECTED);
        invoice.setRejectionReason(reason != null ? reason : "Not specified");

        ClientInvoice updated = invoiceRepo.save(invoice);

       
        try {
            String subject = "Invoice Rejected - #" + invoice.getInvoiceId();
            String body = "<p>Dear " + invoice.getOrganization().getOrgName() + " Team,</p>"
                    + "<p>The client <b>" + invoice.getClient().getClientName() + "</b> has <b>rejected</b> the invoice.</p>"
                    + "<p><b>Reason:</b> " + invoice.getRejectionReason() + "</p>"
                    + "<p>Thank you,<br/>Automated Billing System</p>";

            emailService.sendHtmlEmail(invoice.getOrganization().getEmail(), subject, body);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send rejection email: " + e.getMessage());
        }

        return mapper.toResponseDTO(updated);
    }

}

