package mybill.bank.co.payment_service.application.dto.request.Wompi;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la dirección de envío
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingAddressRequestDTO {

    @NotBlank
    private String address_line_1;

    private String address_line_2;

    @NotBlank
    private String country;

    @NotBlank
    private String region;

    @NotBlank
    private String city;

    @NotBlank
    private String name;

    @NotBlank
    private String phone_number;

    @NotBlank
    private String postal_code;
}
