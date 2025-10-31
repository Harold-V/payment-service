package mybill.bank.co.payment_service.application.dto.response.payu;

import mybill.bank.co.payment_service.domain.models.TransactionStatus;

public record PayuResponse(
        String userId,
        String referenceCode,
        String transactionId,
        String orderId,
        String amount,
        TransactionStatus status,
        String paymentProvider,
        String paymentMethod,
        String message,
        String redirectUrl) {
}
