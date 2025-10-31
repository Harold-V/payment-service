package mybill.bank.co.payment_service.application.ports;

import mybill.bank.co.payment_service.application.dto.request.Wompi.WompiTransactionRequestDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.WompiTransactionResponseDTO;

public interface WompiGatewayPort {
    WompiTransactionResponseDTO createTransaction(WompiTransactionRequestDTO req);
    WompiTransactionResponseDTO getTransaction(String transactionId);
}
