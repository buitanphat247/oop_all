package vn.nhatro.mis.entity.enums;

public interface DbValueEnum {
    String getDbValue();

    static <E extends Enum<E> & DbValueEnum> E fromDbValue(Class<E> enumType, String dbValue) {
        if (dbValue == null) {
            return null;
        }
        for (E item : enumType.getEnumConstants()) {
            if (item.getDbValue().equalsIgnoreCase(dbValue.trim())) {
                return item;
            }
        }
        throw new IllegalArgumentException("Giá trị không hợp lệ cho " + enumType.getSimpleName() + ": " + dbValue);
    }
}
