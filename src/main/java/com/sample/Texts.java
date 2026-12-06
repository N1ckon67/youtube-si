package com.sample;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Texts {
    private final JsonObject root;

    public Texts(String resource) {
        try (Reader r = new InputStreamReader(
                Texts.class.getResourceAsStream(resource), StandardCharsets.UTF_8)) {
            root = JsonParser.parseReader(r).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String get(String section, String key) {
        JsonObject s = root.getAsJsonObject(section);
        return (s != null && s.has(key)) ? s.get(key).getAsString() : "[" + key + "]";
    }
}