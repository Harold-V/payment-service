package mybill.bank.co.payment_service.application.dto.response.Wompi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WompiTransactionResponseDTO {
    private String id;
    private String status;
    private Long amount_in_cents;
    private String currency;
    private String reference;
    private String payment_link_id;
    private Map<String, Object> raw; // por si quieres mantener la respuesta completa
}
