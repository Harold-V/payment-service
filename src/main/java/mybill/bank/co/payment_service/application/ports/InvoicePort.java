package mybill.bank.co.payment_service.application.ports;

import mybill.bank.co.payment_service.application.dto.response.InvoiceResponseDTO;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface InvoicePort {
    /**
     * Method to get all the invoices for a Payer.
     * @param id Payer's id
     * @return List of invoices for a Payer
     */
    ResponseEntity<List<InvoiceResponseDTO>> findInvoicesByPayerId(Long id);
}
