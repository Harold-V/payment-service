package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.PayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PayerRepository extends JpaRepository<PayerEntity, Long> {
    Optional<PayerEntity> findByEmail(String email);
    Optional<PayerEntity> findByLegalDataId(Long id);
    Optional<PayerEntity> findByInvoiceId(Long id);
    Optional<PayerEntity> findByLegalRepresentativeId(Long id);
}
