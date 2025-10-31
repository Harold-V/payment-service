package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.CompanyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<CompanyEntity, Long> {
    Optional<CompanyEntity> findByLegalRepresentativeId(Long id);
    Optional<CompanyEntity> findByInvoiceId(Long id);
    Optional<CompanyEntity> findByEmail(String email);
    Optional<CompanyEntity> findByNit(String nit);
    List<CompanyEntity> findByType(String type);
}
