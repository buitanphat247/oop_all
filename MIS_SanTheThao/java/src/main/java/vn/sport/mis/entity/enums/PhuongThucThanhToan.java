package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PhuongThucThanhToan implements DbValueEnum {
    TIEN_MAT("TienMat"),
    CHUYEN_KHOAN("ChuyenKhoan"),
    VI_DIEN_TU("ViDienTu");

    private final String dbValue;

    PhuongThucThanhToan(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static PhuongThucThanhToan fromValue(String value) {
        return DbValueEnum.fromDbValue(PhuongThucThanhToan.class, value);
    }
}
