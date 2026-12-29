package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrangThaiHopDong implements DbValueEnum {
    HIEU_LUC("HieuLuc"),
    THANH_LY("ThanhLy"),
    HUY("Huy");

    private final String dbValue;

    TrangThaiHopDong(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static TrangThaiHopDong fromValue(String value) {
        return DbValueEnum.fromDbValue(TrangThaiHopDong.class, value);
    }
}
