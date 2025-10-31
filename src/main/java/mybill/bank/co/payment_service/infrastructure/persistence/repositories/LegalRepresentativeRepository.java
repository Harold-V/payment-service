package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.LegalRepresentativeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LegalRepresentativeRepository extends JpaRepository<LegalRepresentativeEntity, Long> {
    Optional<LegalRepresentativeEntity> findByDocumentNumber(String documentNumber);
    Optional<LegalRepresentativeEntity> findByEmail(String email);
    Optional<LegalRepresentativeEntity> findByCompanyId(Long id);
    Optional<LegalRepresentativeEntity> findByPayerId(Long id);
}
