package com.example.unmyeong.domain.saju;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** JPA: Pillar ↔ DB 문자열("甲子") */
@Converter
public class PillarConverter implements AttributeConverter<Pillar, String> {

    @Override
    public String convertToDatabaseColumn(Pillar pillar) {
        return pillar == null ? null : pillar.hanja();
    }

    @Override
    public Pillar convertToEntityAttribute(String text) {
        return text == null ? null : Pillar.fromHanja(text);
    }
}
