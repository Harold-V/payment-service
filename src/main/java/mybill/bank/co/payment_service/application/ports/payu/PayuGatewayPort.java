package mybill.bank.co.payment_service.application.ports.payu;

import jakarta.annotation.Nullable;
import mybill.bank.co.payment_service.application.dto.request.payu.PayuTransactionRequest;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;
import mybill.bank.co.payment_service.domain.models.PaymentMethod;

public interface PayuGatewayPort extends TransactionStatusGatewayPort {

    PayuResponse createPayment(PayuTransactionRequest request, @Nullable PaymentMethod paymentMethod);

}
