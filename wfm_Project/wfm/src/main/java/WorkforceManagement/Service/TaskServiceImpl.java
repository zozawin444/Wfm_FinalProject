package WorkforceManagement.Service;

import WorkforceManagement.Dto.CreateTaskRequest;
import WorkforceManagement.Dto.TaskResponse;
import WorkforceManagement.Entities.TaskStatus;
import WorkforceManagement.Entities.Tasks;
import WorkforceManagement.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    @Override
    public TaskResponse createTask(CreateTaskRequest request) {

        Tasks task = new Tasks();

        task.setOrderNo(generateOrderNumber());

        task.setStatus(TaskStatus.PENDING);

        task.setCustomerName(request.getCustomerName());

        task.setCustomerMobile(request.getCustomerMobile());

        task.setCustomerEmail(request.getCustomerEmail());

        task.setProposedDate(request.getProposedDate());

        //task.setAssignedTechnicianId(null);

        Tasks savedTask = repository.save(task);

        return mapToResponse(savedTask);
    }

    private String generateOrderNumber() {

        return "WO-" + System.currentTimeMillis();
    }

    private TaskResponse mapToResponse(Tasks task){

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());

        response.setOrderNo(task.getOrderNo());

        response.setStatus(task.getStatus());

        response.setCreationDate(task.getCreationDate());

        response.setCustomerName(task.getCustomerName());

        response.setCustomerMobile(task.getCustomerMobile());

        response.setCustomerEmail(task.getCustomerEmail());

        response.setProposedDate(task.getProposedDate());

        return response;
    }
    public List<TaskResponse> getAllTasks() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    public TaskResponse getTaskById(@NonNull Long id) {

        Tasks task = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        return mapToResponse(task);
    }
    public TaskResponse getTaskByOrderNo(String orderNo) {

        Tasks task = repository.findByOrderNo(orderNo)
                .orElseThrow(() ->
                        new RuntimeException("Order Not Found"));

        return mapToResponse(task);
    }

}
