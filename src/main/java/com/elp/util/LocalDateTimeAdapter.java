package com.elp.util;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Custom Gson TypeAdapter for LocalDateTime serialization/deserialization
 * This fixes the "Failed making field 'java.time.LocalDateTime#date' accessible" error
 */
public class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
        if (src == null) {
            return JsonNull.INSTANCE;
        }
        return new JsonPrimitive(src.format(FORMATTER));
    }
    
    @Override
    public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        if (json == null || json.isJsonNull()) {
            return null;
        }
        
        String dateTimeString = json.getAsString();
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(dateTimeString.trim(), FORMATTER);
        } catch (Exception e) {
            // Try parsing with ISO format as fallback
            try {
                return LocalDateTime.parse(dateTimeString.trim());
            } catch (Exception e2) {
                throw new JsonParseException("Unable to parse LocalDateTime: " + dateTimeString, e2);
            }
        }
    }
}
