package mybill.bank.co.payment_service.application.dto.request.payu;

import lombok.Getter;
import lombok.Setter;

/**
 * Petición hacia el API de tokenización de PayU
 */
@Getter
@Setter
public class TokenizationRequest {
    private String language;
    private final String command = "CREATE_TOKEN";
    private Merchant merchant;
    private CardToken creditCardToken;

    @Getter
    @Setter
    public static class CardToken {
        private String payerId;
        private String name;
        private String identificationNumber;
        private String paymentMethod;
        private String number;
        private String expirationDate;
    }
}
