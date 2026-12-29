package vn.nhatro.mis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.nhatro.mis.entity.enums.TenVaiTro;

import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Tên đăng nhập không được trống") String tenDangNhap,
            @NotBlank(message = "Mật khẩu không được trống") String matKhau
    ) {}

    public record AuthResponse(
            String token,
            Integer maNguoiDung,
            String tenDangNhap,
            String hoTen,
            String vaiTro
    ) {}

    public record CreateUserRequest(
            @NotNull(message = "Vai trò không được trống") TenVaiTro vaiTro,
            @NotBlank(message = "Tên đăng nhập không được trống") String tenDangNhap,
            @NotBlank(message = "Mật khẩu không được trống") String matKhau,
            @NotBlank(message = "Họ tên không được trống") String hoTen,
            String email,
            String soDienThoai
    ) {}

    public record UserDto(
            Integer maNguoiDung,
            String tenDangNhap,
            String hoTen,
            String email,
            String soDienThoai,
            String tenVaiTro,
            Boolean trangThai,
            LocalDateTime ngayTao
    ) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "Mật khẩu cũ không được trống") String matKhauCu,
            @NotBlank(message = "Mật khẩu mới không được trống") String matKhauMoi
    ) {}

    public record VaiTroDto(
            Integer maVaiTro,
            String tenVaiTro,
            String moTa,
            Boolean trangThai
    ) {}
}
