package vn.sport.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.sport.mis.entity.enums.LoaiDungCu;
import vn.sport.mis.entity.enums.TrangThaiDatSan;
import vn.sport.mis.entity.enums.TrangThaiThueDungCu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class BookingDtos {
    private BookingDtos() {}

    public record ThueDungCuItemRequest(
            @NotNull Integer maDungCu,
            @NotNull @Min(1) Integer soLuong,
            String ghiChu
    ) {}

    public record DatSanRequest(
            @NotNull Integer maSan,
            @NotNull Integer maKhachHang,
            @NotNull LocalDate ngayDat,
            @NotNull LocalTime gioBatDau,
            @NotNull LocalTime gioKetThuc,
            BigDecimal tienCoc,
            String ghiChu,
            List<ThueDungCuItemRequest> dungCuKemTheo
    ) {}

    public record DatSanDto(
            Integer maDatSan,
            String maPhieuDat,
            Integer maSan,
            String maSoSan,
            Integer maCum,
            String tenCum,
            String loaiSan,
            Integer maKhachHang,
            String tenKhachHang,
            String soDienThoai,
            LocalDate ngayDat,
            LocalTime gioBatDau,
            LocalTime gioKetThuc,
            BigDecimal tienSan,
            BigDecimal tienCoc,
            String trangThai,
            LocalDateTime ngayTao,
            String ghiChu
    ) {}

    public record UpdateDatSanStatusRequest(
            @NotNull TrangThaiDatSan trangThai,
            String ghiChu
    ) {}

    public record DungCuRequest(
            @NotNull Integer maCum,
            @NotBlank String tenDungCu,
            @NotNull LoaiDungCu loaiDungCu,
            @NotNull @Min(0) Integer soLuongTong,
            @NotNull @Min(0) Integer soLuongKhaDung,
            @NotNull @DecimalMin("0") BigDecimal donGiaThue,
            @NotNull @DecimalMin("0") BigDecimal giaBoiThuong,
            Boolean trangThai
    ) {}

    public record DungCuDto(
            Integer maDungCu,
            Integer maCum,
            String tenCum,
            String tenDungCu,
            String loaiDungCu,
            Integer soLuongTong,
            Integer soLuongKhaDung,
            BigDecimal donGiaThue,
            BigDecimal giaBoiThuong,
            Boolean trangThai
    ) {}

    public record ThueDungCuRequest(
            @NotNull Integer maDatSan,
            @NotNull Integer maDungCu,
            @NotNull @Min(1) Integer soLuong,
            String ghiChu
    ) {}

    public record HoanTraDungCuRequest(
            @NotNull TrangThaiThueDungCu trangThai,
            String ghiChu
    ) {}

    public record ThueDungCuDto(
            Integer maThue,
            Integer maDatSan,
            String maPhieuDat,
            Integer maDungCu,
            String tenDungCu,
            Integer soLuong,
            BigDecimal donGiaApDung,
            LocalDateTime thoiGianGiao,
            LocalDateTime thoiGianTra,
            String trangThai,
            String ghiChu
    ) {}
}
