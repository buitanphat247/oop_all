package vn.sport.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.sport.mis.entity.enums.PhuongThucThanhToan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class BillingDtos {
    private BillingDtos() {}

    public record PhuThuRequest(
            @NotBlank String tenKhoan,
            @NotNull @DecimalMin("0.01") BigDecimal soLuong,
            @NotNull @DecimalMin("0") BigDecimal donGia
    ) {}

    public record TaoHoaDonRequest(
            LocalDate hanThanhToan,
            Boolean doiTruTienCoc,
            PhuongThucThanhToan phuongThucCoc,
            List<PhuThuRequest> phuThu
    ) {}

    public record ChiTietHoaDonDto(
            Integer maChiTiet,
            Integer maThue,
            String loaiKhoan,
            String tenKhoan,
            BigDecimal soLuong,
            BigDecimal donGia,
            BigDecimal thanhTien
    ) {}

    public record ThanhToanRequest(
            @NotNull @DecimalMin("1") BigDecimal soTien,
            @NotNull PhuongThucThanhToan phuongThuc,
            String ghiChu
    ) {}

    public record ThanhToanDto(
            Integer maThanhToan,
            Integer maHoaDon,
            String maBienLai,
            BigDecimal soTien,
            String phuongThuc,
            LocalDateTime ngayThanhToan,
            String nguoiThu,
            String ghiChu
    ) {}

    public record HoaDonDto(
            Integer maHoaDon,
            Integer maDatSan,
            String maPhieuDat,
            String tenKhachHang,
            LocalDateTime ngayLap,
            LocalDate hanThanhToan,
            BigDecimal tongTien,
            BigDecimal daThu,
            BigDecimal conNo,
            String trangThai,
            List<ChiTietHoaDonDto> chiTiet,
            List<ThanhToanDto> thanhToan
    ) {}
}
