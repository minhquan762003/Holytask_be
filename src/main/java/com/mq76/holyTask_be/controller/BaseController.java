package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Chuyển {@link ResponseObject} thành HTTP response: thành công => 200, thất bại => 400.
 */
public abstract class BaseController {

    protected ResponseEntity<ResponseObject> respond(ResponseObject body) {
        HttpStatus status = body.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(body);
    }
}
