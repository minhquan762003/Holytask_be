package com.mq76.holyTask_be.config;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Trả lỗi phân quyền theo định dạng ResponseObject để frontend hiển thị được thông báo. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseObject> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseObject.failure(MessageConstants.ACCESS_DENIED, null));
    }
}
