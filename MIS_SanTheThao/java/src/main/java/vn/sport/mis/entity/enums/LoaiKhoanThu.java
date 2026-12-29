package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiKhoanThu implements DbValueEnum {
    TIEN_SAN("TienSan"),
    THUE_DUNG_CU("ThueDungCu"),
    BOI_THUONG_HU_HONG("BoiThuongHuHong"),
    PHU_THU("PhuThu");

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
