package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SacramentRecordRequest;

public interface SacramentRecordService {
    /** type / keyword có thể null (không lọc). */
    ResponseObject getByParish(Integer parishId, Integer type, String keyword);

    ResponseObject getByParishioner(Integer parishionerId);

    ResponseObject getById(Long id);

    ResponseObject save(SacramentRecordRequest request, String username);

    /** Xóa mềm (status = 0) để giữ lịch sử sổ bộ. */
    ResponseObject delete(Long id, String username);
}
