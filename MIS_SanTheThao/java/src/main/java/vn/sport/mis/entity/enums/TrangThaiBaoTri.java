package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiBaoTri implements DbValueEnum {
    MOI("Moi"),
    DANG_XU_LY("DangXuLy"),
    HOAN_TAT("HoanTat"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiBaoTri(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiBaoTri fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiBaoTri.class, value);
    }
}
