package com.game.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.game.common.dto.GameMessage;

public class JsonUtil {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }
    
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to convert object to JSON: " + obj);
            e.printStackTrace();
            return null;
        }
    }
    
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to convert JSON to object: " + json);
            e.printStackTrace();
            return null;
        }
    }
    
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to convert JSON to object: " + json);
            e.printStackTrace();
            return null;
        }
    }
    
    public static <T> GameMessage<T> parseMessage(String json, Class<T> payloadType) {
        try {
            return objectMapper.readValue(json, new TypeReference<GameMessage<T>>() {});
        } catch (JsonProcessingException e) {
            System.err.println("Failed to parse game message: " + json);
            e.printStackTrace();
            return null;
        }
    }
}
