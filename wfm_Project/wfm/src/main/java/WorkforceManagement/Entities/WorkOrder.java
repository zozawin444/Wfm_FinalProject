package WorkforceManagement.Entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.time.LocalDate;

@Entity
@Table(
    name = "work_orders_sz",
    uniqueConstraints = @UniqueConstraint(columnNames = {"TECHNICIAN_ID", "PROPOSED_DATE", "SLOT"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "work_order_seq")
    @SequenceGenerator(
            name = "work_order_seq",
            sequenceName = "WORK_ORDER_SEQ",
            allocationSize = 1
    )
    private Long id;

    @CreationTimestamp
    @Column(name = "CREATION_DATE", nullable = false, updatable = false)
    private LocalDate creationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private TaskStatus status;

    @Column(name = "CUSTOMER_NAME", nullable = false)
    private String customerName;

    @Column(name = "CUSTOMER_MOBILE", nullable = false)
    private String customerMobile;

    @Column(name = "CUSTOMER_EMAIL")
    private String customerEmail;

    @Column(name = "PROPOSED_DATE", nullable = false)
    private LocalDate proposedDate;

    @Min(value = 1, message = "Slot must be between 1 and 6")
    @Max(value = 6, message = "Slot must be between 1 and 6")
    @Column(name = "SLOT", nullable = false)
    private Integer slot;

    @ManyToOne
    @JoinColumn(name = "TECHNICIAN_ID", nullable = false)
    private Technician technician;
}