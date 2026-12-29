package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TenVaiTro implements DbValueEnum {
    ADMIN("Admin"),
    QUAN_LY("QuanLy"),
    CU_DAN("CuDan");

    private final String dbValue;

    TenVaiTro(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TenVaiTro fromValue(String value) {
        return DbValueEnum.fromDbValue(TenVaiTro.class, value);
    }
}
