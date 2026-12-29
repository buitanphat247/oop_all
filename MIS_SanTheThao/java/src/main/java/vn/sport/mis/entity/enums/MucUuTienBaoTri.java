package vn.sport.mis.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MucUuTienBaoTri {
    THAP(1, "Thấp"),
    VUA(2, "Vừa"),
    CAO(3, "Cao");

    private final int level;
    private final String label;

    MucUuTienBaoTri(int level, String label) {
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
    public static MucUuTienBaoTri fromLevel(int level) {
        for (MucUuTienBaoTri value : values()) {
            if (value.level == level)
                return value;
        }
        throw new IllegalArgumentException("Invalid MucUuTien level: " + level);
    }
}
