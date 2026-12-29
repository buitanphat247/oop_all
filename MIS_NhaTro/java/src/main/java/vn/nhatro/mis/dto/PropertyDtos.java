package vn.nhatro.mis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.nhatro.mis.entity.enums.GioiTinh;
import vn.nhatro.mis.entity.enums.TrangThaiPhong;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PropertyDtos {
    private PropertyDtos() {}

    public record KhuTroRequest(
            @NotBlank(message = "Tên khu trọ không được trống") String tenKhu,
            @NotBlank(message = "Địa chỉ không được trống") String diaChi,
            @NotNull(message = "Mã quản lý không được trống") Integer maQuanLy,
            String soDienThoai,
            Boolean trangThai
    ) {}

    public record KhuTroDto(
            Integer maKhu,
            String tenKhu,
            String diaChi,
            Integer maQuanLy,
            String tenQuanLy,
            String soDienThoai,
            Boolean trangThai,
            LocalDateTime ngayTao
    ) {}

    public record PhongRequest(
            @NotNull Integer maKhu,
            @NotBlank String soPhong,
            @NotNull @DecimalMin("1") BigDecimal dienTich,
            @NotNull @DecimalMin("0") BigDecimal giaPhong,
            @NotNull @Min(1) Short sucChua,
            TrangThaiPhong trangThai,
            String moTa
    ) {}

    public record PhongDto(
            Integer maPhong,
            Integer maKhu,
            String tenKhu,
            String soPhong,
            BigDecimal dienTich,
            BigDecimal giaPhong,
            Short sucChua,
            String trangThai,
            String moTa
    ) {}

    public record CuDanRequest(
            @NotBlank String hoTen,
            @NotBlank String cccd,
            @NotNull LocalDate ngaySinh,
            @NotNull GioiTinh gioiTinh,
            @NotBlank String soDienThoai,
            String diaChiThuongTru,
            Integer maNguoiDung,
            Boolean trangThai
    ) {}

    public record CuDanDto(
            Integer maCuDan,
            Integer maNguoiDung,
            String hoTen,
            String cccd,
            LocalDate ngaySinh,
            String gioiTinh,
            String soDienThoai,
            String diaChiThuongTru,
            Boolean trangThai,
            LocalDateTime ngayTao
    ) {}
}
