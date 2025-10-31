package mybill.bank.co.payment_service.application.services.payu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import io.micrometer.common.lang.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mybill.bank.co.payment_service.application.dto.request.payu.GatewayTransaction;
import mybill.bank.co.payment_service.application.dto.request.payu.PayuTransactionRequest;
import mybill.bank.co.payment_service.application.dto.response.payu.PayUPaymentRawResponse;
import mybill.bank.co.payment_service.application.dto.response.payu.PayUTransactionStatusRawResponse;
import mybill.bank.co.payment_service.application.dto.response.payu.PayuResponse;
import mybill.bank.co.payment_service.application.ports.payu.PayuGatewayPort;
import mybill.bank.co.payment_service.domain.exceptions.GeneralException;
import mybill.bank.co.payment_service.domain.models.PaymentMethod;
import mybill.bank.co.payment_service.domain.models.PaymentType;
import mybill.bank.co.payment_service.domain.models.TransactionStatus;
import mybill.bank.co.payment_service.infrastructure.config.PayuConfig;

@Component
@RequiredArgsConstructor
@Slf4j
public class PayuGatewayImpl implements PayuGatewayPort {

    private final PayuConfig payuConfig;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final RestTemplate restTemplate;

    // Valor del IVA en Colombia
    private final BigDecimal taxRate = new BigDecimal("0.19");

    @Override
    public PayuResponse createPayment(PayuTransactionRequest request, PaymentMethod paymentMethod) {
        log.info("Procesando pago con PayU para usuario: {}", request.userId());

        String signature = createSignature(request, request.referenceCode());
        ObjectNode requestNode = createRequestBody(request, signature, request.referenceCode(),
                paymentMethod);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<ObjectNode> entity = new HttpEntity<>(requestNode, headers);

        try {
            ResponseEntity<ObjectNode> response = restTemplate.exchange(
                    payuConfig.getApi().getUrl() + "/payments-api/4.0/service.cgi",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<>() {
                    });

            ObjectNode body = response.getBody();
            if (body == null) {
                throw new IllegalStateException("La respuesta no contiene cuerpo (body es null)");
            }

            // Inyectar campos faltantes antes de mapear
            body.put("referenceCode", request.referenceCode());
            body.put("userId", request.userId());

            PayUPaymentRawResponse rawResponse = objectMapper.treeToValue(body, PayUPaymentRawResponse.class);
            return mapToPaymentResponse(rawResponse, request);

        } catch (Exception e) {
            log.error("Error procesando pago con PayU", e);
            return new PayuResponse(
                    request.userId(),
                    request.referenceCode(),
                    null,
                    null,
                    request.amount().toString(),
                    TransactionStatus.FAILED,
                    "PAYU",
                    request.paymentMethod().name(),
                    "Error al procesar el pago: " + e.getMessage(),
                    null);
        }
    }

    /**
     * Crea el cuerpo de la solicitud de pago como un objeto JSON.
     * 
     * @param rechargeRequest Detalles de la solicitud de recarga.
     * @param signature       La firma de la transacción.
     * @param referenceCode   El código de referencia único de la transacción.
     * @return El cuerpo de la solicitud como un objeto JSON.
     */
    private ObjectNode createRequestBody(PayuTransactionRequest rechargeRequest, String signature,
            String referenceCode, @Nullable PaymentMethod paymentMethod) {
        try {

            BigDecimal taxValue = rechargeRequest.amount().multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal taxReturnBase = rechargeRequest.amount().subtract(taxValue).setScale(2, RoundingMode.HALF_UP);
            String notifyUrl = payuConfig.getNotification().getNotifyUrl();
            // Crear el objeto JSON raíz
            ObjectNode rootNode = objectMapper.createObjectNode();
            rootNode.put("language", payuConfig.getTransaction().getLanguage());
            rootNode.put("command", "SUBMIT_TRANSACTION");

            // Información del comercio
            ObjectNode merchantNode = rootNode.putObject("merchant");
            merchantNode.put("apiKey", payuConfig.getApi().getKey());
            merchantNode.put("apiLogin", payuConfig.getApi().getLogin());

            // Información de la transacción
            ObjectNode transactionNode = rootNode.putObject("transaction");

            // Información de la orden
            ObjectNode orderNode = transactionNode.putObject("order");
            orderNode.put("accountId", payuConfig.getAccount().getId());
            orderNode.put("referenceCode", referenceCode);
            orderNode.put("description", rechargeRequest.description());
            orderNode.put("language", payuConfig.getTransaction().getLanguage());
            orderNode.put("signature", signature);
            orderNode.put("notifyUrl", notifyUrl);

            // Valores adicionales de la transacción
            ObjectNode additionalValuesNode = orderNode.putObject("additionalValues");

            // Valor de la transacción
            ObjectNode txValueNode = additionalValuesNode.putObject("TX_VALUE");
            txValueNode.put("value", rechargeRequest.amount());
            txValueNode.put("currency", "COP");

            // Valor del IVA
            ObjectNode txTaxNode = additionalValuesNode.putObject("TX_TAX");
            txTaxNode.put("value", taxValue);
            txTaxNode.put("currency", "COP");

            // Base gravable
            ObjectNode txTaxBaseNode = additionalValuesNode.putObject("TX_TAX_RETURN_BASE");
            txTaxBaseNode.put("value", taxReturnBase);
            txTaxBaseNode.put("currency", "COP");

            // Información del comprador
            ObjectNode buyerNode = orderNode.putObject("buyer");
            buyerNode.put("merchantBuyerId", rechargeRequest.userId());
            buyerNode.put("fullName", rechargeRequest.fullName());
            buyerNode.put("emailAddress", rechargeRequest.emailAddress());
            buyerNode.put("contactPhone", rechargeRequest.contactPhone());
            buyerNode.put("dniNumber", rechargeRequest.dniNumber());

            ObjectNode buyerShippingNode = buyerNode.putObject("shippingAddress");
            buyerShippingNode.put("street1", rechargeRequest.shippingAddress().street1());
            buyerShippingNode.put("street2", rechargeRequest.shippingAddress().street2());
            buyerShippingNode.put("city", rechargeRequest.shippingAddress().city());
            buyerShippingNode.put("state", rechargeRequest.shippingAddress().state());
            buyerShippingNode.put("country", payuConfig.getTransaction().getPaymentCountry());
            buyerShippingNode.put("postalCode", rechargeRequest.shippingAddress().postalCode());
            buyerShippingNode.put("phone", rechargeRequest.contactPhone());

            // Dirección de envío en la orden
            ObjectNode shippingAddressNode = orderNode.putObject("shippingAddress");
            shippingAddressNode.put("street1", rechargeRequest.shippingAddress().street1());
            shippingAddressNode.put("street2", rechargeRequest.shippingAddress().street2());
            shippingAddressNode.put("city", rechargeRequest.shippingAddress().city());
            shippingAddressNode.put("state", rechargeRequest.shippingAddress().state());
            shippingAddressNode.put("country", payuConfig.getTransaction().getPaymentCountry());
            shippingAddressNode.put("postalCode", rechargeRequest.shippingAddress().postalCode());
            shippingAddressNode.put("phone", rechargeRequest.contactPhone());

            // Información del pagador
            ObjectNode payerNode = transactionNode.putObject("payer");
            payerNode.put("merchantPayerId", rechargeRequest.userId());
            payerNode.put("fullName", rechargeRequest.fullName());
            payerNode.put("emailAddress", rechargeRequest.emailAddress());
            payerNode.put("contactPhone", rechargeRequest.contactPhone());
            payerNode.put("dniNumber", rechargeRequest.dniNumber());
            payerNode.put("dniType", rechargeRequest.dniType());

            // Dirección de envío del pagador
            ObjectNode billingAddressNode = payerNode.putObject("billingAddress");
            billingAddressNode.put("street1", rechargeRequest.shippingAddress().street1());
            billingAddressNode.put("street2", rechargeRequest.shippingAddress().street2());
            billingAddressNode.put("city", rechargeRequest.shippingAddress().city());
            billingAddressNode.put("state", rechargeRequest.shippingAddress().state());
            billingAddressNode.put("country", payuConfig.getTransaction().getPaymentCountry());
            billingAddressNode.put("postalCode", rechargeRequest.shippingAddress().postalCode());
            billingAddressNode.put("phone", rechargeRequest.contactPhone());

            if (rechargeRequest.paymentMethod() == PaymentType.CREDIT
                    || rechargeRequest.paymentMethod() == PaymentType.DEBIT) {

                ObjectNode creditCardNode = transactionNode.putObject("creditCard");

                if (paymentMethod != null) {
                    transactionNode.put("creditCardTokenId", paymentMethod.getTokenId());
                    creditCardNode.put("securityCode", paymentMethod.hasSecurityCode() ? paymentMethod.getSecurityCode()
                            : rechargeRequest.paymentMethodSecurityCode());
                } else {
                    transactionNode.put("paymentMethod", rechargeRequest.cardDetails().cardProvider());

                    // Información de la tarjeta de crédito
                    creditCardNode.put("number", rechargeRequest.cardDetails().creditCardNumber());
                    creditCardNode.put("securityCode", rechargeRequest.cardDetails().securityCode());
                    creditCardNode.put("expirationDate", rechargeRequest.cardDetails().expirationDate());
                    creditCardNode.put("name", rechargeRequest.cardDetails().cardHolderName());
                }

                // Parámetros extra
                ObjectNode extraParamsNode = transactionNode.putObject("extraParameters");
                extraParamsNode.put("INSTALLMENTS_NUMBER", 1); // Número de cuotas (1 para pago total)
            } else if (rechargeRequest.paymentMethod() == PaymentType.PSE) {
                transactionNode.put("paymentMethod", "PSE");

                ObjectNode extraParamsNode = transactionNode.putObject("extraParameters");
                extraParamsNode.put("RESPONSE_URL", payuConfig.getNotification().getResponseUrl());
                extraParamsNode.put("PSE_REFERENCE1", "127.0.0.1"); // TODO obtener IP del usuario
                extraParamsNode.put("FINANCIAL_INSTITUTION_CODE", rechargeRequest.pseCode());
                extraParamsNode.put("USER_TYPE", rechargeRequest.userType());
                extraParamsNode.put("PSE_REFERENCE2", rechargeRequest.dniType());
                extraParamsNode.put("PSE_REFERENCE3", rechargeRequest.dniNumber());
            } else {
                throw new IllegalArgumentException("Método de pago no soportado: " + rechargeRequest.paymentMethod());
            }

            // Tipo de transacción y país
            transactionNode.put("type", "AUTHORIZATION_AND_CAPTURE");
            transactionNode.put("paymentCountry", payuConfig.getTransaction().getPaymentCountry());

            // Información del dispositivo y navegador (Por Capturar)
            transactionNode.put("deviceSessionId", "vghs6tvkcle931686k1900o6e1");
            transactionNode.put("ipAddress", "127.0.0.1");
            transactionNode.put("cookie", "pt1t38347bs6jc9ruv2ecpv7o2");
            transactionNode.put("userAgent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            // Modo de prueba
            rootNode.put("test", payuConfig.getTransaction().isTest());

            return rootNode;
        } catch (Exception e) {
            log.error("Error al crear el cuerpo de la solicitud: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear el cuerpo de la solicitud: " + e.getMessage(), e);
        }
    }

    /**
     * Crea la firma digital para autenticar la transacción con PayU.
     * 
     * @param request       Detalles de la solicitud de recarga.
     * @param referenceCode El código de referencia único de la transacción.
     * @return La firma digital de la transacción.
     */
    private String createSignature(PayuTransactionRequest request, String referenceCode) {
        try {
            String raw = payuConfig.getApi().getKey() + "~" + payuConfig.getMerchant().getId() + "~" + referenceCode
                    + "~" + request.amount() + "~"
                    + "COP";
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Error generando la firma de PayU", e);
            throw new RuntimeException("Error generando la firma de PayU", e);
        }
    }

    @Override
    public PayuResponse getTransactionStatus(GatewayTransaction transactionId) {
        log.info("Consultando Transacción para: {}", transactionId);

        ObjectNode requestNode = createRequestBody(transactionId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<ObjectNode> entity = new HttpEntity<>(requestNode, headers);

        try {
            ResponseEntity<ObjectNode> response = restTemplate.exchange(
                    payuConfig.getApi().getUrl() + "/reports-api/4.0/service.cgi",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<>() {
                    });

            ObjectNode body = response.getBody();
            if (body == null)
                throw new IllegalStateException("Respuesta sin cuerpo");

            // Mapear al DTO raw
            PayUTransactionStatusRawResponse raw = objectMapper.treeToValue(body,
                    PayUTransactionStatusRawResponse.class);
            var result = raw.result();
            if (result == null)
                throw new GeneralException("Transacción no encontrada");

            var payload = raw.result().payload();

            return new PayuResponse(
                    null, // userId desconocido aquí
                    null, // referenceCode desconocido aquí
                    transactionId.gatewayTransactionId(),
                    null, // orderId desconocido
                    null, // amount no viene en esta consulta
                    mapStatus(payload.state()),
                    "PAYU",
                    null, // método de pago no especificado
                    payload.responseMessage(),
                    payload.extraParameters() != null ? payload.extraParameters().bankUrl() : null);

        } catch (GeneralException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error consultando estado de transacción con PayU", e);
            throw new RuntimeException("Error al consultar el estado", e);
        }
    }

    /**
     * Crea el cuerpo de la solicitud para consultar el estado de una transacción.
     * 
     * @param transactionId El identificador de la transacción.
     * @return El cuerpo de la solicitud como un objeto JSON.
     */
    private ObjectNode createRequestBody(GatewayTransaction transactionId) {
        try {
            // Crear el objeto JSON raíz
            ObjectNode rootNode = objectMapper.createObjectNode();
            rootNode.put("test", payuConfig.getTransaction().isTest());
            rootNode.put("language", payuConfig.getTransaction().getLanguage());
            rootNode.put("command", "TRANSACTION_RESPONSE_DETAIL");

            // Información del comercio
            ObjectNode merchantNode = rootNode.putObject("merchant");
            merchantNode.put("apiLogin", payuConfig.getApi().getLogin());
            merchantNode.put("apiKey", payuConfig.getApi().getKey());

            ObjectNode detailsNode = rootNode.putObject("details");
            detailsNode.put("transactionId", transactionId.gatewayTransactionId());

            return rootNode;
        } catch (Exception e) {
            log.error("Error al crear el cuerpo de la solicitud: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear el cuerpo de la solicitud: " + e.getMessage(), e);
        }
    }

    private PayuResponse mapToPaymentResponse(PayUPaymentRawResponse raw, PayuTransactionRequest request) {
        var transaction = raw.transactionResponse();

        // Validar que transaction no sea null
        if (transaction == null) {
            log.error("TransactionResponse es null en la respuesta de PayU");
            return new PayuResponse(
                    request.userId(),
                    request.referenceCode(),
                    null,
                    null,
                    request.amount().toString(),
                    TransactionStatus.FAILED,
                    "PAYU",
                    request.paymentMethod().name(),
                    "Error: No se recibió información de la transacción",
                    null);
        }

        // Obtener extraParameters y additionalInfo de forma segura
        var extra = transaction.extraParameters();
        var info = transaction.additionalInfo();

        // Determinar método de pago de forma segura
        String paymentMethod = (info != null && info.cardType() != null)
                ? info.cardType()
                : request.paymentMethod().name();

        // Obtener URL de redirección de forma segura
        String redirectUrl = (extra != null) ? extra.bankUrl() : null;

        // Mapear estado de forma segura
        TransactionStatus status = (transaction.state() != null)
                ? mapStatus(transaction.state())
                : TransactionStatus.FAILED;

        return new PayuResponse(
                request.userId(),
                request.referenceCode(),
                transaction.transactionId(),
                transaction.orderId() != null ? transaction.orderId().toString() : null,
                request.amount().toString(),
                status,
                "PAYU",
                paymentMethod,
                transaction.responseMessage() != null
                        ? transaction.responseMessage()
                        : "Sin mensaje de respuesta",
                redirectUrl);
    }

    private TransactionStatus mapStatus(String status) {
        status = status.toUpperCase();
        try {
            return TransactionStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
        }
        switch (status) {
            case "COMPLETED":
                return TransactionStatus.APPROVED;
            case "DECLINED":
                return TransactionStatus.REJECTED;
            case "EXPIRED":
            case "CANCELED":
            case "ERROR":
                return TransactionStatus.FAILED;
            case "WAITING_FOR_CONFIRMATION":
                return TransactionStatus.PENDING;
            case "PARTIALLY_REFUNDED":
                return TransactionStatus.REFUNDED;
            default:
                return null;
        }
    }

}
