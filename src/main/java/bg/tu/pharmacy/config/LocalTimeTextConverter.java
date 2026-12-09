package bg.tu.pharmacy.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Stores LocalTime as "HH:mm" text in SQLite, e.g. opening hours "08:00". */
@Converter(autoApply = true)
public class LocalTimeTextConverter implements AttributeConverter<LocalTime, String> {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String convertToDatabaseColumn(LocalTime value) {
        return value == null ? null : value.format(FORMAT);
    }

    @Override
    public LocalTime convertToEntityAttribute(String value) {
        return value == null ? null : LocalTime.parse(value.substring(0, 5), FORMAT);
    }
}
