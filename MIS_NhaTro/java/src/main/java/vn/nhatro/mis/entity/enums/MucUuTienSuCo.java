package vn.nhatro.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MucUuTienSuCo {
    THAP(1, "Thấp"),
    VUA(2, "Vừa"),
    CAO(3, "Cao");

    private final int level;
    private final String label;

    MucUuTienSuCo(int level, String label) {
        this.level = level;
        this.label = label;
    }

    @JsonValue
    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static MucUuTienSuCo fromLevel(int level) {
        for (MucUuTienSuCo item : values()) {
            if (item.level == level) {
                return item;
            }
        }
        throw new IllegalArgumentException("Mức ưu tiên không hợp lệ (1-3): " + level);
    }
}
