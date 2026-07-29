package WorkforceManagement.repository;

import WorkforceManagement.Entities.TaskStatus;
import WorkforceManagement.Entities.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findByTechnician_IdAndProposedDate(Long technicianId, LocalDate proposedDate);

    List<WorkOrder> findByProposedDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT wo.slot " +
            "FROM WorkOrder wo " +
            "WHERE wo.technician.id = :technicianId " +
            "AND wo.proposedDate = :proposedDate " +
            "AND wo.status <> WorkforceManagement.Entities.TaskStatus.CANCELLED " +
            "ORDER BY wo.slot")
    List<Integer> findOccupiedSlotsByTechnicianAndProposedDate(@Param("technicianId") Long technicianId,
                                                               @Param("proposedDate") LocalDate proposedDate);

    List<WorkOrder> findByProposedDate(LocalDate proposedDate);
    List<WorkOrder> findByProposedDateAndStatusNot(
            LocalDate proposedDate,
            TaskStatus status);
    List<WorkOrder> findByProposedDateBetweenAndStatusNot(
            LocalDate startDate,
            LocalDate endDate,
            TaskStatus status);
    Optional<WorkOrder> findById(Long id);
}