package mybill.bank.co.payment_service.application.ports.in;

import mybill.bank.co.payment_service.application.dto.request.payu.GatewayTransaction;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;

/**
 * Caso de uso para obtener el estado de una transacción a traves del api de
 * payu.
 */
public interface GetTransactionStatusPayuUseCase {
    PayuResponse getTransactionStatus(GatewayTransaction transactionId);
}
