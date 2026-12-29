package vn.sport.mis.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.sport.mis.dto.AuthDtos.*;
import vn.sport.mis.entity.NguoiDung;
import vn.sport.mis.entity.VaiTro;
import vn.sport.mis.entity.enums.TenVaiTro;
import vn.sport.mis.exception.ConflictException;
import vn.sport.mis.exception.ResourceNotFoundException;
import vn.sport.mis.repository.NguoiDungRepository;
import vn.sport.mis.repository.VaiTroRepository;
import vn.sport.mis.security.DataScopeGuard;
import vn.sport.mis.security.JwtTokenProvider;
import vn.sport.mis.security.UserPrincipal;

import java.util.List;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final DataScopeGuard guard;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       NguoiDungRepository nguoiDungRepository,
                       VaiTroRepository vaiTroRepository,
                       PasswordEncoder passwordEncoder,
                       DataScopeGuard guard) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.passwordEncoder = passwordEncoder;
        this.guard = guard;
    }

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.tenDangNhap(), req.matKhau()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(
                token,
                principal.getMaNguoiDung(),
                principal.getUsername(),
                principal.getHoTen(),
                principal.getRole().getDbValue());
    }

    public UserDto me() {
        UserPrincipal p = guard.currentUser();
        NguoiDung u = nguoiDungRepository.findById(p.getMaNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return toDto(u);
    }

    public List<UserDto> listUsers() {
        guard.requireAdmin();
        return nguoiDungRepository.findAll().stream().map(this::toDto).toList();
    }

    public List<UserDto> listActiveManagers() {
        guard.requireStaff();
        return nguoiDungRepository.findByVaiTro_TenVaiTroAndTrangThaiTrue(TenVaiTro.QUAN_LY)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        guard.requireAdmin();
        if (nguoiDungRepository.existsByTenDangNhap(req.tenDangNhap())) {
            throw new ConflictException("Tên đăng nhập đã tồn tại.");
        }
        VaiTro role = vaiTroRepository.findByTenVaiTro(req.vaiTro())
                .orElseThrow(() -> new ResourceNotFoundException("Vai trò không tồn tại."));

        NguoiDung u = new NguoiDung();
        u.setVaiTro(role);
        u.setTenDangNhap(req.tenDangNhap().trim());
        u.setMatKhauHash(passwordEncoder.encode(req.matKhau()));
        u.setHoTen(req.hoTen().trim());
        u.setEmail(req.email());
        u.setSoDienThoai(req.soDienThoai());
        u.setTrangThai(true);
        return toDto(nguoiDungRepository.save(u));
    }

    @Transactional
    public UserDto toggleStatus(Integer id, boolean trangThai) {
        guard.requireAdmin();
        NguoiDung u = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        u.setTrangThai(trangThai);
        return toDto(nguoiDungRepository.save(u));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        UserPrincipal p = guard.currentUser();
        NguoiDung u = nguoiDungRepository.findById(p.getMaNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        if (!passwordEncoder.matches(req.matKhauCu(), u.getMatKhauHash())) {
            throw new vn.sport.mis.exception.BusinessException("Mật khẩu hiện tại không chính xác.");
        }
        if (req.matKhauMoi().trim().length() < 6) {
            throw new vn.sport.mis.exception.BusinessException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        u.setMatKhauHash(passwordEncoder.encode(req.matKhauMoi().trim()));
        nguoiDungRepository.save(u);
    }

    public List<VaiTroDto> listRoles() {
        return vaiTroRepository.findAll().stream()
                .map(r -> new VaiTroDto(r.getMaVaiTro(), r.getTenVaiTro().getDbValue(), r.getMoTa(), r.getTrangThai()))
                .toList();
    }

    private UserDto toDto(NguoiDung u) {
        return new UserDto(
                u.getMaNguoiDung(),
                u.getTenDangNhap(),
                u.getHoTen(),
                u.getEmail(),
                u.getSoDienThoai(),
                u.getVaiTro().getTenVaiTro().getDbValue(),
                u.getTrangThai(),
                u.getNgayTao());
    }
}
