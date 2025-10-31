package mybill.bank.co.payment_service.infrastructure.persistence.entities.Wompi.payment_methods;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 *
 * @author Unicauca
 */
@Entity
@Table(name = "nequi_account")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NequiEntity extends PaymentMethodEntity {
    @Column(length = 100, nullable = false)
    private String phoneNumberAccount;
}
