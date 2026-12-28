package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.AccessInfoDTO;
import com.mq76.holyTask_be.dto.AssignmentRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.RoleInfoDTO;
import com.mq76.holyTask_be.security.AccessScope;
import java.util.List;

/** Phân quyền theo phẩm trật: thông tin quyền, danh sách người dùng trong phạm vi, bổ nhiệm. */
public interface AssignmentService {
    AccessInfoDTO describe(AccessScope scope);

    List<RoleInfoDTO> roleMatrix();

    ResponseObject listUsers(AccessScope actor);

    ResponseObject assign(AccessScope actor, Integer targetUserId, AssignmentRequest request);
}
