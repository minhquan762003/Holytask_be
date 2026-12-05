package com.mq76.holyTask_be.dto;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParishionerRequest {

    private Integer id;
    private String fullName;
    private String phoneNumber;
    private Date birthDate;
    private String address;
    private String imgUrl;
    private Integer parishGroupId;
    private Integer subParishId;
    private String createdUser;
}
