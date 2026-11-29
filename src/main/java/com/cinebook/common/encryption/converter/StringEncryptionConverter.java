package com.cinebook.common.encryption.converter;

import com.cinebook.common.encryption.EncryptionService;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
public class StringEncryptionConverter
        implements AttributeConverter<String, String> {

    private final EncryptionService encryptionService;

    public StringEncryptionConverter(
            EncryptionService encryptionService
    ) {
        this.encryptionService = encryptionService;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return attribute;
        }

        return encryptionService.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String databaseValue) {
        if (databaseValue == null || databaseValue.isEmpty()) {
            return databaseValue;
        }

        return encryptionService.decrypt(databaseValue);
    }
}
