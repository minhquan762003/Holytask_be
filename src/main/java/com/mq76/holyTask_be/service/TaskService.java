package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;

public interface TaskService {
    ResponseObject createTask(Task task);

    ResponseObject getTasksByUserId(Integer userId);

    ResponseObject getPendingTasks(Integer userId);

    ResponseObject markTaskAsDone(Integer taskId);
}
