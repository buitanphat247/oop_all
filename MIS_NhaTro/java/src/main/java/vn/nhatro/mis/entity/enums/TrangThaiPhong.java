package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiPhong implements DbValueEnum {
    SAN_SANG("SanSang"),
    BAO_TRI("BaoTri"),
    NGUNG("Ngung");

    private final String dbValue;

    TrangThaiPhong(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiPhong fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiPhong.class, value);
    }
}
