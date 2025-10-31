package mybill.bank.co.payment_service.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mybill.bank.co.payment_service.domain.enumerations.InvoiceStatus;

/**
 * DTO para devolver información de la factura.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceResponseDTO {
    private String companyName;
    private String invoiceNumber;
    private String issueDate;
    private String dueDate;
    private String amount;
    private InvoiceStatus status;
}
