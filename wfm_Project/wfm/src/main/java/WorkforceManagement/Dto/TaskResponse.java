package WorkforceManagement.Dto;

import WorkforceManagement.Entities.TaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter

public class TaskResponse {


        private Long id;

        private String orderNo;

        private TaskStatus status;

        private LocalDate creationDate;

        private String customerName;

        private String customerMobile;

        private String customerEmail;

        private LocalDate proposedDate;
    }

