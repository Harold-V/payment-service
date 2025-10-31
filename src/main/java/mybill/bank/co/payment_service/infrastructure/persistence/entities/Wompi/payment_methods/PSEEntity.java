package mybill.bank.co.payment_service.infrastructure.persistence.entities.Wompi.payment_methods;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import mybill.bank.co.payment_service.domain.enumerations.BanksType;
import mybill.bank.co.payment_service.domain.enumerations.DocumentType;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 *
 * @author Unicauca
 */
@Entity
@Table(name = "pse_account")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PSEEntity extends PaymentMethodEntity {
    @Enumerated(EnumType.STRING)
    private BanksType bank;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @Column(length = 100, nullable = false)
    private String documentNumber;
}
