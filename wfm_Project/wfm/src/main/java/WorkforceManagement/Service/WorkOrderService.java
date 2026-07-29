package WorkforceManagement.Service;

import WorkforceManagement.Dto.*;

import java.time.LocalDate;
import java.util.List;

public interface WorkOrderService {

    WorkOrderInitResponse initializeWorkOrderForm();

    List<TechnicianResponse> getAvailableTechnicians(LocalDate date);

    WorkOrderResponse createWorkOrder(CreateWorkOrderRequest request);

    List<WorkOrderResponse> getAllWorkOrders();

    WorkOrderResponse getWorkOrderById(Long id);
    WorkOrderResponse cancelWorkOrder(Long id);
    WorkOrderResponse reassignWorkOrder(Long workOrderId, Long technicianId);
    WorkOrderResponse updateWorkOrder(Long id, UpdateWorkOrderRequest request);
}