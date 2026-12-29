package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiDangKy implements DbValueEnum {
    HOAT_DONG("HoatDong"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiDangKy(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiDangKy fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiDangKy.class, value);
    }
}
