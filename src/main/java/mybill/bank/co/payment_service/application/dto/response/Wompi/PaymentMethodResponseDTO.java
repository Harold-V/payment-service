package mybill.bank.co.payment_service.application.dto.response.Wompi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mybill.bank.co.payment_service.domain.enumerations.BanksType;
import mybill.bank.co.payment_service.domain.enumerations.DocumentType;

/**
 * DTO genérico para distintos métodos de pago.
 * Permite adaptarse a Nequi, PSE, Bancolombia, etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentMethodResponseDTO {
    private String phone_number;
    private BanksType bank;
    private DocumentType documentType;
    private String document_number;
}
