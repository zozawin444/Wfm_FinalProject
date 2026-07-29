package WorkforceManagement.Controllers;

import WorkforceManagement.Dto.*;
import WorkforceManagement.Service.WorkOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @GetMapping
    public ResponseEntity<List<WorkOrderResponse>> getAllWorkOrders() {
        return ResponseEntity.ok(workOrderService.getAllWorkOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderResponse> getWorkOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.getWorkOrderById(id));
    }

    @GetMapping("/init")
    public ResponseEntity<WorkOrderInitResponse> initialize() {
        return ResponseEntity.ok(workOrderService.initializeWorkOrderForm());
    }

    @GetMapping("/available-technicians")
    public ResponseEntity<List<TechnicianResponse>> getAvailableTechnicians(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ResponseEntity.ok(workOrderService.getAvailableTechnicians(date));
    }

    @PostMapping
    public ResponseEntity<WorkOrderResponse> createWorkOrder(@Valid @RequestBody CreateWorkOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.createWorkOrder(request));
    }
    @PutMapping("/{id}/cancel")
    public ResponseEntity<WorkOrderResponse> cancelWorkOrder(@PathVariable Long id) {

        return ResponseEntity.ok(workOrderService.cancelWorkOrder(id));
    }
    @PutMapping("/{workOrderId}/reassign/{technicianId}")
    public ResponseEntity<WorkOrderResponse> reassignWorkOrder(
            @PathVariable Long workOrderId,
            @PathVariable Long technicianId) {

        return ResponseEntity.ok(
                workOrderService.reassignWorkOrder(workOrderId, technicianId)
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<WorkOrderResponse> updateWorkOrder(
            @PathVariable Long id,
            @RequestBody UpdateWorkOrderRequest request) {

        return ResponseEntity.ok(
                workOrderService.updateWorkOrder(id, request)
        );
    }

}