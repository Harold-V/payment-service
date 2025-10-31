package mybill.bank.co.payment_service.domain.models;

import java.util.UUID;
import com.google.common.base.Strings;

import lombok.AllArgsConstructor;
import lombok.Getter;

/*
 * Representa una billetera digital para un usuario.
 * Permite realizar recargas y deducciones de saldo.
 */
@AllArgsConstructor
@Getter
public class PaymentMethod {

    /**
     * ID único del método de pago.
     */
    private final UUID id;

    /**
     * Número enmascarado de la tarjeta, e.g. 403799******1984
     */
    private final String maskedNumber;

    /**
     * Token que representa a la tarjeta y puede ser usado para realizar
     * pagos con el proveedor seleccionado. Un token se relaciona con
     * un proveedor específico
     */
    private final String tokenId;

    /**
     * Proveedor de pago utilizado para transacciones.
     * Este campo se utiliza para identificar el sistema de pagos que generó
     * el token de la tarjeta.
     * Utiliza el valor del {@link PaymentProvider}.
     */
    private final PaymentProvider paymentProvider; // Proveedor de pago (PayU, MercadoPago, etc.)

    /**
     * ID de la billetera asociada al método de pago.
     */
    private final UUID walletId;

    /**
     * Indica el proveedor de la tarjeta de crédito (e.g. VISA, MasterCard)
     */
    private final String cardProvider;

    /**
     * Indica el tipo de tarjeta (DÉBITO o CRÉDITO).
     * Utiliza el valor del {@link CardType}.
     */
    private final CardType cardType;

    /**
     * Código de seguridad. Campo opcional, que si no se guarda al crear el método
     * de pago
     * entonces debe enviarse al realizar compras
     */
    private String securityCode;

    public boolean hasSecurityCode() {
        return !Strings.isNullOrEmpty(securityCode);
    }

}
