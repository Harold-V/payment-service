package mybill.bank.co.payment_service.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 *
 * @author Unicauca
 */
@Entity
@ToString
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "payer")
public class PayerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String email;

    @Column(length = 200, nullable = false)
    private String fullname;

    @Column(length = 100, nullable = false)
    private String phoneNumber;

    @OneToOne(mappedBy = "payer", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "legal")
    @ToString.Exclude
    private LegalDataEntity legalData;

    @OneToOne(mappedBy = "payer", fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice", foreignKey = @ForeignKey(name = "fk_invoice"))
    @ToString.Exclude
    private InvoiceEntity invoice;

    @OneToOne(mappedBy = "payer", fetch = FetchType.LAZY)
    @JoinColumn(name = "legal_representative", foreignKey = @ForeignKey(name = "fk_legal_representative"))
    @ToString.Exclude
    private LegalRepresentativeEntity legalRepresentative;
}
