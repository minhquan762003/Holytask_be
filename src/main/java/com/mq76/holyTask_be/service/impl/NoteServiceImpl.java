package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Note;
import com.mq76.holyTask_be.repository.NoteRepository;
import com.mq76.holyTask_be.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;

    @Override
    public ResponseObject createOrUpdateNote(Note note) {
        try {
            return ResponseObject.success(noteRepository.save(note));
        } catch (Exception e) {
            return ResponseObject.failure("");
        }
    }

    @Override
    public ResponseObject findByUserId(Integer userId) {
        try {
            return ResponseObject.success(noteRepository.findByUser_Id(userId));
        } catch (Exception e) {
            return ResponseObject.failure("");
        }
    }
}
