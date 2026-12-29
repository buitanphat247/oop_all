package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum GioiTinh implements DbValueEnum {
    NAM("Nam"),
    NU("Nữ"),
    KHAC("Khác");

    private final String dbValue;

    GioiTinh(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static GioiTinh fromValue(String value) {
        return DbValueEnum.fromDbValue(GioiTinh.class, value);
    }
}
