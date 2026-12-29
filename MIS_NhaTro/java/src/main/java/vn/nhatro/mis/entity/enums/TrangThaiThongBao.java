package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiThongBao implements DbValueEnum {
    NHAP("Nhap"),
    DA_DANG("DaDang"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiThongBao(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiThongBao fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiThongBao.class, value);
    }
}
