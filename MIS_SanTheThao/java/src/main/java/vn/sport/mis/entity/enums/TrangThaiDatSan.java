package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiDatSan implements DbValueEnum {
    CHO_XAC_NHAN("ChoXacNhan"),
    DA_XAC_NHAN("DaXacNhan"),
    DANG_CHOI("DangChoi"),
    HOAN_THANH("HoanThanh"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiDatSan(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiDatSan fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiDatSan.class, value);
    }
}
