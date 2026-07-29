package WorkforceManagement.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateWorkOrderRequest {

    @NotBlank(message = "Customer Name is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Customer Name must contain letters and spaces only")
    private String customerName;

    @NotBlank(message = "Customer Mobile is required")
    @Pattern(regexp = "^\\d{11}$", message = "Customer Mobile must contain exactly 11 digits")
    private String customerMobile;

    @Email(message = "Customer Email must be a valid email")
    private String customerEmail;

    @NotNull(message = "Proposed Date is required")
    private LocalDate proposedDate;

    @NotNull(message = "Technician ID is required")
    private Long technicianId;
}