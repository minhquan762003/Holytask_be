package com.mq76.holyTask_be.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SacramentTypeConverter implements AttributeConverter<SacramentType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(SacramentType attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public SacramentType convertToEntityAttribute(Integer dbData) {
        return dbData != null ? SacramentType.fromCode(dbData) : null;
    }
}
