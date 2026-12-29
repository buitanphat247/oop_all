package vn.sport.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.sport.mis.entity.enums.GioiTinh;
import vn.sport.mis.entity.enums.HangThanhVien;
import vn.sport.mis.entity.enums.LoaiNgayGia;
import vn.sport.mis.entity.enums.LoaiSan;
import vn.sport.mis.entity.enums.TrangThaiSan;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class CatalogDtos {
    private CatalogDtos() {}

    public record CumSanRequest(
            @NotBlank(message = "Tên cụm sân không được trống") String tenCum,
            @NotBlank(message = "Địa chỉ không được trống") String diaChi,
            @NotNull(message = "Mã quản lý không được trống") Integer maQuanLy,
            String soDienThoai,
            @NotNull LocalTime gioMoCua,
            @NotNull LocalTime gioDongCua,
            Boolean trangThai
    ) {}

    public record CumSanDto(
            Integer maCum,
            String tenCum,
            String diaChi,
            Integer maQuanLy,
            String tenQuanLy,
            String soDienThoai,
            LocalTime gioMoCua,
            LocalTime gioDongCua,
            Boolean trangThai
    ) {}

    public record SanRequest(
            @NotNull Integer maCum,
            @NotBlank String maSoSan,
            @NotNull LoaiSan loaiSan,
            @NotNull @DecimalMin("0") BigDecimal giaCoBan,
            TrangThaiSan trangThai,
            String moTa
    ) {}

    public record SanDto(
            Integer maSan,
            Integer maCum,
            String tenCum,
            String maSoSan,
            String loaiSan,
            BigDecimal giaCoBan,
            String trangThai,
            String moTa
    ) {}

    public record KhungGioGiaRequest(
            @NotNull Integer maCum,
            @NotNull LoaiSan loaiSan,
            @NotNull LoaiNgayGia loaiNgay,
            @NotBlank String tenKhungGio,
            @NotNull LocalTime gioBatDau,
            @NotNull LocalTime gioKetThuc,
            @NotNull @DecimalMin("0") BigDecimal donGiaGio,
            Boolean trangThai
    ) {}

    public record KhungGioGiaDto(
            Integer maKhungGio,
            Integer maCum,
            String tenCum,
            String loaiSan,
            String loaiNgay,
            String tenKhungGio,
            LocalTime gioBatDau,
            LocalTime gioKetThuc,
            BigDecimal donGiaGio,
            Boolean trangThai
    ) {}

    public record KhachHangRequest(
            @NotBlank String hoTen,
            @NotBlank String soDienThoai,
            String cccd,
            GioiTinh gioiTinh,
            HangThanhVien hangThanhVien,
            Integer maNguoiDung,
            Boolean trangThai
    ) {}

    public record KhachHangDto(
            Integer maKhachHang,
            Integer maNguoiDung,
            String hoTen,
            String soDienThoai,
            String cccd,
            String gioiTinh,
            String hangThanhVien,
            Boolean trangThai,
            LocalDateTime ngayTao
    ) {}
}
