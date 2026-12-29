package vn.nhatro.mis.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import vn.nhatro.mis.entity.NguoiDung;
import vn.nhatro.mis.entity.enums.TenVaiTro;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {
    private final Integer maNguoiDung;
    private final String tenDangNhap;
    private final String matKhauHash;
    private final String hoTen;
    private final TenVaiTro vaiTro;
    private final boolean enabled;

    public UserPrincipal(NguoiDung user) {
        this.maNguoiDung = user.getMaNguoiDung();
        this.tenDangNhap = user.getTenDangNhap();
        this.matKhauHash = user.getMatKhauHash();
        this.hoTen = user.getHoTen();
        this.vaiTro = user.getVaiTro().getTenVaiTro();
        this.enabled = Boolean.TRUE.equals(user.getTrangThai()) && Boolean.TRUE.equals(user.getVaiTro().getTrangThai());
    }

    public Integer getMaNguoiDung() { return maNguoiDung; }
    public String getHoTen() { return hoTen; }
    public TenVaiTro getVaiTro() { return vaiTro; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + vaiTro.getDbValue().toUpperCase()));
    }

    @Override public String getPassword() { return matKhauHash; }
    @Override public String getUsername() { return tenDangNhap; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return enabled; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
