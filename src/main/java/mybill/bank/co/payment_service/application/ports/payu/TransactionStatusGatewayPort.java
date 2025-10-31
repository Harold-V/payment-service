package mybill.bank.co.payment_service.application.ports.payu;

import mybill.bank.co.payment_service.application.dto.request.payu.GatewayTransaction;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;

public interface TransactionStatusGatewayPort {
    PayuResponse getTransactionStatus(GatewayTransaction transactionId);
}
