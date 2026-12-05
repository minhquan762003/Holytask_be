package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.repository.TaskRepository;
import com.mq76.holyTask_be.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public ResponseObject createTask(Task task) {
        try {
            taskRepository.save(task);
            return ResponseObject.success(task);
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
        try {
            taskRepository.findById(taskId).ifPresent(task -> {
                task.setIsDone(true);
                taskRepository.save(task);
            });
            return ResponseObject.success(null);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
