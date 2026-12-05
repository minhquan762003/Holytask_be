package com.mq76.holyTask_be.enums;

import lombok.Getter;

@Getter
public enum SacramentType {
    BAPTISM(1, "Bí tích Rửa tội"),
    FIRST_COMMUNION(2, "Rước lễ lần đầu"),
    CONFIRMATION(3, "Bí tích Thêm sức"),
    MARRIAGE(4, "Bí tích Hôn phối"),
    ANOINTING_OF_THE_SICK(5, "Bí tích Xức dầu bệnh nhân"),
    HOLY_ORDERS(6, "Bí tích Truyền chức");

    private final int code;
    private final String description;

    SacramentType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static SacramentType fromCode(int code) {
        for (SacramentType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid SacramentType code: " + code);
    }
}
