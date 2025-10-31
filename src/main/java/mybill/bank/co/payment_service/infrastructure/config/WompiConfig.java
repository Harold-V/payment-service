package mybill.bank.co.payment_service.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WompiConfig {
    @Value("${wompi.private-key}")
    private String privateKey;

    @Value("${wompi.public-key}")
    private String publicKey;

    @Value("${wompi.events-key}")
    private String eventsKey;

    @Value("${wompi.integrity-secret}")
    private String integritySecret;

    public String getPrivateKey() { return privateKey; }
    public String getPublicKey() { return publicKey; }
    public String getEventsKey() { return eventsKey; }
    public String getIntegritySecret() { return integritySecret; }
}
