package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.enums.Priority;
import com.mq76.holyTask_be.repository.TaskRepository;
import com.mq76.holyTask_be.service.TaskService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public ResponseObject createTask(Task task) {
        if (task == null || task.getTitle() == null || task.getTitle().isBlank()) {
            return ResponseObject.failure(MessageConstants.TASK_REQUIRED_FIELDS, null);
        }
        try {
            task.setId(null);
            task.setTitle(task.getTitle().trim());
            if (task.getIsDone() == null) {
                task.setIsDone(false);
            }
            if (task.getPriority() == null) {
                task.setPriority(Priority.MEDIUM);
            }
            return ResponseObject.success(taskRepository.save(task));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getTasksByUserId(Integer userId) {
        try {
            return ResponseObject.success(taskRepository.findByUser_Id(userId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getPendingTasks(Integer userId) {
        try {
            return ResponseObject.success(taskRepository.findByUser_IdAndIsDoneFalse(userId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject markTaskAsDone(Integer taskId) {
        return setDone(taskId, true);
    }

    @Override
    public ResponseObject updateTask(Task task) {
        if (task == null || task.getId() == null) {
            return ResponseObject.failure(MessageConstants.TASK_NOT_FOUND, null);
        }
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            return ResponseObject.failure(MessageConstants.TASK_REQUIRED_FIELDS, null);
        }
        Optional<Task> found = taskRepository.findById(task.getId());
        if (found.isEmpty()) {
            return ResponseObject.failure(MessageConstants.TASK_NOT_FOUND, null);
        }
        Task existing = found.get();
        existing.setTitle(task.getTitle().trim());
        existing.setDescription(task.getDescription());
        existing.setDueDate(task.getDueDate());
        existing.setPriority(task.getPriority() != null ? task.getPriority() : Priority.MEDIUM);
        return ResponseObject.success(taskRepository.save(existing));
    }

    @Override
    public ResponseObject setDone(Integer taskId, boolean done) {
        Optional<Task> found = taskRepository.findById(taskId);
        if (found.isEmpty()) {
            return ResponseObject.failure(MessageConstants.TASK_NOT_FOUND, null);
        }
        Task task = found.get();
        task.setIsDone(done);
        return ResponseObject.success(taskRepository.save(task));
    }

    @Override
    public ResponseObject deleteTask(Integer taskId) {
        if (!taskRepository.existsById(taskId)) {
            return ResponseObject.failure(MessageConstants.TASK_NOT_FOUND, null);
        }
        taskRepository.deleteById(taskId);
        return ResponseObject.success(null);
    }
}
