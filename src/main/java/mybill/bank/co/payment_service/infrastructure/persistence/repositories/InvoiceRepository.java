package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {
    Optional<InvoiceEntity> findByInvoiceId(String invoiceId);
    List<InvoiceEntity> findByPayerId(Long id);
    List<InvoiceEntity> findByCompanyId(Long id);
    List<InvoiceEntity> findByPayerIdAndStatus(Long id, String status);
}
