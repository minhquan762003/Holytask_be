package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Documents;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.repository.DocumentsRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.DocumentsService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentsServiceImpl implements DocumentsService {

    private static final String DOWNLOAD_PATH = "/api/minio/download/";
    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;

    private final DocumentsRepository documentsRepository;
    private final PriestProfileRepository priestProfileRepository;
    private final MinioClient minioClient;

    @Value("${minio.document-bucket:document}")
    private String bucketName;

    @Override
    public ResponseObject uploadDocument(
        MultipartFile file,
        Integer fileType,
        String description,
        UserPrincipal user
    ) throws Exception {
        String originalFileName = file.getOriginalFilename();
        String fileName = UUID.randomUUID() + "_" + originalFileName;

        minioClient.putObject(
            PutObjectArgs.builder()
                .bucket(bucketName)
                .object(fileName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build()
        );

        String downloadUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path(DOWNLOAD_PATH)
            .path(fileName)
            .toUriString();

        PriestProfile priest = priestProfileRepository.findByUser_Id(user.getId()).orElse(null);

        Documents doc = new Documents();
        doc.setFileName(fileName);
        doc.setOriginalFileName(originalFileName);
        doc.setFileType(fileType);
        doc.setFileSize(file.getSize());
        doc.setContentType(file.getContentType());
        doc.setDownloadUrl(downloadUrl);
        doc.setCreatedUser(user.getUsername());
        doc.setDescription(description);
        doc.setDeleted(NOT_DELETED);
        doc.setPriest(priest);

        documentsRepository.save(doc);
        return ResponseObject.success(doc);
    }

    @Override
    public ResponseEntity<byte[]> downloadDocument(String fileName, boolean preview) {
        try (
            InputStream stream = minioClient.getObject(
                GetObjectArgs.builder().bucket(bucketName).object(fileName).build()
            )
        ) {
            byte[] data = stream.readAllBytes();

            String contentType = URLConnection.guessContentTypeFromName(fileName);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            String disposition = preview ? "inline" : "attachment";
            headers.set(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + fileName + "\"");

            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.warn("Không tải được file {}: {}", fileName, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @Override
    public ResponseObject deleteDocuments(Long documentId) {
        try {
            Documents foundDoc = documentsRepository.getReferenceById(documentId);
            foundDoc.setDeleted(DELETED);
            return ResponseObject.success(documentsRepository.save(foundDoc));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getDocumentByPriestId(Integer priestId) {
        try {
            return ResponseObject.success(documentsRepository.findByPriestId(priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByName(String name) {
        try {
            return ResponseObject.success(documentsRepository.findByOriginalFileName(name));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
