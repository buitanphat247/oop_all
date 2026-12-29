package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiThueDungCu implements DbValueEnum {
    DANG_THUE("DangThue"),
    DA_TRA("DaTra"),
    HU_HONG("HuHong"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiThueDungCu(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiThueDungCu fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiThueDungCu.class, value);
    }
}
