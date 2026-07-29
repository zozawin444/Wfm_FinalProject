package WorkforceManagement.Service;

import WorkforceManagement.Dto.*;
import WorkforceManagement.Entities.TaskStatus;
import WorkforceManagement.Entities.Technician;
import WorkforceManagement.Entities.WorkOrder;
import WorkforceManagement.Exception.BadRequestException;
import WorkforceManagement.Exception.ConflictException;
import WorkforceManagement.Exception.ResourceNotFoundException;
import WorkforceManagement.repository.TechnicianRepository;
import WorkforceManagement.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {

    private static final int MAX_SLOT = 6;
    private static final int DAYS_AHEAD = 14;

    private final WorkOrderRepository workOrderRepository;
    private final TechnicianRepository technicianRepository;

    @Override
    @Transactional(readOnly = true)
    public WorkOrderInitResponse initializeWorkOrderForm() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(DAYS_AHEAD);

        List<Technician> technicians = technicianRepository.findAllByOrderByNameAsc();
        List<WorkOrder> workOrders = workOrderRepository.findByProposedDateBetweenAndStatusNot(today,endDate,TaskStatus.CANCELLED);
        Map<LocalDate, Map<Long, Set<Integer>>> occupiedSlotsByDate = buildOccupiedSlotMap(workOrders);

        List<LocalDate> availableDates = new ArrayList<LocalDate>();
        LocalDate defaultDate = null;

        for (int i = 0; i <= DAYS_AHEAD; i++) {
            LocalDate currentDate = today.plusDays(i);
            if (hasAvailableTechnician(technicians, occupiedSlotsByDate.get(currentDate))) {
                availableDates.add(currentDate);
                if (defaultDate == null) {
                    defaultDate = currentDate;
                }
            }
        }

        if (defaultDate == null) {
            throw new ConflictException("No available date found within the next 14 days");
        }

        List<TechnicianResponse> availableTechnicians = findAvailableTechnicians(technicians, occupiedSlotsByDate.get(defaultDate));

        return new WorkOrderInitResponse(defaultDate, availableDates, availableTechnicians);
    }

//    @Override
//    @Transactional(readOnly = true)
//    public List<TechnicianResponse> getAvailableTechnicians(LocalDate date) {
//        validateSelectableDate(date);
//
//        List<Technician> technicians = technicianRepository.findAllByOrderByNameAsc();
//        List<WorkOrder> workOrders = workOrderRepository.findByProposedDateAndStatusNot(date,TaskStatus.CANCELLED);
//        Map<Long, Set<Integer>> occupiedSlotsByTechnician = buildOccupiedSlotMapForDate(workOrders);
//
//        return findAvailableTechnicians(technicians, occupiedSlotsByTechnician);
//    }

    @Override
    @Transactional(readOnly = true)
    public List<TechnicianResponse> getAvailableTechnicians(LocalDate date) {

        validateSelectableDate(date);

        return technicianRepository.findAvailableTechnicians(date)
                .stream()
                .map(t -> new TechnicianResponse(t.getId(), t.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WorkOrderResponse createWorkOrder(CreateWorkOrderRequest request) {
        validateSelectableDate(request.getProposedDate());

        Technician technician = technicianRepository.findById(request.getTechnicianId())
            .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));

        List<Integer> occupiedSlots = workOrderRepository.findOccupiedSlotsByTechnicianAndProposedDate(
                technician.getId(),
                request.getProposedDate()
        );

        Integer assignedSlot = findFirstAvailableSlot(occupiedSlots);
        if (assignedSlot == null) {
            throw new ConflictException("Selected technician has no available slots on the chosen date");
        }

        WorkOrder workOrder = new WorkOrder();
        workOrder.setStatus(TaskStatus.PENDING);
        workOrder.setCustomerName(request.getCustomerName());
        workOrder.setCustomerMobile(request.getCustomerMobile());
        workOrder.setCustomerEmail(request.getCustomerEmail());
        workOrder.setProposedDate(request.getProposedDate());
        workOrder.setSlot(assignedSlot);
        workOrder.setTechnician(technician);

        try {
            return mapToResponse(workOrderRepository.save(workOrder));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("A work order for this technician, date, and slot already exists");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkOrderResponse> getAllWorkOrders() {
        return workOrderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public WorkOrderResponse getWorkOrderById(Long id) {
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work Order not found with id: " + id));
        return mapToResponse(workOrder);
    }

    private void validateSelectableDate(LocalDate date) {
        if (date == null) {
            throw new BadRequestException("Proposed Date is required");
        }

        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(DAYS_AHEAD);

        if (date.isBefore(today) || date.isAfter(maxDate)) {
            throw new BadRequestException("Proposed Date must be between today and the next 14 days");
        }
    }

    private Map<LocalDate, Map<Long, Set<Integer>>> buildOccupiedSlotMap(List<WorkOrder> workOrders) {
        Map<LocalDate, Map<Long, Set<Integer>>> occupiedSlotsByDate = new HashMap<LocalDate, Map<Long, Set<Integer>>>();

        for (WorkOrder workOrder : workOrders) {
            if (workOrder.getTechnician() == null || workOrder.getTechnician().getId() == null) {
                continue;
            }

            Map<Long, Set<Integer>> occupiedSlotsByTechnician = occupiedSlotsByDate.get(workOrder.getProposedDate());
            if (occupiedSlotsByTechnician == null) {
                occupiedSlotsByTechnician = new HashMap<Long, Set<Integer>>();
                occupiedSlotsByDate.put(workOrder.getProposedDate(), occupiedSlotsByTechnician);
            }

            Set<Integer> slots = occupiedSlotsByTechnician.get(workOrder.getTechnician().getId());
            if (slots == null) {
                slots = new HashSet<Integer>();
                occupiedSlotsByTechnician.put(workOrder.getTechnician().getId(), slots);
            }

            slots.add(workOrder.getSlot());
        }

        return occupiedSlotsByDate;
    }

    private Map<Long, Set<Integer>> buildOccupiedSlotMapForDate(List<WorkOrder> workOrders) {
        Map<Long, Set<Integer>> occupiedSlotsByTechnician = new HashMap<Long, Set<Integer>>();

        for (WorkOrder workOrder : workOrders) {
            if (workOrder.getTechnician() == null || workOrder.getTechnician().getId() == null) {
                continue;
            }

            Set<Integer> slots = occupiedSlotsByTechnician.get(workOrder.getTechnician().getId());
            if (slots == null) {
                slots = new HashSet<Integer>();
                occupiedSlotsByTechnician.put(workOrder.getTechnician().getId(), slots);
            }

            slots.add(workOrder.getSlot());
        }

        return occupiedSlotsByTechnician;
    }

    private boolean hasAvailableTechnician(List<Technician> technicians, Map<Long, Set<Integer>> occupiedSlotsByTechnician) {
        return !findAvailableTechnicians(technicians, occupiedSlotsByTechnician).isEmpty();
    }

    private List<TechnicianResponse> findAvailableTechnicians(List<Technician> technicians, Map<Long, Set<Integer>> occupiedSlotsByTechnician) {
        List<TechnicianResponse> availableTechnicians = new ArrayList<TechnicianResponse>();

        for (Technician technician : technicians) {
            Set<Integer> occupiedSlots = occupiedSlotsByTechnician == null
                    ? new HashSet<Integer>()
                    : occupiedSlotsByTechnician.get(technician.getId());

            if (occupiedSlots == null || occupiedSlots.size() < MAX_SLOT) {
                availableTechnicians.add(new TechnicianResponse(technician.getId(), technician.getName()));
            }
        }

        return availableTechnicians;
    }

    private Integer findFirstAvailableSlot(List<Integer> occupiedSlots) {
        Set<Integer> occupied = new HashSet<Integer>();
        if (occupiedSlots != null) {
            occupied.addAll(occupiedSlots);
        }

        for (int slot = 1; slot <= MAX_SLOT; slot++) {
            if (!occupied.contains(slot)) {
                return slot;
            }
        }

        return null;
    }

    private WorkOrderResponse mapToResponse(WorkOrder workOrder) {
        TechnicianResponse technicianResponse = null;
        if (workOrder.getTechnician() != null) {
            technicianResponse = new TechnicianResponse(
                    workOrder.getTechnician().getId(),
                    workOrder.getTechnician().getName()
            );
        }

        return new WorkOrderResponse(
                workOrder.getId(),
                workOrder.getCreationDate(),
                workOrder.getStatus(),
                workOrder.getCustomerName(),
                workOrder.getCustomerMobile(),
                workOrder.getCustomerEmail(),
                workOrder.getProposedDate(),
                workOrder.getSlot(),
                technicianResponse
        );
    }
    @Override
    @Transactional
    public WorkOrderResponse cancelWorkOrder(Long id) {

        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Work Order not found"));

        if (workOrder.getStatus() == TaskStatus.CANCELLED) {
            throw new RuntimeException("Work Order is already cancelled.");
        }

        if (workOrder.getStatus() == TaskStatus.COMPLETED) {
            throw new RuntimeException("Completed Work Orders cannot be cancelled.");
        }

        workOrder.setStatus(TaskStatus.CANCELLED);

        WorkOrder saved = workOrderRepository.save(workOrder);

        return mapToResponse(saved);
    }
    @Override
    @Transactional
    public WorkOrderResponse reassignWorkOrder(Long workOrderId, Long technicianId) {

        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Work Order not found"));

        if (workOrder.getStatus() == TaskStatus.CANCELLED) {
            throw new BadRequestException("Cancelled work order cannot be reassigned.");
        }

        if (workOrder.getStatus() == TaskStatus.COMPLETED) {
            throw new BadRequestException("Completed work order cannot be reassigned.");
        }

        Technician technician = technicianRepository.findById(technicianId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Technician not found"));

        List<Integer> occupiedSlots =
                workOrderRepository.findOccupiedSlotsByTechnicianAndProposedDate(
                        technicianId,
                        workOrder.getProposedDate());

        Integer availableSlot = findFirstAvailableSlot(occupiedSlots);

        if (availableSlot == null) {
            throw new ConflictException("Selected technician has no available slots.");
        }

        workOrder.setTechnician(technician);
        workOrder.setSlot(availableSlot);

        WorkOrder updated = workOrderRepository.save(workOrder);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public WorkOrderResponse updateWorkOrder(Long id, UpdateWorkOrderRequest request) {

        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work Order not found"));

        if (workOrder.getStatus() == TaskStatus.CANCELLED) {
            throw new BadRequestException("Cancelled Work Order cannot be updated.");
        }

        if (workOrder.getStatus() == TaskStatus.COMPLETED) {
            throw new BadRequestException("Completed Work Order cannot be updated.");
        }

        workOrder.setCustomerName(request.getCustomerName());
        workOrder.setCustomerMobile(request.getCustomerMobile());
        workOrder.setCustomerEmail(request.getCustomerEmail());
        boolean technicianChanged =
                !workOrder.getTechnician().getId().equals(request.getTechnicianId());

        boolean dateChanged =
                !workOrder.getProposedDate().equals(request.getProposedDate());

        if (technicianChanged || dateChanged) {

            Technician technician = technicianRepository.findById(request.getTechnicianId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Technician not found"));

            List<Integer> occupiedSlots =
                    workOrderRepository.findOccupiedSlotsByTechnicianAndProposedDate(
                            technician.getId(),
                            request.getProposedDate());

            Integer slot = findFirstAvailableSlot(occupiedSlots);

            if (slot == null) {
                throw new ConflictException("Selected technician has no available slots.");
            }

            workOrder.setTechnician(technician);
            workOrder.setProposedDate(request.getProposedDate());
            workOrder.setSlot(slot);
        }

        return mapToResponse(workOrderRepository.save(workOrder));

    }


}