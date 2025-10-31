package mybill.bank.co.payment_service.infrastructure.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import mybill.bank.co.payment_service.domain.enumerations.InvoiceStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Date;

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
@Table(name = "invoice")
public class InvoiceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, unique = true)
    private Long id;

    @Column(length = 200, nullable = false)
    private String invoiceId; // Ej.  FE-2024-001234

    @Column(length = 200, nullable = false)
    private String invoiceName;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "payer", nullable = false, foreignKey = @ForeignKey(name = "fk_payer"))
    @ToString.Exclude
    private PayerEntity payer;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "company", nullable = false)
    @ToString.Exclude
    private CompanyEntity company;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @CreationTimestamp
    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date dateInit; //Fecha creación

    @UpdateTimestamp
    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date dateEnd; //Fecha vencimiento

    @Column(nullable = false)
    private Long totalInvoice;

    @Column
    private Long price;

    @Column
    private Double discount;

    @Column
    private Double taxes;
}
