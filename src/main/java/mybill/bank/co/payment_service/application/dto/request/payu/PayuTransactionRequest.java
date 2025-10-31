package mybill.bank.co.payment_service.application.dto.request.payu;

import java.math.BigDecimal;
import java.util.UUID;

import mybill.bank.co.payment_service.domain.models.PaymentProvider;
import mybill.bank.co.payment_service.domain.models.PaymentType;

/**
 * Representa una solicitud de recarga en el sistema de pagos.
 * Esta clase contiene toda la información necesaria para procesar una recarga,
 * ya sea a través de tarjeta de crédito/débito o mediante PSE.
 * 
 * <p>
 * Este record incluye detalles sobre el usuario, el pago y los datos de la
 * tarjeta de crédito o del pago por PSE.
 * </p>
 */
public record PayuTransactionRequest(
                /**
                 * Identificador único del usuario que realiza la recarga.
                 * Este campo es obligatorio para asociar la recarga al usuario correspondiente.
                 */
                String userId,

                /**
                 * Identificador único de la transacción de recarga.
                 * Este campo es generado automáticamente y se utiliza para rastrear la
                 * transacción.
                 */
                String referenceCode,

                /**
                 * El monto de la recarga a realizar. Debe ser una cantidad positiva.
                 */
                BigDecimal amount,

                /**
                 * La moneda en la que se realiza la recarga. el valor por defecto es
                 * COP.
                 */
                String currency,

                /**
                 * El proveedor de pagos utilizado para procesar la transacción, por ejemplo,
                 * PayU.
                 */
                PaymentProvider paymentProvider,

                /**
                 * El método de pago utilizado, como tarjeta de crédito o débito, PSE.
                 */
                PaymentType paymentMethod,

                /**
                 * Descripción adicional de la transacción.
                 */
                String description,

                /**
                 * Nombre completo del titular de la cuenta o usuario que está realizando la
                 * recarga.
                 */
                String fullName,

                /**
                 * Dirección de correo electrónico del usuario.
                 * Este campo es necesario para la comunicación de transacciones o problemas
                 * relacionados con el pago.
                 */
                String emailAddress,

                /**
                 * Número de teléfono de contacto del usuario.
                 * Este campo se puede utilizar para contacto directo en caso de problemas con
                 * la transacción.
                 */
                String contactPhone,

                /**
                 * Número de identificación del usuario. Puede ser un número de documento de
                 * identidad o similar.
                 */
                String dniNumber,

                /**
                 * Tipo de documento de identificación utilizado por el usuario, como DNI,
                 * pasaporte, CC, etc.
                 */
                String dniType,

                /**
                 * Dirección de envío asociada con el pago. Utilizado para pagos que involucren
                 * productos físicos.
                 */
                ShippingAddress shippingAddress,

                /**
                 * ID de un método de pago previamente guardado por el usuario. Este campo sólo
                 * se
                 * utiliza cuando el usuario desea pagar con tarjeta de crédito o débito.
                 */
                UUID paymentMethodId,

                /**
                 * Código de seguridad de 3 dígitos de la tarjeta. Se requiere cuando se envía
                 * payment_method_id y el método de pago no tiene registrado el código de
                 * seguridad
                 * en la base de datos (hasSecurityCode es false)
                 */
                String paymentMethodSecurityCode,

                /**
                 * Este campo solo se utiliza cuando el usuario desea pagar con tarjeta de
                 * crédito o débito y el campo <b>paymentMethodId</b> no se ha fijado.
                 * Contiene los detalles de la tarjeta de crédito/débito proporcionada por el
                 * usuario.
                 */
                CardDetails cardDetails,

                /**
                 * Este campo solo se utiliza cuando el usuario desea pagar mediante PSE (Pago
                 * Seguro en Línea).
                 * Define el tipo de usuario relacionado con la transacción (por ejemplo,
                 * Persona Natural (N) o Persona Juridica (J)).
                 */
                String userType,
                /**
                 * Código de la entidad bancaria que se requiere cuando se desea pagar mediante
                 * PSE.
                 * Se obtiene del listado de bancos disponibles en PSE
                 */
                String pseCode) {

        public PayuTransactionRequest {
                if (currency == null) {
                        currency = "COP";
                }
                referenceCode = UUID.randomUUID().toString() + String.valueOf(System.currentTimeMillis()) + "-"
                                + userId;
        }

}
