package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Task;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findByUser_Id(Integer userId);
    List<Task> findByUser_IdAndIsDoneFalse(Integer userId);
}
