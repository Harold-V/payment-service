package mybill.bank.co.payment_service.application.dto.request.Wompi;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

/**
 * DTO para solicitudes de pago (Payment Request)
 * Basado en el formato de Wompi API
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestDTO {

    @NotBlank
    private String acceptance_token;

    @Positive
    private Long amount_in_cents;

    @NotBlank
    private String currency;

    @NotBlank
    private String signature;

    @Email
    @NotBlank
    private String customer_email;

    private PaymentMethodRequestDTO payment_method;

    private Long payment_source_id;

    @NotBlank
    private String redirect_url;

    @NotBlank
    private String reference;

    @NotNull
    private ZonedDateTime expiration_time;

    private CustomerDataRequestDTO customer_data;

    private ShippingAddressRequestDTO shipping_address;
}