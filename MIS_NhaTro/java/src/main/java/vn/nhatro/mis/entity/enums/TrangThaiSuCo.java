package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiSuCo implements DbValueEnum {
    MOI("Moi"),
    DANG_XU_LY("DangXuLy"),
    HOAN_TAT("HoanTat"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiSuCo(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiSuCo fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiSuCo.class, value);
    }
}
