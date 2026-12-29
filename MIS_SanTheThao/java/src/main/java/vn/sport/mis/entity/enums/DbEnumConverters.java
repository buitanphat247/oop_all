package vn.sport.mis.entity.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public final class DbEnumConverters {
    private DbEnumConverters() {}

    private static abstract class BaseStringConverter<E extends Enum<E> & DbValueEnum>
            implements AttributeConverter<E, String> {
        private final Class<E> type;

        protected BaseStringConverter(Class<E> type) {
            this.type = type;
        }

        @Override
        public String convertToDatabaseColumn(E attribute) {
            return attribute == null ? null : attribute.getDbValue();
        }

        @Override
        public E convertToEntityAttribute(String dbData) {
            return DbValueEnum.fromDbValue(type, dbData);
        }
    }

    @Converter(autoApply = true) public static class TenVaiTroConverter extends BaseStringConverter<TenVaiTro> { public TenVaiTroConverter() { super(TenVaiTro.class); } }
    @Converter(autoApply = true) public static class LoaiSanConverter extends BaseStringConverter<LoaiSan> { public LoaiSanConverter() { super(LoaiSan.class); } }
    @Converter(autoApply = true) public static class TrangThaiSanConverter extends BaseStringConverter<TrangThaiSan> { public TrangThaiSanConverter() { super(TrangThaiSan.class); } }
    @Converter(autoApply = true) public static class GioiTinhConverter extends BaseStringConverter<GioiTinh> { public GioiTinhConverter() { super(GioiTinh.class); } }
    @Converter(autoApply = true) public static class HangThanhVienConverter extends BaseStringConverter<HangThanhVien> { public HangThanhVienConverter() { super(HangThanhVien.class); } }
    @Converter(autoApply = true) public static class LoaiNgayGiaConverter extends BaseStringConverter<LoaiNgayGia> { public LoaiNgayGiaConverter() { super(LoaiNgayGia.class); } }
    @Converter(autoApply = true) public static class TrangThaiDatSanConverter extends BaseStringConverter<TrangThaiDatSan> { public TrangThaiDatSanConverter() { super(TrangThaiDatSan.class); } }
    @Converter(autoApply = true) public static class LoaiDungCuConverter extends BaseStringConverter<LoaiDungCu> { public LoaiDungCuConverter() { super(LoaiDungCu.class); } }
    @Converter(autoApply = true) public static class TrangThaiThueDungCuConverter extends BaseStringConverter<TrangThaiThueDungCu> { public TrangThaiThueDungCuConverter() { super(TrangThaiThueDungCu.class); } }
    @Converter(autoApply = true) public static class TrangThaiHoaDonConverter extends BaseStringConverter<TrangThaiHoaDon> { public TrangThaiHoaDonConverter() { super(TrangThaiHoaDon.class); } }
    @Converter(autoApply = true) public static class LoaiKhoanThuConverter extends BaseStringConverter<LoaiKhoanThu> { public LoaiKhoanThuConverter() { super(LoaiKhoanThu.class); } }
    @Converter(autoApply = true) public static class PhuongThucThanhToanConverter extends BaseStringConverter<PhuongThucThanhToan> { public PhuongThucThanhToanConverter() { super(PhuongThucThanhToan.class); } }
    @Converter(autoApply = true) public static class TrangThaiBaoTriConverter extends BaseStringConverter<TrangThaiBaoTri> { public TrangThaiBaoTriConverter() { super(TrangThaiBaoTri.class); } }
    @Converter(autoApply = true) public static class DoiTuongThongBaoConverter extends BaseStringConverter<DoiTuongThongBao> { public DoiTuongThongBaoConverter() { super(DoiTuongThongBao.class); } }
    @Converter(autoApply = true) public static class TrangThaiThongBaoConverter extends BaseStringConverter<TrangThaiThongBao> { public TrangThaiThongBaoConverter() { super(TrangThaiThongBao.class); } }

    @Converter(autoApply = true)
    public static class MucUuTienBaoTriConverter implements AttributeConverter<MucUuTienBaoTri, Byte> {
        @Override
        public Byte convertToDatabaseColumn(MucUuTienBaoTri attribute) {
            return attribute == null ? null : (byte) attribute.getLevel();
        }

        @Override
        public MucUuTienBaoTri convertToEntityAttribute(Byte dbData) {
            return dbData == null ? null : MucUuTienBaoTri.fromLevel(dbData);
        }
    }
}
