package vn.nhatro.mis.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import vn.nhatro.mis.entity.CuDan;
import vn.nhatro.mis.entity.KhuTro;
import vn.nhatro.mis.entity.enums.TenVaiTro;
import vn.nhatro.mis.exception.ForbiddenException;
import vn.nhatro.mis.repository.CuDanRepository;

import java.util.Objects;

/**
 * Kiểm soát phân quyền theo vai trò (Admin / QuanLy / CuDan) và phạm vi khu trọ / hồ sơ cư dân.
 */
@Component
public class DataScopeGuard {
    private final CuDanRepository cuDanRepository;

    public DataScopeGuard(CuDanRepository cuDanRepository) {
        this.cuDanRepository = cuDanRepository;
    }

    public UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ForbiddenException("Phiên đăng nhập không hợp lệ.");
        }
        return principal;
    }

    public boolean isAdmin() {
        return currentUser().getVaiTro() == TenVaiTro.ADMIN;
    }

    public boolean isQuanLy() {
        return currentUser().getVaiTro() == TenVaiTro.QUAN_LY;
    }

    public boolean isCuDan() {
        return currentUser().getVaiTro() == TenVaiTro.CU_DAN;
    }

    public boolean isStaff() {
        return isAdmin() || isQuanLy();
    }

    public void requireAdmin() {
        if (!isAdmin()) {
            throw new ForbiddenException("Chỉ Admin mới có quyền thực hiện thao tác này.");
        }
    }

    public void requireStaff() {
        if (!isStaff()) {
            throw new ForbiddenException("Chỉ Admin hoặc Quản lý mới có quyền thực hiện thao tác này.");
        }
    }

    public void assertCanAccessKhu(KhuTro khu) {
        if (isAdmin()) {
            return;
        }
        if (isQuanLy() && khu != null && khu.getQuanLy() != null
                && Objects.equals(khu.getQuanLy().getMaNguoiDung(), currentUser().getMaNguoiDung())) {
            return;
        }
        throw new ForbiddenException("Bạn không được phân quyền quản lý khu trọ này.");
    }

    public void assertCanAccessCuDan(CuDan cuDan) {
        if (isStaff()) {
            return;
        }
        if (isCuDan() && cuDan != null && cuDan.getNguoiDung() != null
                && Objects.equals(cuDan.getNguoiDung().getMaNguoiDung(), currentUser().getMaNguoiDung())) {
            return;
        }
        throw new ForbiddenException("Bạn chỉ được xem dữ liệu cá nhân của chính mình.");
    }

    public Integer scopedManagerId() {
        return isQuanLy() ? currentUser().getMaNguoiDung() : null;
    }

    public Integer currentCuDanId() {
        return cuDanRepository.findByNguoiDung_MaNguoiDung(currentUser().getMaNguoiDung())
                .map(CuDan::getMaCuDan)
                .orElseThrow(() -> new ForbiddenException("Tài khoản chưa được liên kết với hồ sơ cư dân nào."));
    }
}
