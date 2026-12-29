package vn.sport.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.sport.mis.entity.enums.DoiTuongThongBao;
import vn.sport.mis.entity.enums.MucUuTienBaoTri;
import vn.sport.mis.entity.enums.TrangThaiBaoTri;
import vn.sport.mis.entity.enums.TrangThaiThongBao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class OperationsDtos {
    private OperationsDtos() {}

    public record BaoTriRequest(
            Integer maSan,
            Integer maDungCu,
            @NotBlank String tieuDe,
            @NotBlank String moTa,
            MucUuTienBaoTri mucUuTien
    ) {}

    public record XuLyBaoTriRequest(
            Integer maNguoiXuLy,
            @NotNull TrangThaiBaoTri trangThai,
            @DecimalMin("0") BigDecimal chiPhi
    ) {}

    public record BaoTriDto(
            Integer maBaoTri,
            Integer maSan,
            Integer maDungCu,
            String doiTuongBaoTri,
            String tenCum,
            String tieuDe,
            String moTa,
            Integer mucUuTien,
            String tenMucUuTien,
            String trangThai,
            String nguoiBao,
            String nguoiXuLy,
            LocalDateTime ngayBao,
            LocalDateTime ngayHoanTat,
            BigDecimal chiPhi
    ) {}

    public record ThongBaoRequest(
            @NotBlank String tieuDe,
            @NotBlank String noiDung,
            @NotNull DoiTuongThongBao doiTuong,
            Integer maCum,
            Integer maKhachHang,
            @NotNull LocalDate ngayBatDau,
            @NotNull LocalDate ngayKetThuc,
            TrangThaiThongBao trangThai
    ) {}

    public record ThongBaoDto(
            Integer maThongBao,
            String tieuDe,
            String noiDung,
            String doiTuong,
            Integer maCum,
            Integer maKhachHang,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            String trangThai,
            String nguoiDang
    ) {}
}
