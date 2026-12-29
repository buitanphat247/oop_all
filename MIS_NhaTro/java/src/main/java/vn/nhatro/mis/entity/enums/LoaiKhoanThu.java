package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiKhoanThu implements DbValueEnum {
    TIEN_PHONG("TienPhong"),
    DIEN("Dien"),
    NUOC("Nuoc"),
    DICH_VU("DichVu");

    private final String dbValue;

    LoaiKhoanThu(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static LoaiKhoanThu fromValue(String value) {
        return DbValueEnum.fromDbValue(LoaiKhoanThu.class, value);
    }
}
