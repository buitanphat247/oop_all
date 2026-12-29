package vn.nhatro.mis.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.nhatro.mis.entity.enums.TenVaiTro;
import vn.nhatro.mis.repository.NguoiDungRepository;

/**
 * Chuẩn hóa mật khẩu BCrypt thực cho các tài khoản mẫu từ Schema.sql & SeedData.sql khi khởi động.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final String DEMO_PLACEHOLDER = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6";
    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        String adminHash = passwordEncoder.encode("Admin@123");
        String qlHash = passwordEncoder.encode("QuanLy@123");
        String cdHash = passwordEncoder.encode("CuDan@123");

        nguoiDungRepository.findAll().forEach(user -> {
            String current = user.getMatKhauHash();
            if (current == null || current.contains("demoHash") || DEMO_PLACEHOLDER.equals(current)) {
                TenVaiTro role = user.getVaiTro().getTenVaiTro();
                user.setMatKhauHash(switch (role) {
                    case ADMIN -> adminHash;
                    case QUAN_LY -> qlHash;
                    case CU_DAN -> cdHash;
                });
                nguoiDungRepository.save(user);
            }
        });
    }
}
