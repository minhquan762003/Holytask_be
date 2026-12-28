package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.enums.IntentionType;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class MassIntentionRequest {

    private Integer id;
    private Integer massId;
    private String requesterName;
    private String requesterPhone;
    private IntentionType intentionType;
    private String content;
    private BigDecimal offeringAmount;
}
