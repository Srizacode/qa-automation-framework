package com.qa.framework.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

/** DATA-DRIVEN TESTING - turns a JSON test-data file into Java objects. */
public final class JsonDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonDataReader() { }

    public static <T> T read(String classpathFile, Class<T> type) {
        try (InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(classpathFile)) {
            if (in == null) {
                throw new IllegalArgumentException("JSON file not found: " + classpathFile);
            }
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read JSON " + classpathFile, e);
        }
    }
}
