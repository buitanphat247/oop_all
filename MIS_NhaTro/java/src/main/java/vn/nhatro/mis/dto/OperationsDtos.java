package vn.nhatro.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.nhatro.mis.entity.enums.DoiTuongThongBao;
import vn.nhatro.mis.entity.enums.MucUuTienSuCo;
import vn.nhatro.mis.entity.enums.TrangThaiSuCo;
import vn.nhatro.mis.entity.enums.TrangThaiThongBao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class OperationsDtos {
    private OperationsDtos() {}

    public record SuCoRequest(
            @NotNull Integer maPhong,
            Integer maCuDan,
            @NotBlank String tieuDe,
            @NotBlank String moTa,
            MucUuTienSuCo mucUuTien
    ) {}

    public record XuLySuCoRequest(
            Integer maNguoiXuLy,
            @NotNull TrangThaiSuCo trangThai,
            @DecimalMin("0") BigDecimal chiPhi
    ) {}

    public record SuCoDto(
            Integer maSuCo,
            Integer maPhong,
            String soPhong,
            String tenKhu,
            Integer maCuDan,
            String tenCuDan,
            String tieuDe,
            String moTa,
            Integer mucUuTien,
            String tenMucUuTien,
            String trangThai,
            String nguoiXuLy,
            LocalDateTime ngayBao,
            LocalDateTime ngayHoanTat,
            BigDecimal chiPhi
    ) {}

    public record ThongBaoRequest(
            @NotBlank String tieuDe,
            @NotBlank String noiDung,
            @NotNull DoiTuongThongBao doiTuong,
            Integer maKhu,
            Integer maPhong,
            @NotNull LocalDate ngayBatDau,
            @NotNull LocalDate ngayKetThuc,
            TrangThaiThongBao trangThai
    ) {}

    public record ThongBaoDto(
            Integer maThongBao,
            String tieuDe,
            String noiDung,
            String doiTuong,
            Integer maKhu,
            Integer maPhong,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc,
            String trangThai,
            String nguoiDang
    ) {}
}
