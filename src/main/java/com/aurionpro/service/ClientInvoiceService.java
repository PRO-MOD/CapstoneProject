package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.ClientInvoiceActionDTO;
import com.aurionpro.dto.ClientInvoiceRequestDTO;
import com.aurionpro.dto.ClientInvoiceResponseDTO;

public interface ClientInvoiceService {

    ClientInvoiceResponseDTO createInvoiceRequest(ClientInvoiceRequestDTO dto, Long orgId);

//    ClientInvoiceResponseDTO clientAction(Long invoiceId, ClientInvoiceActionDTO dto);

    ClientInvoiceResponseDTO getInvoiceById(Long invoiceId);

    List<ClientInvoiceResponseDTO> getInvoicesByOrg(Long orgId);

    List<ClientInvoiceResponseDTO> getInvoicesByClient(Long clientId);
    
    ClientInvoiceResponseDTO approveInvoice(Long invoiceId);

    ClientInvoiceResponseDTO rejectInvoice(Long invoiceId, String reason);

}
