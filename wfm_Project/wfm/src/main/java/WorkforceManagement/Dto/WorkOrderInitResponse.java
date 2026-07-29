package WorkforceManagement.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderInitResponse {

    private LocalDate defaultDate;

    private List<LocalDate> availableDates;

    private List<TechnicianResponse> availableTechnicians;
}