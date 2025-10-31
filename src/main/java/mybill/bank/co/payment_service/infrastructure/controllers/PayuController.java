package mybill.bank.co.payment_service.infrastructure.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.payu.GatewayTransaction;
import mybill.bank.co.payment_service.application.dto.request.payu.PayuTransactionRequest;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;
import mybill.bank.co.payment_service.application.ports.in.PayuPaymentUseCase;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/payment/payu")
@RequiredArgsConstructor
@Slf4j
public class PayuController {
    private final PayuPaymentUseCase payuPaymentUseCase;

    @PostMapping("/pay")
    public ResponseEntity<PayuResponse> pay(@Valid @RequestBody PayuTransactionRequest request) {
        log.info("Realizando pago de: {}", request.userId());
        PayuResponse response = payuPaymentUseCase.execute(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transaction/status")
    public ResponseEntity<PayuResponse> getTransactionStatus(@RequestParam GatewayTransaction transactionId) {
        log.info("Consultando estado de la transacción: {}", transactionId);
        PayuResponse response = payuPaymentUseCase.getTransactionStatus(transactionId);
        return ResponseEntity.ok(response);
    }

}
