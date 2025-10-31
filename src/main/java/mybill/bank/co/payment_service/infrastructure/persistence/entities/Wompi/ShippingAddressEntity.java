package mybill.bank.co.payment_service.infrastructure.persistence.entities.Wompi;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 *
 * @author Unicauca
 */
@Entity
@ToString
@Getter
@Setter
@Builder
@Table(name = "shipping_address")
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddressEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    private Long id;

    @Column(length = 200, nullable = false)
    private String addressLine1;

    @Column(length = 200)
    private String addressLine2;

    @Column(length = 100, nullable = false)
    private String country;

    @Column(length = 100, nullable = false)
    private String region;

    @Column(length = 100, nullable = false)
    private String city;

    @Column(length = 100, nullable = false)
    private Long phoneNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction")
    @ToString.Exclude
    private BankTransactionEntity transaction;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        ShippingAddressEntity that = (ShippingAddressEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }
}
