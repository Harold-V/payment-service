package mybill.bank.co.payment_service.application.dto.request.Wompi;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para los datos del cliente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDataRequestDTO {

    @NotBlank
    private String phone_number;

    @NotBlank
    private String full_name;

    @NotBlank
    private String legal_id;

    @NotBlank
    private String legal_id_type;
}
