package com.elp.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Utility class to provide a consistent Gson instance with proper type adapters
 * This ensures all servlets use the same Gson configuration
 */
public class GsonUtil {
    
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
            .setPrettyPrinting()
            .create();
    
    /**
     * Get the configured Gson instance
     * @return Gson instance with LocalDateTime support
     */
    public static Gson getGson() {
        return gson;
    }
    
    /**
     * Create a new GsonBuilder with LocalDateTime support
     * @return GsonBuilder instance
     */
    public static GsonBuilder getGsonBuilder() {
        return new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter());
    }
}
