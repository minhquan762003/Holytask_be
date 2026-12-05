package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Note;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Integer> {
    List<Note> findByUser_Id(Integer userId);
}
