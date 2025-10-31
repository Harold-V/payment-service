package mybill.bank.co.payment_service.application.dto.request.Wompi;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para información del método de pago
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentMethodRequestDTO {

    @NotBlank
    private String type;

    @NotBlank
    private String token;

    @Min(1)
    private Integer installments;

    private String phone_number;
}

