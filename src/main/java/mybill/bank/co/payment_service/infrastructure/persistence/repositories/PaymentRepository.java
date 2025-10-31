package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.Wompi.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    Optional<PaymentEntity> findByInternalId(String internalId);
    Optional<PaymentEntity> findByReference(String reference);
}
