package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Note;
import com.mq76.holyTask_be.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/note")
@RequiredArgsConstructor
public class NoteController extends BaseController {

    private final NoteService noteService;

    @PostMapping("/add")
    public ResponseEntity<ResponseObject> createOrUpdateNote(@RequestBody Note note) {
        return respond(noteService.createOrUpdateNote(note));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ResponseObject> getNoteByUserId(@PathVariable Integer userId) {
        return respond(noteService.findByUserId(userId));
    }
}
