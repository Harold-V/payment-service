package mybill.bank.co.payment_service.application.ports.in;

import mybill.bank.co.payment_service.application.dto.request.payu.PayuTransactionRequest;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;

public interface PayuPaymentUseCase extends GetTransactionStatusPayuUseCase {
    PayuResponse execute(PayuTransactionRequest request);

}
