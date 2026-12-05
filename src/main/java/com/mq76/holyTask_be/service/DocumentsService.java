package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentsService {
    ResponseObject uploadDocument(
        MultipartFile file,
        Integer fileType,
        String description,
        UserPrincipal user
    ) throws Exception;

    ResponseEntity<byte[]> downloadDocument(String fileName, boolean preview);

    ResponseObject deleteDocuments(Long documentId);

    ResponseObject getDocumentByPriestId(Integer priestId);

    ResponseObject findByName(String name);
}
