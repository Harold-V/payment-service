package mybill.bank.co.payment_service.infrastructure.persistence.repositories;

import mybill.bank.co.payment_service.infrastructure.persistence.entities.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {
    List<DocumentEntity> findByCompanyId(Long id);
    List<DocumentEntity> findByFileType(String fileType);
    Optional<DocumentEntity> findByFileName(String fileName);
}
