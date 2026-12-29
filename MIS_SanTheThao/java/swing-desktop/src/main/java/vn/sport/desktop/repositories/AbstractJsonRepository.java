package vn.sport.desktop.repositories;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.function.ToIntFunction;

/**
 * Lớp cơ sở trừu tượng quản lý đọc/ghi bộ dữ liệu JSON cục bộ cho Demo Mode.
 */
public abstract class AbstractJsonRepository<T> {
    protected final ObjectMapper mapper;
    protected T store;

    protected AbstractJsonRepository() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    protected abstract Path seedPath();
    protected abstract Path workingPath();
    protected abstract Class<T> storeType();

    public synchronized void loadOrInit() {
        try {
            Path work = workingPath();
            Path seed = seedPath();
            if (!Files.exists(work)) {
                if (!Files.exists(seed)) {
                    throw new IllegalStateException("Không tìm thấy file dữ liệu mẫu: " + seed);
                }
                Files.createDirectories(work.getParent());
                Files.copy(seed, work, StandardCopyOption.REPLACE_EXISTING);
            }
            this.store = mapper.readValue(work.toFile(), storeType());
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể nạp dữ liệu Demo Mode: " + ex.getMessage(), ex);
        }
    }

    public synchronized void resetToSeed() {
        try {
            Path seed = seedPath();
            Path work = workingPath();
            Files.createDirectories(work.getParent());
            Files.copy(seed, work, StandardCopyOption.REPLACE_EXISTING);
            this.store = mapper.readValue(work.toFile(), storeType());
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể khôi phục dữ liệu mẫu: " + ex.getMessage(), ex);
        }
    }

    protected synchronized void persist() {
        try {
            Path work = workingPath();
            Files.createDirectories(work.getParent());
            mapper.writeValue(work.toFile(), store);
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu thay đổi Demo Mode: " + ex.getMessage(), ex);
        }
    }

    protected <E> int nextId(Collection<E> items, ToIntFunction<E> idExtractor) {
        return items.stream().mapToInt(idExtractor).max().orElse(0) + 1;
    }
}
