package mybill.bank.co.payment_service.application.services;

import mybill.bank.co.payment_service.application.dto.response.InvoiceResponseDTO;
import mybill.bank.co.payment_service.application.ports.InvoicePort;
import mybill.bank.co.payment_service.infrastructure.persistence.entities.InvoiceEntity;
import mybill.bank.co.payment_service.infrastructure.persistence.repositories.InvoiceRepository;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

public class InvoiceService implements InvoicePort {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository){
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public ResponseEntity<List<InvoiceResponseDTO>> findInvoicesByPayerId(Long id) {
        List<InvoiceEntity> invoices = invoiceRepository.findByPayerId(id);
        List<InvoiceResponseDTO> invoicesToSend = new ArrayList<>();
        if(!invoices.isEmpty()){
            for (InvoiceEntity invoice : invoices){
                InvoiceResponseDTO dto = new InvoiceResponseDTO();
                dto.setInvoiceNumber(invoice.getInvoiceId());
                dto.setCompanyName(invoice.getInvoiceName());
                dto.setStatus(invoice.getStatus());
                dto.setDueDate(invoice.getDateInit().toString());
                dto.setIssueDate(invoice.getDateEnd().toString());
                invoicesToSend.add(dto);
            }
            return ResponseEntity.ok().body(invoicesToSend);
        }
        return ResponseEntity.ok().body(invoicesToSend);
    }
}
