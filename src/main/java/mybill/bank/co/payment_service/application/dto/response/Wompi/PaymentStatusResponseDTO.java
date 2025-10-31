package mybill.bank.co.payment_service.application.dto.response.Wompi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentStatusResponseDTO {
    private String id;
    private String wompi_transaction_id;
    private String status;
    private Long amount_in_cents;
    private String currency;
    private String reference;
}
