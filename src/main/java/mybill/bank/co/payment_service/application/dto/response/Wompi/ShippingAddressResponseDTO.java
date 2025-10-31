package mybill.bank.co.payment_service.application.dto.response.Wompi;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la dirección de envío dentro de la respuesta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingAddressResponseDTO {
    private String address_line_1;
    private String country;
    private String region;
    private String city;
    private Long phone_number;
}