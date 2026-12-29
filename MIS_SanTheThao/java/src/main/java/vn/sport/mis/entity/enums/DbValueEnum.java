package vn.sport.mis.entity.enums;

public interface DbValueEnum {
    String getDbValue();

    static <E extends Enum<E> & DbValueEnum> E fromDbValue(Class<E> enumType, String value) {
        if (value == null)
            return null;
        for (E constant : enumType.getEnumConstants()) {
            if (constant.getDbValue().equalsIgnoreCase(value) || constant.name().equalsIgnoreCase(value))
                return constant;
        }
        throw new IllegalArgumentException("Invalid value '" + value + "' for " + enumType.getSimpleName());
    }
}
