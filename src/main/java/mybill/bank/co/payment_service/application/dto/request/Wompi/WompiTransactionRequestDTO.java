package mybill.bank.co.payment_service.application.dto.request.Wompi;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WompiTransactionRequestDTO {
    private Long amount_in_cents;
    private String currency;
    private String customer_email;
    private String reference;
    private String redirect_url;
    private String acceptance_token;
    private Object payment_method; // para simplificar: puede ser Map o un DTO concreto (NequiPaymentRequestDTO)
    private String signature;
}