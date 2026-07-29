package WorkforceManagement.Service;

import WorkforceManagement.Dto.CreateTaskRequest;
import WorkforceManagement.Dto.TaskResponse;
import org.springframework.lang.NonNull;


import java.util.List;

public interface TaskService {
    TaskResponse createTask(CreateTaskRequest request);
    List<TaskResponse> getAllTasks();
    TaskResponse getTaskByOrderNo(String orderNo);

    TaskResponse getTaskById(@NonNull Long id);

}
