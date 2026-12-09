package bg.tu.pharmacy.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SQLite has no date type and the JDBC driver would store LocalDateTime as epoch millis.
 * This keeps every timestamp as readable text ("2024-08-25 08:39:56"), the same format as data.sql.
 */
@Converter(autoApply = true)
public class LocalDateTimeTextConverter implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String convertToDatabaseColumn(LocalDateTime value) {
        return value == null ? null : value.format(FORMAT);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String value) {
        return value == null ? null : LocalDateTime.parse(value.replace('T', ' ').substring(0, 19), FORMAT);
    }
}
