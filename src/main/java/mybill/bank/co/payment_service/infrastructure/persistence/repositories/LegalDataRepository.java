package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.LegalDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LegalDataRepository extends JpaRepository<LegalDataEntity, Long> {
    Optional<LegalDataEntity> findByNit(String nit);
    Optional<LegalDataEntity> findByPayerId(Long id);
}
