package WorkforceManagement.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class UpdateWorkOrderRequest {
    private String customerName;

    private String customerMobile;

    private String customerEmail;

    private LocalDate proposedDate;

    private Long technicianId;

}
