package mybill.bank.co.payment_service.application.ports;

import mybill.bank.co.payment_service.application.dto.request.Wompi.PaymentRequestDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentResponseDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentStatusResponseDTO;

import java.util.Optional;

public interface PaymentRepositoryPort {
    PaymentResponseDTO execute(PaymentRequestDTO request);
    PaymentStatusResponseDTO getStatus(String paymentId);
    PaymentResponseDTO save(PaymentRequestDTO payment);
    Optional<PaymentResponseDTO> findById(String id);
}
