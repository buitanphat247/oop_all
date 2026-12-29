package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiHoaDon implements DbValueEnum {
    NHAP("Nhap"),
    DA_PHAT_HANH("DaPhatHanh");

    private final String dbValue;

    TrangThaiHoaDon(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiHoaDon fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiHoaDon.class, value);
    }
}
