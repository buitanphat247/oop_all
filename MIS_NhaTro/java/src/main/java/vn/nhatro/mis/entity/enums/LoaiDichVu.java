package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiDichVu implements DbValueEnum {
    DIEN("Dien"),
    NUOC("Nuoc"),
    CO_DINH("CoDinh");

    private final String dbValue;

    LoaiDichVu(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static LoaiDichVu fromValue(String value) {
        return DbValueEnum.fromDbValue(LoaiDichVu.class, value);
    }
}
