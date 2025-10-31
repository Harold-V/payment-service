package mybill.bank.co.payment_service.application.dto.response.Wompi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO principal para la respuesta de un pago.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDTO {
    private String id;
    private String created_at;
    private Long amount_in_cents;
    private String status;
    private String reference;
    private String customer_email;
    private String currency;
    private String payment_method_type;
    private PaymentMethodResponseDTO payment_method;
    private ShippingAddressResponseDTO shipping_address;
    private String redirect_url;
    private String payment_link_id;
}
