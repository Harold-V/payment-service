package mybill.bank.co.payment_service.infrastructure.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.response.InvoiceResponseDTO;
import mybill.bank.co.payment_service.application.ports.InvoicePort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final InvoicePort invoicePort;

    /**
     * Method to get all the invoices for a Payer.
     * @param id Payer's id
     * */
    @GetMapping("/{id}")
    public ResponseEntity<List<InvoiceResponseDTO>> getAllInvoicesByPayerId(@PathVariable(value = "id") Long id){
        return invoicePort.findInvoicesByPayerId(id);
    }
}
