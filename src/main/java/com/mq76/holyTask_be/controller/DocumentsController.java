package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.service.DocumentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/document")
@RequiredArgsConstructor
public class DocumentsController extends BaseController {

    private final DocumentsService documentsService;

    @GetMapping("/priestId/{priestId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> getDocByPriestId(@PathVariable Integer priestId) {
        return respond(documentsService.getDocumentByPriestId(priestId));
    }

    @PutMapping("/deleteDoc/{docId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> deleteDocById(@PathVariable Long docId) {
        return respond(documentsService.deleteDocuments(docId));
    }

    @GetMapping("/findByName/{name}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> getDocumentsByName(@PathVariable String name) {
        return respond(documentsService.findByName(name));
    }
}
