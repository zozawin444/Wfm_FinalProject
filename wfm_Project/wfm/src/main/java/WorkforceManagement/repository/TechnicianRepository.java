package WorkforceManagement.repository;

import WorkforceManagement.Entities.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Long> {

    List<Technician> findAllByOrderByNameAsc();
    @Query("SELECT t " +
            "FROM Technician t " +
            "WHERE (" +
            "   SELECT COUNT(w) " +
            "   FROM WorkOrder w " +
            "   WHERE w.technician = t " +
            "   AND w.proposedDate = :date " +
            "   AND w.status <> WorkforceManagement.Entities.TaskStatus.CANCELLED" +
            ") < 6 " +
            "ORDER BY t.name")
    List<Technician> findAvailableTechnicians(@Param("date") LocalDate date);
    @Query("SELECT wo.slot " +
            "FROM WorkOrder wo " +
            "WHERE wo.technician.id = :technicianId " +
            "AND wo.proposedDate = :proposedDate " +
            "AND wo.status <> WorkforceManagement.Entities.TaskStatus.CANCELLED " +
            "ORDER BY wo.slot")
    List<Integer> findOccupiedSlotsByTechnicianAndProposedDate(
            @Param("technicianId") Long technicianId,
            @Param("proposedDate") LocalDate proposedDate);
}