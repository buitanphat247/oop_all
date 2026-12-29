package vn.nhatro.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.nhatro.mis.entity.enums.LoaiDichVu;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContractServiceDtos {
    private ContractServiceDtos() {}

    public record HopDongRequest(
            @NotNull Integer maPhong,
            @NotNull Integer maCuDan,
            String soHopDong,
            @NotNull LocalDate ngayBatDau,
            @NotNull LocalDate ngayKetThuc,
            @NotNull @DecimalMin("0") BigDecimal giaThue,
            @DecimalMin("0") BigDecimal tienCoc,
            String ghiChu
    ) {}

    public record GiaHanHopDongRequest(
            @NotNull LocalDate ngayKetThucMoi,
            @DecimalMin("0") BigDecimal giaThueMoi,
            String ghiChu
    ) {}

    public record ThanhLyHopDongRequest(
            LocalDate ngayThanhLy,
            String ghiChu
    ) {}

    public record HopDongDto(
            Integer maHopDong,
            String soHopDong,
            Integer maPhong,
            String soPhong,
            Integer maKhu,
            String tenKhu,
            Integer maCuDan,
            String tenCuDan,
            String soDienThoai,
            LocalDate ngayLap,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            BigDecimal giaThue,
            BigDecimal tienCoc,
            String trangThai,
            LocalDate ngayThanhLy,
            String ghiChu
    ) {}

    public record DichVuRequest(
            @NotBlank String tenDichVu,
            @NotNull LoaiDichVu loaiDichVu,
            @NotBlank String donViTinh,
            @NotNull @DecimalMin("0") BigDecimal donGia,
            Boolean trangThai,
            String moTa
    ) {}

    public record DichVuDto(
            Integer maDichVu,
            String tenDichVu,
            String loaiDichVu,
            String donViTinh,
            BigDecimal donGia,
            Boolean trangThai,
            String moTa
    ) {}

    public record DangKyDichVuRequest(
            @NotNull Integer maHopDong,
            @NotNull Integer maDichVu,
            LocalDate ngayBatDau,
            @DecimalMin("0") BigDecimal donGiaApDung,
            @Min(1) Integer soLuong
    ) {}

    public record DangKyDichVuDto(
            Integer maDangKy,
            Integer maHopDong,
            String soHopDong,
            Integer maDichVu,
            String tenDichVu,
            String loaiDichVu,
            String donViTinh,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            BigDecimal donGiaApDung,
            Integer soLuong,
            String trangThai
    ) {}
}
