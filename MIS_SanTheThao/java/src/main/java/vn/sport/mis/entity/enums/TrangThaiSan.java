package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiSan implements DbValueEnum {
    SAN_SANG("SanSang"),
    BAO_TRI("BaoTri"),
    NGUNG("Ngung");

    private final String dbValue;

    TrangThaiSan(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiSan fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiSan.class, value);
    }
}
