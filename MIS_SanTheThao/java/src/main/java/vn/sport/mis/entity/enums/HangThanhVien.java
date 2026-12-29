package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum HangThanhVien implements DbValueEnum {
    THUONG("Thuong"),
    VIP("VIP");

    private final String dbValue;

    HangThanhVien(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static HangThanhVien fromValue(String value) {
        return DbValueEnum.fromDbValue(HangThanhVien.class, value);
    }
}
