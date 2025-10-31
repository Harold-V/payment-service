package mybill.bank.co.payment_service.application.dto.response.payu;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PayUTransactionStatusRawResponse(
                String code,
                String error,
                Result result) {

        public record Result(
                        Payload payload) {
        }

        public record Payload(
                        String state,
                        String paymentNetworkResponseCode,
                        String paymentNetworkResponseErrorMessage,
                        String trazabilityCode,
                        String authorizationCode,
                        String pendingReason,
                        String responseCode,
                        String errorCode,
                        String responseMessage,
                        String transactionDate,
                        String transactionTime,
                        Long operationDate,
                        ExtraParameters extraParameters) {
        }

        public record ExtraParameters(
                        @JsonProperty("BANK_URL") String bankUrl,
                        @JsonProperty("TERMINAL_ID") String terminalId) {
        }
}
