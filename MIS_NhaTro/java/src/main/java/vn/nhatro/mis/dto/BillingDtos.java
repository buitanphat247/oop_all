package vn.nhatro.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import vn.nhatro.mis.entity.enums.PhuongThucThanhToan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class BillingDtos {
    private BillingDtos() {}

    public record ChiSoRequest(
            @NotNull Integer maPhong,
            @NotNull @Min(1) @Max(12) Integer thang,
            @NotNull @Min(2000) @Max(2099) Integer nam,
            Integer dienCu,
            @NotNull @Min(0) Integer dienMoi,
            Integer nuocCu,
            @NotNull @Min(0) Integer nuocMoi
    ) {}

    public record ChiSoDto(
            Integer maChiSo,
            Integer maPhong,
            String soPhong,
            String tenKhu,
            Integer thang,
            Integer nam,
            Integer dienCu,
            Integer dienMoi,
            Integer soKwh,
            Integer nuocCu,
            Integer nuocMoi,
            Integer soKhoiNuoc,
            LocalDateTime ngayGhi,
            String nguoiGhi
    ) {}

    public record GenerateBatchHoaDonRequest(
            Integer maKhu,
            @NotNull @Min(1) @Max(12) Integer thang,
            @NotNull @Min(2000) @Max(2099) Integer nam,
            LocalDate hanThanhToan
    ) {}

    public record BatchHoaDonResultDto(
            int createdCount,
            int skippedCount,
            List<HoaDonDto> createdInvoices
    ) {}

    public record ChiTietHoaDonDto(
            Integer maChiTiet,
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
            Integer maHopDong,
            String soHopDong,
            String soPhong,
            String tenKhu,
            String tenCuDan,
            Integer thang,
            Integer nam,
            LocalDate ngayLap,
            LocalDate hanThanhToan,
            BigDecimal tongTien,
            BigDecimal daThu,
            BigDecimal conNo,
            String trangThai,
            List<ChiTietHoaDonDto> chiTiet,
            List<ThanhToanDto> thanhToan
    ) {}
}
