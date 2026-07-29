package WorkforceManagement.repository;

import WorkforceManagement.Entities.Tasks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface TaskRepository extends JpaRepository<Tasks,Long>{
    Optional<Tasks> findByOrderNo(String orderNo);
}
