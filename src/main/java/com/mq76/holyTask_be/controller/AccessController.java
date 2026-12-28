package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.AccessInfoDTO;
import com.mq76.holyTask_be.dto.AssignmentRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.security.AccessControlService;
import com.mq76.holyTask_be.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Phân quyền theo phẩm trật. */
@RestController
@RequestMapping("/api/access")
@RequiredArgsConstructor
public class AccessController extends BaseController {

    private final AccessControlService access;
    private final AssignmentService assignmentService;

    /** Quyền, phạm vi và danh sách giáo xứ của người đang đăng nhập. */
    @GetMapping("/me")
    public ResponseEntity<ResponseObject> me() {
        AccessInfoDTO info = assignmentService.describe(access.current());
        return respond(ResponseObject.success(info));
    }

    /** Ma trận vai trò – quyền (chỉ đọc). */
    @GetMapping("/roles")
    public ResponseEntity<ResponseObject> roles() {
        return respond(ResponseObject.success(assignmentService.roleMatrix()));
    }

    @GetMapping("/users")
    @PreAuthorize("@access.has('ASSIGNMENT_MANAGE')")
    public ResponseEntity<ResponseObject> users() {
        return respond(assignmentService.listUsers(access.current()));
    }

    @PutMapping("/users/{userId}/assignment")
    @PreAuthorize("@access.has('ASSIGNMENT_MANAGE')")
    public ResponseEntity<ResponseObject> assign(@PathVariable Integer userId, @RequestBody AssignmentRequest request) {
        return respond(assignmentService.assign(access.current(), userId, request));
    }
}
