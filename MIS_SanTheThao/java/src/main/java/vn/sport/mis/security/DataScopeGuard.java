package vn.sport.mis.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import vn.sport.mis.entity.CumSan;
import vn.sport.mis.entity.enums.TenVaiTro;
import vn.sport.mis.exception.ForbiddenException;

@Component
public class DataScopeGuard {
    public UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ForbiddenException("Phiên đăng nhập không hợp lệ.");
        }
        return principal;
    }

    public boolean isAdmin(UserPrincipal user) {
        return user.getRole() == TenVaiTro.ADMIN;
    }

    public boolean isStaff(UserPrincipal user) {
        return user.getRole() == TenVaiTro.ADMIN || user.getRole() == TenVaiTro.QUAN_LY;
    }

    public void requireAdmin() {
        if (!isAdmin(currentUser())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền thực hiện thao tác này.");
        }
    }

    public void requireStaff() {
        if (!isStaff(currentUser())) {
            throw new ForbiddenException("Chỉ Admin hoặc Quản lý cụm sân mới được phép thao tác.");
        }
    }

    public void assertCanAccessCum(CumSan cum) {
        UserPrincipal user = currentUser();
        if (isAdmin(user))
            return;
        if (user.getRole() == TenVaiTro.QUAN_LY && cum != null
                && cum.getQuanLy().getMaNguoiDung().equals(user.getMaNguoiDung())) {
            return;
        }
        throw new ForbiddenException("Bạn không có quyền truy cập dữ liệu cụm sân ngoài phạm vi phụ trách.");
    }
}
