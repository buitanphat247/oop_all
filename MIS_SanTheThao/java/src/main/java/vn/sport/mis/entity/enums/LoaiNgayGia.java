package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiNgayGia implements DbValueEnum {
    NGAY_THUONG("NgayThuong"),
    CUOI_TUAN("CuoiTuan");

    private final String dbValue;

    LoaiNgayGia(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static LoaiNgayGia fromValue(String value) {
        return DbValueEnum.fromDbValue(LoaiNgayGia.class, value);
    }
}
