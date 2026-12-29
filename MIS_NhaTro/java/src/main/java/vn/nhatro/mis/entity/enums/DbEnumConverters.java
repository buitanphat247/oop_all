package vn.nhatro.mis.entity.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public final class DbEnumConverters {
    private DbEnumConverters() {}

    public abstract static class BaseDbEnumConverter<E extends Enum<E> & DbValueEnum>
            implements AttributeConverter<E, String> {
        private final Class<E> enumType;

        protected BaseDbEnumConverter(Class<E> enumType) {
            this.enumType = enumType;
        }

        @Override
        public String convertToDatabaseColumn(E attribute) {
            return attribute == null ? null : attribute.getDbValue();
        }

        @Override
        public E convertToEntityAttribute(String dbData) {
            return DbValueEnum.fromDbValue(enumType, dbData);
        }
    }

    @Converter(autoApply = true)
    public static class TenVaiTroConverter extends BaseDbEnumConverter<TenVaiTro> {
        public TenVaiTroConverter() { super(TenVaiTro.class); }
    }

    @Converter(autoApply = true)
    public static class TrangThaiPhongConverter extends BaseDbEnumConverter<TrangThaiPhong> {
        public TrangThaiPhongConverter() { super(TrangThaiPhong.class); }
    }

    @Converter(autoApply = true)
    public static class GioiTinhConverter extends BaseDbEnumConverter<GioiTinh> {
        public GioiTinhConverter() { super(GioiTinh.class); }
    }

    @Converter(autoApply = true)
    public static class TrangThaiHopDongConverter extends BaseDbEnumConverter<TrangThaiHopDong> {
        public TrangThaiHopDongConverter() { super(TrangThaiHopDong.class); }
    }

    @Converter(autoApply = true)
    public static class LoaiDichVuConverter extends BaseDbEnumConverter<LoaiDichVu> {
        public LoaiDichVuConverter() { super(LoaiDichVu.class); }
    }

    @Converter(autoApply = true)
    public static class TrangThaiDangKyConverter extends BaseDbEnumConverter<TrangThaiDangKy> {
        public TrangThaiDangKyConverter() { super(TrangThaiDangKy.class); }
    }

    @Converter(autoApply = true)
    public static class TrangThaiHoaDonConverter extends BaseDbEnumConverter<TrangThaiHoaDon> {
        public TrangThaiHoaDonConverter() { super(TrangThaiHoaDon.class); }
    }

    @Converter(autoApply = true)
    public static class LoaiKhoanThuConverter extends BaseDbEnumConverter<LoaiKhoanThu> {
        public LoaiKhoanThuConverter() { super(LoaiKhoanThu.class); }
    }

    @Converter(autoApply = true)
    public static class PhuongThucThanhToanConverter extends BaseDbEnumConverter<PhuongThucThanhToan> {
        public PhuongThucThanhToanConverter() { super(PhuongThucThanhToan.class); }
    }

    @Converter(autoApply = true)
    public static class MucUuTienSuCoConverter implements AttributeConverter<MucUuTienSuCo, Byte> {
        @Override
        public Byte convertToDatabaseColumn(MucUuTienSuCo attribute) {
            return attribute == null ? null : (byte) attribute.getLevel();
        }

        @Override
        public MucUuTienSuCo convertToEntityAttribute(Byte dbData) {
            return dbData == null ? null : MucUuTienSuCo.fromLevel(dbData.intValue());
        }
    }

    @Converter(autoApply = true)
    public static class TrangThaiSuCoConverter extends BaseDbEnumConverter<TrangThaiSuCo> {
        public TrangThaiSuCoConverter() { super(TrangThaiSuCo.class); }
    }

    @Converter(autoApply = true)
    public static class DoiTuongThongBaoConverter extends BaseDbEnumConverter<DoiTuongThongBao> {
        public DoiTuongThongBaoConverter() { super(DoiTuongThongBao.class); }
    }

    @Converter(autoApply = true)
    public static class TrangThaiThongBaoConverter extends BaseDbEnumConverter<TrangThaiThongBao> {
        public TrangThaiThongBaoConverter() { super(TrangThaiThongBao.class); }
    }
}
