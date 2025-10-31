package mybill.bank.co.payment_service.application.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.Wompi.PaymentMethodRequestDTO;
import mybill.bank.co.payment_service.application.dto.request.Wompi.PaymentRequestDTO;
import mybill.bank.co.payment_service.application.dto.request.Wompi.WompiTransactionRequestDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentResponseDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentStatusResponseDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.WompiTransactionResponseDTO;
import mybill.bank.co.payment_service.application.ports.PaymentRepositoryPort;
import mybill.bank.co.payment_service.application.ports.WompiGatewayPort;
import mybill.bank.co.payment_service.infrastructure.config.Crypto;
import mybill.bank.co.payment_service.infrastructure.config.WompiConfig;
import mybill.bank.co.payment_service.infrastructure.persistence.entities.Wompi.PaymentEntity;
import mybill.bank.co.payment_service.infrastructure.persistence.repositories.PaymentRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements PaymentRepositoryPort {
    private final PaymentRepository repo;
    private final WompiGatewayPort wompiGateway;
    private final WompiConfig  wompiConfig;

    @Override
    public PaymentResponseDTO execute(PaymentRequestDTO request) {
        // 1) persistir mínimo
        PaymentResponseDTO saved = save(request);

        // build payment_method for Wompi
        Object paymentMethodForWompi = null;
        if (request.getPayment_method() != null) {
            PaymentMethodRequestDTO pm = request.getPayment_method();
            Map<String,Object> pmMap = new HashMap<>();
            pmMap.put("type", pm.getType());

            if ("NEQUI".equalsIgnoreCase(pm.getType())) {
                // preferir phoneNumber coming as String
                String phone = pm.getPhone_number();
                pmMap.put("phone_number", phone);
            } else if ("CARD".equalsIgnoreCase(pm.getType())) {
                pmMap.put("token", pm.getToken());
            } else {
                // otros métodos: adaptar según necesidad
                if (pm.getPhone_number() != null) pmMap.put("phone_number", pm.getPhone_number());
                if (pm.getToken() != null) pmMap.put("token", pm.getToken());
            }
            paymentMethodForWompi = pmMap;
        }

        // obtener integrity secret desde config (inyectar wompiConfig en PaymentService)
        String integrity = wompiConfig.getIntegritySecret();
        String reference = request.getReference(); // ej "order-1001"
        Long amount = request.getAmount_in_cents(); // 250000
        String currency = request.getCurrency(); // "COP"

// concatenar en exacto orden: "<reference><amount><currency><integritySecret>"
        String toSign = reference + amount.toString() + currency + integrity;
        String signature = Crypto.sha256Hex(toSign);
        log.info("Calculated signature for reference={} -> {}", reference, signature);

// (opcional) guarda signature en DTO request para trazabilidad
        request.setSignature(signature);

        WompiTransactionRequestDTO wompiReq = WompiTransactionRequestDTO.builder()
                .amount_in_cents(request.getAmount_in_cents())
                .currency(request.getCurrency())
                .customer_email(request.getCustomer_email())
                .reference(request.getReference())
                .redirect_url(request.getRedirect_url())
                .acceptance_token(request.getAcceptance_token())
                .payment_method(paymentMethodForWompi)
                .signature(signature)
                .build();

        WompiTransactionResponseDTO wompiResp = wompiGateway.createTransaction(wompiReq);

        // actualiza entidad persistida (ej: PaymentEntity) con ids de Wompi
        if (wompiResp != null) {
            saved.setPayment_link_id(wompiResp.getPayment_link_id());
            saved.setStatus(wompiResp.getStatus());
        }
        // update saved with Wompi response (and persist if quieres)
        saved.setPayment_link_id(wompiResp != null ? wompiResp.getPayment_link_id() : null);
        saved.setStatus(wompiResp != null ? wompiResp.getStatus() : "ERROR");

        return saved;
    }

    @Override
    public PaymentStatusResponseDTO getStatus(String paymentId) {
        Optional<PaymentResponseDTO> opt = findById(paymentId);
        if (opt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
        PaymentResponseDTO db = opt.get();
        // si tienes wompiTransactionId guardado, consulta Wompi:
        // para simplificar: si db.payment_link_id no es null -> get from Wompi
        if (db.getPayment_link_id() != null) {
            WompiTransactionResponseDTO wompiResp = wompiGateway.getTransaction(db.getPayment_link_id());
            return PaymentStatusResponseDTO.builder()
                    .id(db.getId())
                    .wompi_transaction_id(wompiResp.getId())
                    .status(wompiResp.getStatus())
                    .amount_in_cents(wompiResp.getAmount_in_cents())
                    .currency(wompiResp.getCurrency())
                    .reference(wompiResp.getReference())
                    .build();
        } else {
            // fallback: devolver lo de BD
            return PaymentStatusResponseDTO.builder()
                    .id(db.getId())
                    .status(db.getStatus())
                    .amount_in_cents(db.getAmount_in_cents())
                    .currency(db.getCurrency())
                    .reference(db.getReference())
                    .build();
        }
    }

    @Override
    public PaymentResponseDTO save(PaymentRequestDTO payment) {
        String uuid = UUID.randomUUID().toString();
        PaymentEntity entity = PaymentEntity.builder()
                .internalId(uuid)
                .amountInCents(payment.getAmount_in_cents())
                .currency(payment.getCurrency())
                .customerEmail(payment.getCustomer_email())
                .reference(payment.getReference())
                .status("PENDING")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        PaymentEntity saved = repo.save(entity);
        return PaymentResponseDTO.builder()
                .id(saved.getInternalId())
                .amount_in_cents(saved.getAmountInCents())
                .currency(saved.getCurrency())
                .customer_email(saved.getCustomerEmail())
                .reference(saved.getReference())
                .status(saved.getStatus())
                .build();
    }

    @Override
    public Optional<PaymentResponseDTO> findById(String id) {
        return repo.findByInternalId(id)
                .map(e -> PaymentResponseDTO.builder()
                        .id(e.getInternalId())
                        .amount_in_cents(e.getAmountInCents())
                        .currency(e.getCurrency())
                        .customer_email(e.getCustomerEmail())
                        .reference(e.getReference())
                        .status(e.getStatus())
                        .build());
    }
}
