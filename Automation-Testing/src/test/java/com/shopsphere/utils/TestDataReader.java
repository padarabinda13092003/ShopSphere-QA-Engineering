package com.shopsphere.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public class TestDataReader {

    private static final ObjectMapper mapper = new ObjectMapper();

    private TestDataReader() {
        // Prevent object creation
    }

    public static JsonNode readJson(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Test data file name cannot be empty"
            );
        }

        try (InputStream inputStream =
                     TestDataReader.class.getClassLoader()
                             .getResourceAsStream("testdata/" + fileName)) {

            if (inputStream == null) {
                throw new IllegalArgumentException(
                        "Test data file not found: " + fileName
                );
            }

            JsonNode data = mapper.readTree(inputStream);

            if (data == null || data.isNull()) {
                throw new IllegalArgumentException(
                        "Test data file is empty: " + fileName
                );
            }

            return data;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to read test data file: " + fileName,
                    e
            );
        }
    }

    public static String getString(JsonNode data, String key) {

        JsonNode value = getRequiredNode(data, key);

        if (!value.isTextual()) {
            throw new IllegalArgumentException(
                    "Expected text value for key: " + key
            );
        }

        return value.asText();
    }

    public static double getDouble(JsonNode data, String key) {

        JsonNode value = getRequiredNode(data, key);

        if (!value.isNumber()) {
            throw new IllegalArgumentException(
                    "Expected numeric value for key: " + key
            );
        }

        return value.asDouble();
    }

    public static int getInt(JsonNode data, String key) {

        JsonNode value = getRequiredNode(data, key);

        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException(
                    "Expected integer value for key: " + key
            );
        }

        return value.asInt();
    }

    private static JsonNode getRequiredNode(JsonNode data, String key) {

        if (data == null || key == null || !data.has(key)) {
            throw new IllegalArgumentException(
                    "Missing test data key: " + key
            );
        }

        JsonNode value = data.get(key);

        if (value == null || value.isNull()) {
            throw new IllegalArgumentException(
                    "Test data value cannot be null: " + key
            );
        }

        return value;
    }
}
