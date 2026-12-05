package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController extends BaseController {

    private final TaskService taskService;

    @PostMapping("/add")
    public ResponseEntity<ResponseObject> addTask(@RequestBody Task task) {
        return respond(taskService.createTask(task));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ResponseObject> getTasksByUserId(@PathVariable Integer userId) {
        return respond(taskService.getTasksByUserId(userId));
    }

    @GetMapping("/user/{userId}/pending")
    public ResponseEntity<ResponseObject> getPendingTasks(@PathVariable Integer userId) {
        return respond(taskService.getPendingTasks(userId));
    }

    @PutMapping("/{taskId}/done")
    public ResponseEntity<ResponseObject> markTaskAsDone(@PathVariable Integer taskId) {
        return respond(taskService.markTaskAsDone(taskId));
    }
}
