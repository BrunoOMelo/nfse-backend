package com.br.nfse.domain.entity.converter;

import com.br.nfse.domain.entity.UserStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserStatusConverter implements AttributeConverter<UserStatus, String> {

    @Override
    public String convertToDatabaseColumn(UserStatus attribute) {
        if (attribute == null) {
            return UserStatus.ACTIVE.getDatabaseValue();
        }
        return attribute.getDatabaseValue();
    }

    @Override
    public UserStatus convertToEntityAttribute(String dbData) {
        return UserStatus.fromDatabaseValue(dbData);
    }
}
