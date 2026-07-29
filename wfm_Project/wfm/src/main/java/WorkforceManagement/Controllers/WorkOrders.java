package WorkforceManagement.Controllers;

import WorkforceManagement.Dto.CreateTaskRequest;
import WorkforceManagement.Dto.TaskResponse;
import WorkforceManagement.Service.TaskService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class WorkOrders{
    private final TaskService taskService;


    @PostMapping
    @CrossOrigin
    public org.springframework.http.ResponseEntity <TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(request));
    }
    @GetMapping
    @CrossOrigin
    public ResponseEntity<List<TaskResponse>>getAllTasks(){
        return ResponseEntity.ok(taskService.getAllTasks());
    }



    @GetMapping("/{id}")
    @CrossOrigin
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {

        return ResponseEntity.ok(taskService.getTaskById(id));
    }
    @CrossOrigin
    @GetMapping("/order/{orderNo}")
    public ResponseEntity<TaskResponse> getTaskByOrderNo(
            @PathVariable String orderNo) {

        return ResponseEntity.ok(taskService.getTaskByOrderNo(orderNo));
    }


}
