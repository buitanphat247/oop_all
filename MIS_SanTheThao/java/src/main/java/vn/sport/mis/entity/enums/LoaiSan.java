package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiSan implements DbValueEnum {
    CAU_LONG("CauLong"),
    PICKLEBALL("Pickleball");

    private final String dbValue;

    LoaiSan(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static LoaiSan fromValue(String value) {
        return DbValueEnum.fromDbValue(LoaiSan.class, value);
    }
}
