package com.mq76.holyTask_be.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mq76.holyTask_be.constant.MessageConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Wrapper chuẩn cho mọi response của API.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class ResponseObject {

    private String status;
    private String message;
    private Object data;

    public static ResponseObject success(Object data) {
        return new ResponseObject(MessageConstants.OK, MessageConstants.THANH_CONG, data);
    }

    public static ResponseObject failure(Object data) {
        return new ResponseObject(MessageConstants.FAILED, MessageConstants.THAT_BAI, data);
    }

    public static ResponseObject failure(String message, Object data) {
        return new ResponseObject(MessageConstants.FAILED, message, data);
    }

    public boolean isSuccess() {
        return MessageConstants.OK.equals(status);
    }
}
