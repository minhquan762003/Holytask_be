package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController extends BaseController {

    private final TaskService taskService;

    @PostMapping("/add")
    @PreAuthorize("@access.ownsTaskBody(#task)")
    public ResponseEntity<ResponseObject> addTask(@RequestBody Task task) {
        return respond(taskService.createTask(task));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
    public ResponseEntity<ResponseObject> getTasksByUserId(@PathVariable Integer userId) {
        return respond(taskService.getTasksByUserId(userId));
    }

    @GetMapping("/user/{userId}/pending")
    @PreAuthorize("@access.isSelfUser(#userId)")
    public ResponseEntity<ResponseObject> getPendingTasks(@PathVariable Integer userId) {
        return respond(taskService.getPendingTasks(userId));
    }

    @PutMapping("/{taskId}/done")
    @PreAuthorize("@access.ownsTask(#taskId)")
    public ResponseEntity<ResponseObject> markTaskAsDone(@PathVariable Integer taskId) {
        return respond(taskService.markTaskAsDone(taskId));
    }

    @PutMapping("/update")
    @PreAuthorize("@access.ownsTask(#task.id)")
    public ResponseEntity<ResponseObject> updateTask(@RequestBody Task task) {
        return respond(taskService.updateTask(task));
    }

    /** Đánh dấu hoàn thành / chưa hoàn thành. */
    @PutMapping("/{taskId}/done/{done}")
    @PreAuthorize("@access.ownsTask(#taskId)")
    public ResponseEntity<ResponseObject> setDone(@PathVariable Integer taskId, @PathVariable boolean done) {
        return respond(taskService.setDone(taskId, done));
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("@access.ownsTask(#taskId)")
    public ResponseEntity<ResponseObject> deleteTask(@PathVariable Integer taskId) {
        return respond(taskService.deleteTask(taskId));
    }
}
