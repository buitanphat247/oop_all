package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DoiTuongThongBao implements DbValueEnum {
    TAT_CA("TatCa"),
    KHU_TRO("KhuTro"),
    PHONG("Phong");

    private final String dbValue;

    DoiTuongThongBao(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static DoiTuongThongBao fromValue(String value) {
        return DbValueEnum.fromDbValue(DoiTuongThongBao.class, value);
    }
}
