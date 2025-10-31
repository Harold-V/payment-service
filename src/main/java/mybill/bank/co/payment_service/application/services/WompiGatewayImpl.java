package mybill.bank.co.payment_service.application.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.Wompi.WompiTransactionRequestDTO;
import mybill.bank.co.payment_service.application.dto.response.Wompi.WompiTransactionResponseDTO;
import mybill.bank.co.payment_service.application.ports.WompiGatewayPort;
import mybill.bank.co.payment_service.infrastructure.config.WebClientConfig;
import mybill.bank.co.payment_service.infrastructure.config.WompiConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class WompiGatewayImpl implements WompiGatewayPort {
    private final WebClient wompiWebClient;
    private final WompiConfig wompiConfig;

    @Override
    public WompiTransactionResponseDTO createTransaction(WompiTransactionRequestDTO req) {
        try {
            log.info("Calling Wompi /transactions - reference={}, amount={}, currency={}",
                    req.getReference(), req.getAmount_in_cents(), req.getCurrency());

            // construir body exactamente como Wompi espera
            Map<String, Object> body = new HashMap<>();
            body.put("amount_in_cents", req.getAmount_in_cents());
            body.put("currency", req.getCurrency());
            body.put("customer_email", req.getCustomer_email());
            body.put("reference", req.getReference());
            body.put("redirect_url", req.getRedirect_url());
            body.put("acceptance_token", req.getAcceptance_token());
            body.put("payment_method", req.getPayment_method());
            if (req.getSignature() != null) body.put("signature", req.getSignature());

            // LOG de request (sin secretos): puedes loguear body excepto acceptance_token / signature si no quieres exponerlos
            Map<String,Object> debugBody = new HashMap<>(body);
            debugBody.remove("acceptance_token");
            debugBody.remove("signature");
            log.debug("Wompi request body (sanitized): {}", debugBody);

            Map<String,Object> resp = wompiWebClient.post()
                    .uri("/transactions")
                    .header("Authorization", "Bearer " + wompiConfig.getPrivateKey()) // private key para transacciones
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String,Object>>() {})
                    .block();

            // normalizar / mapear respuesta
            if (resp != null && resp.get("data") instanceof Map) {
                Map<String,Object> data = (Map<String,Object>) resp.get("data");
                Map<String,Object> tx = data.containsKey("transaction") && data.get("transaction") instanceof Map
                        ? (Map<String,Object>) data.get("transaction")
                        : data;

                return WompiTransactionResponseDTO.builder()
                        .id(tx.get("id") != null ? tx.get("id").toString() : null)
                        .status(tx.get("status") != null ? tx.get("status").toString() : null)
                        .amount_in_cents(tx.get("amount_in_cents") != null ? Long.valueOf(tx.get("amount_in_cents").toString()) : null)
                        .currency(tx.get("currency") != null ? tx.get("currency").toString() : null)
                        .reference(tx.get("reference") != null ? tx.get("reference").toString() : null)
                        .payment_link_id(tx.get("payment_link_id") != null ? tx.get("payment_link_id").toString() : null)
                        .raw(resp)
                        .build();
            } else {
                log.warn("Wompi returned null or unexpected body: {}", resp);
                return WompiTransactionResponseDTO.builder()
                        .status("ERROR")
                        .raw(resp)
                        .build();
            }
        } catch (WebClientResponseException e) {
            // aquí obtenemos el cuerpo de error que Wompi devolvió (muy importante)
            String bodyString = e.getResponseBodyAsString();
            log.error("Wompi returned error: {} - {}", e.getRawStatusCode(), bodyString);

            // devolver DTO con raw error para que la capa superior lo muestre/guarde sin lanzar 500
            Map<String,Object> raw = new HashMap<>();
            raw.put("httpStatus", e.getRawStatusCode());
            raw.put("body", bodyString);

            return WompiTransactionResponseDTO.builder()
                    .status("ERROR")
                    .raw(raw)
                    .build();
        } catch (Exception ex) {
            log.error("Unexpected error calling Wompi", ex);
            return WompiTransactionResponseDTO.builder()
                    .status("ERROR")
                    .raw(Map.of("error", ex.getMessage()))
                    .build();
        }
    }

    @Override
    public WompiTransactionResponseDTO getTransaction(String transactionId) {
        try {
            Map<String, Object> resp = wompiWebClient.get()
                    .uri("/transactions/{id}", transactionId)
                    .header("Authorization", "Bearer " + wompiConfig.getPrivateKey())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            return mapWompiResponse(resp);
        } catch (WebClientResponseException e) {
            log.error("Wompi getTransaction error: {} - {}", e.getRawStatusCode(), e.getResponseBodyAsString());
            return WompiTransactionResponseDTO.builder()
                    .status("ERROR")
                    .raw(Map.of("error", e.getResponseBodyAsString()))
                    .build();
        }
    }

    private WompiTransactionResponseDTO mapWompiResponse(Map<String, Object> resp) {
        if (resp == null) return null;
        Object dataObj = resp.get("data");
        if (dataObj instanceof Map) {
            Map<String, Object> data = (Map<String, Object>) dataObj;
            // Wompi podría devolver data.transaction o data directamente
            Map<String, Object> tx = null;
            if (data.containsKey("transaction") && data.get("transaction") instanceof Map) {
                tx = (Map<String, Object>) data.get("transaction");
            } else {
                tx = data;
            }
            if (tx != null) {
                String id = tx.get("id") != null ? tx.get("id").toString() : null;
                String status = tx.get("status") != null ? tx.get("status").toString() : null;
                Long amount = tx.get("amount_in_cents") != null ? Long.valueOf(tx.get("amount_in_cents").toString()) : null;
                String currency = tx.get("currency") != null ? tx.get("currency").toString() : null;
                String reference = tx.get("reference") != null ? tx.get("reference").toString() : null;
                String paymentLinkId = tx.get("payment_link_id") != null ? tx.get("payment_link_id").toString() : null;
                return WompiTransactionResponseDTO.builder()
                        .id(id)
                        .status(status)
                        .amount_in_cents(amount)
                        .currency(currency)
                        .reference(reference)
                        .payment_link_id(paymentLinkId)
                        .raw(resp)
                        .build();
            }
        }
        return WompiTransactionResponseDTO.builder()
                .status("ERROR")
                .raw(resp)
                .build();
    }
}
