package WorkforceManagement.Entities;

import javax.persistence.*;
import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor



public class Tasks {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "task_seq")
    @SequenceGenerator(
            name = "task_seq",
            sequenceName = "TASK_SEQ",
            allocationSize = 1
    )
    private Long id;
    @Column(name = "order_no", nullable = false, unique = true)
    private String orderNo;
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
    @CreationTimestamp
    private LocalDate creationDate;
    @NotNull(message = "Proposed date is required")
    @FutureOrPresent(message = "Proposed date must be today or in the future")
    @Column(nullable = false)
    private LocalDate proposedDate;
    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false,unique = true)
    private String customerMobile;

    private String customerEmail;

//    @Column(nullable = false)
//    private Long assignedTechnicianId;

}
