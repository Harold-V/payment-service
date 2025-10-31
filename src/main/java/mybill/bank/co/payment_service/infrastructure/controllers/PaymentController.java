package mybill.bank.co.payment_service.infrastructure.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.Wompi.PaymentRequestDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentResponseDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.PaymentStatusResponseDTO;
import mybill.bank.co.payment_service.application.ports.PaymentRepositoryPort;
import mybill.bank.co.payment_service.infrastructure.config.WompiConfig;
import mybill.bank.co.payment_service.infrastructure.persistence.repositories.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    private final PaymentRepositoryPort createPaymentUseCase;
     private final WompiConfig wompiConfig;
     private final PaymentRepository repo;

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> create(@RequestBody PaymentRequestDTO req) {
        PaymentResponseDTO resp = createPaymentUseCase.execute(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentStatusResponseDTO> status(@PathVariable String id) {
        return ResponseEntity.ok(createPaymentUseCase.getStatus(id));
    }

    // webhook endpoint
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestHeader Map<String,String> headers,
                                        @RequestBody Map<String,Object> body,
                                        HttpServletRequest request) {
        // header que suele traer wompi (puede variar): "X-Event-Checksum" o "x-event-checksum"
        String checksumHeader = headers.getOrDefault("x-event-checksum", headers.getOrDefault("X-Event-Checksum", null));
        String eventsKey = wompiConfig.getEventsKey();

        // validar firma basada en signature.properties (ver doc Wompi). Si la validación falla -> 400
        boolean valid = validateWompiEventSignature(body, eventsKey, checksumHeader);
        if (!valid) {
            log.warn("Webhook signature invalid");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        // procesar evento: buscar transaction info en body y actualizar PaymentEntity
        Map<String,Object> data = (Map<String,Object>) body.get("data");
        if (data != null) {
            // Wompi normalmente guarda transaction dentro de data.transaction o data mismo
            Map<String,Object> tx = null;
            if (data.get("transaction") instanceof Map) {
                tx = (Map<String,Object>) data.get("transaction");
            } else if (data.get("object") instanceof Map) {
                // en algunos eventos el objeto viene en "object"
                tx = (Map<String,Object>) data.get("object");
            } else if (data.get("data") instanceof Map) {
                tx = (Map<String,Object>) data.get("data");
            } else {
                tx = data;
            }

            if (tx != null) {
                String txId = tx.get("id") != null ? tx.get("id").toString() : null;
                String status = tx.get("status") != null ? tx.get("status").toString() : null;
                String reference = tx.get("reference") != null ? tx.get("reference").toString() : null;

                log.info("Webhook received txId={} status={} reference={}", txId, status, reference);

                if (reference != null) {
                    repo.findByReference(reference).ifPresent(entity -> {
                        entity.setStatus(status);
                        if (txId != null) entity.setWompiTransactionId(txId);
                        repo.save(entity);
                        log.info("Updated payment entity for reference={} -> status={}", reference, status);
                    });
                } else if (txId != null) {
                    // fallback: buscar por wompiTransactionId (si tienes ese campo indexado)
                    // OPTIONAL: implementar findByWompiTransactionId en repo
                    log.warn("Webhook: reference is null, txId={}", txId);
                }
            }
        }

        return ResponseEntity.ok().build();
    }

    // ----------------------
    // Helper: validar firma del evento Wompi
    // ----------------------
    private boolean validateWompiEventSignature(Map<String,Object> body, String eventsKey, String checksumHeader) {
        try {
            if (body == null) return false;

            // Intentamos leer signature desde payload: body.signature
            Object signatureObj = body.get("signature");
            if (!(signatureObj instanceof Map)) {
                log.warn("Webhook signature object not found in payload");
                return false;
            }
            Map<String,Object> signatureMap = (Map<String,Object>) signatureObj;

            // signatureMap expected keys: "signature" (string), "properties" (list), "timestamp" (string/number)
            String providedSignature = signatureMap.get("signature") != null ? signatureMap.get("signature").toString() : null;
            Object propsObj = signatureMap.get("properties");
            Object timestampObj = signatureMap.get("timestamp");

            if (providedSignature == null || propsObj == null || timestampObj == null) {
                // some providers may send checksum in headers instead; log and fallback to header
                log.warn("Webhook signature missing required fields; attempting header checksum fallback");
                if (checksumHeader == null) return false;
                // If you have header-based checksum approach, you'd reconstruct similarly and compare.
                return false;
            }

            List<String> properties;
            if (propsObj instanceof List) {
                properties = (List<String>) propsObj;
            } else {
                log.warn("signature.properties not a list");
                return false;
            }

            // concatenar en orden los valores de las properties
            StringBuilder sb = new StringBuilder();
            for (String propPath : properties) {
                Object val = getNestedValueByPath(body, propPath);
                if (val != null) sb.append(val.toString());
            }

            // añadir timestamp y eventsKey
            sb.append(timestampObj.toString());
            sb.append(eventsKey);

            String expected = sha256Hex(sb.toString());

            boolean ok = expected.equalsIgnoreCase(providedSignature);
            if (!ok) {
                log.warn("Webhook signature mismatch. expected={}, provided={}", expected, providedSignature);
            }
            return ok;
        } catch (Exception ex) {
            log.error("Error validating wompi webhook signature", ex);
            return false;
        }
    }

    // Helper: get nested value from body by path separated with '.'
    // e.g. "data.transaction.id" or "data.amount_in_cents"
    private Object getNestedValueByPath(Map<String,Object> root, String path) {
        String[] parts = path.split("\\.");
        Object cur = root;
        for (String p : parts) {
            if (!(cur instanceof Map)) return null;
            cur = ((Map<String,Object>)cur).get(p);
            if (cur == null) return null;
        }
        return cur;
    }

    // Helper: SHA256 hex
    private String sha256Hex(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error computing sha256", e);
        }
    }
}
