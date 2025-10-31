package mybill.bank.co.payment_service.application.services.payu;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.payu.GatewayTransaction;
import mybill.bank.co.payment_service.application.dto.request.payu.PayuTransactionRequest;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;
import mybill.bank.co.payment_service.application.ports.in.PayuPaymentUseCase;
import mybill.bank.co.payment_service.application.ports.payu.PayuGatewayPort;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentPayuService implements PayuPaymentUseCase {

    private final PayuGatewayPort payuGatewayPort;

    @Override
    public PayuResponse execute(PayuTransactionRequest paymentRequest) {
        PayuResponse paymentResponse = payuGatewayPort.createPayment(paymentRequest, null);
        return paymentResponse;
    }

    @Override
    public PayuResponse getTransactionStatus(GatewayTransaction transactionId) {
        PayuResponse paymentResponse = payuGatewayPort.getTransactionStatus(transactionId);
        return paymentResponse;
    }

}
