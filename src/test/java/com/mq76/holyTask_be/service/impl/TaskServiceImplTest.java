package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Priority;
import com.mq76.holyTask_be.repository.TaskRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    TaskRepository taskRepository;

    @InjectMocks
    TaskServiceImpl service;

    @Test
    void create_rejectsBlankTitle() {
        Task t = new Task();
        t.setTitle("  ");
        assertThat(service.createTask(t).getMessage()).isEqualTo(MessageConstants.TASK_REQUIRED_FIELDS);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void create_appliesDefaults() {
        when(taskRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Task t = new Task();
        t.setId(99);
        t.setTitle(" Chuẩn bị lễ Giáng Sinh ");
        t.setIsDone(null);

        Task saved = (Task) service.createTask(t).getData();

        assertThat(saved.getId()).isNull();
        assertThat(saved.getTitle()).isEqualTo("Chuẩn bị lễ Giáng Sinh");
        assertThat(saved.getIsDone()).isFalse();
        assertThat(saved.getPriority()).isEqualTo(Priority.MEDIUM);
    }

    @Test
    void update_keepsOwnerAndDoneFlag() {
        User owner = new User();
        owner.setId(1);
        Task existing = new Task();
        existing.setId(5);
        existing.setUser(owner);
        existing.setIsDone(true);
        when(taskRepository.findById(5)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Task change = new Task();
        change.setId(5);
        change.setTitle("Mới");
        change.setPriority(Priority.HIGH);
        change.setUser(new User());

        Task saved = (Task) service.updateTask(change).getData();
        assertThat(saved.getUser()).isSameAs(owner);
        assertThat(saved.getIsDone()).isTrue();
        assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void setDone_and_delete_reportMissingTask() {
        when(taskRepository.findById(1)).thenReturn(Optional.empty());
        when(taskRepository.existsById(1)).thenReturn(false);

        assertThat(service.setDone(1, true).getMessage()).isEqualTo(MessageConstants.TASK_NOT_FOUND);
        ResponseObject del = service.deleteTask(1);
        assertThat(del.getMessage()).isEqualTo(MessageConstants.TASK_NOT_FOUND);
    }
}
