package WorkforceManagement.Dto;

import WorkforceManagement.Entities.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderResponse {

    private Long id;

    private LocalDate creationDate;

    private TaskStatus status;

    private String customerName;

    private String customerMobile;

    private String customerEmail;

    private LocalDate proposedDate;

    private Integer slot;

    private TechnicianResponse technician;
}