package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.DocumentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/minio")
@RequiredArgsConstructor
public class MinioController {

    private final DocumentsService documentsService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> upload(
        @RequestParam("file") MultipartFile file,
        @RequestParam("fileType") Integer fileType,
        @RequestParam("description") String description,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        try {
            return ResponseEntity.ok(documentsService.uploadDocument(file, fileType, description, user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ResponseObject(
                    MessageConstants.FAILED,
                    MessageConstants.THAT_BAI,
                    "❌ Upload failed: " + e.getMessage()
                )
            );
        }
    }

    @GetMapping("/download/{fileName}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<byte[]> download(
        @PathVariable String fileName,
        @RequestParam(name = "preview", required = false, defaultValue = "false") boolean preview
    ) {
        return documentsService.downloadDocument(fileName, preview);
    }
}
