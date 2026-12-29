package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LoaiDungCu implements DbValueEnum {
    VOT_CAU_LONG("VotCauLong"),
    VOT_PICKLEBALL("VotPickleball"),
    GIAY("Giay"),
    BONG_CAU("BongCau"),
    PHU_KIEN("PhuKien");

    private final String dbValue;

    LoaiDungCu(String dbValue) {
        this.dbValue = dbValue;
    }

    @Override
    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    @JsonCreator
    public static LoaiDungCu fromValue(String value) {
        return DbValueEnum.fromDbValue(LoaiDungCu.class, value);
    }
}
