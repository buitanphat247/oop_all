package vn.nhatro.desktop.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Abstract base class chia sẻ ObjectMapper &amp; thao tác đọc/ghi JSON an toàn (OOP Abstraction &amp; Inheritance).
 */
public abstract class AbstractJsonRepository<T> {
    protected final ObjectMapper mapper;

    protected AbstractJsonRepository() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    protected T readJsonFile(Path path, Class<T> clazz) throws IOException {
        return mapper.readValue(Files.readString(path), clazz);
    }

    protected void writeJsonFile(Path path, T payload) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, mapper.writeValueAsString(payload));
    }
}
