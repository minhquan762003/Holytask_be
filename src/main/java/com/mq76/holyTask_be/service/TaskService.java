package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;

public interface TaskService {
    ResponseObject createTask(Task task);

    ResponseObject getTasksByUserId(Integer userId);

    ResponseObject getPendingTasks(Integer userId);

    ResponseObject markTaskAsDone(Integer taskId);

    /** Cập nhật tiêu đề, mô tả, hạn, độ ưu tiên (giữ nguyên người sở hữu). */
    ResponseObject updateTask(Task task);

    ResponseObject setDone(Integer taskId, boolean done);

    ResponseObject deleteTask(Integer taskId);
}
