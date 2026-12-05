package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Note;

public interface NoteService {
    ResponseObject createOrUpdateNote(Note note);

    ResponseObject findByUserId(Integer userId);
}
