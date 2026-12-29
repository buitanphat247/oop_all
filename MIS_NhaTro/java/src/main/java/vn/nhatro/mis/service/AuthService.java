package vn.nhatro.mis.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.dto.AuthDtos.*;
import vn.nhatro.mis.entity.NguoiDung;
import vn.nhatro.mis.entity.VaiTro;
import vn.nhatro.mis.entity.enums.TenVaiTro;
import vn.nhatro.mis.exception.ConflictException;
import vn.nhatro.mis.exception.ResourceNotFoundException;
import vn.nhatro.mis.repository.NguoiDungRepository;
import vn.nhatro.mis.repository.VaiTroRepository;
import vn.nhatro.mis.security.DataScopeGuard;
import vn.nhatro.mis.security.JwtTokenProvider;
import vn.nhatro.mis.security.UserPrincipal;

import java.util.List;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final DataScopeGuard guard;

    public AuthService(
            AuthenticationManager authenticationManager,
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
                new UsernamePasswordAuthenticationToken(req.tenDangNhap().trim(), req.matKhau()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(
                token,
                principal.getMaNguoiDung(),
                principal.getUsername(),
                principal.getHoTen(),
                principal.getVaiTro().getDbValue()
        );
    }

    public UserDto me() {
        UserPrincipal principal = guard.currentUser();
        NguoiDung user = nguoiDungRepository.findById(principal.getMaNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        return toDto(user);
    }

    public List<UserDto> listUsers() {
        guard.requireAdmin();
        return nguoiDungRepository.findAll().stream().map(this::toDto).toList();
    }

    public List<UserDto> listActiveManagers() {
        guard.requireAdmin();
        return nguoiDungRepository.findByVaiTro_TenVaiTroAndTrangThaiTrue(TenVaiTro.QUAN_LY)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        guard.requireAdmin();
        String username = req.tenDangNhap().trim();
        if (nguoiDungRepository.existsByTenDangNhap(username)) {
            throw new ConflictException("Tên đăng nhập đã tồn tại: " + username);
        }
        VaiTro vaiTro = vaiTroRepository.findByTenVaiTro(req.vaiTro())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò."));

        NguoiDung user = new NguoiDung();
        user.setVaiTro(vaiTro);
        user.setTenDangNhap(username);
        user.setMatKhauHash(passwordEncoder.encode(req.matKhau()));
        user.setHoTen(req.hoTen().trim());
        user.setEmail(req.email());
        user.setSoDienThoai(req.soDienThoai());
        user.setTrangThai(Boolean.TRUE);
        return toDto(nguoiDungRepository.save(user));
    }

    @Transactional
    public UserDto toggleStatus(Integer id, boolean trangThai) {
        guard.requireAdmin();
        NguoiDung user = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng."));
        user.setTrangThai(trangThai);
        return toDto(nguoiDungRepository.save(user));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        UserPrincipal p = guard.currentUser();
        NguoiDung user = nguoiDungRepository.findById(p.getMaNguoiDung())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        if (!passwordEncoder.matches(req.matKhauCu(), user.getMatKhauHash())) {
            throw new vn.nhatro.mis.exception.BusinessException("Mật khẩu hiện tại không chính xác.");
        }
        if (req.matKhauMoi().trim().length() < 6) {
            throw new vn.nhatro.mis.exception.BusinessException("Mật khẩu mới phải từ 6 ký tự trở lên.");
        }
        user.setMatKhauHash(passwordEncoder.encode(req.matKhauMoi().trim()));
        nguoiDungRepository.save(user);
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
                u.getNgayTao()
        );
    }
}
