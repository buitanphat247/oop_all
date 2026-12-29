package vn.nhatro.mis.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "KhuTro")
public class KhuTro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKhu")
    private Integer maKhu;

    @Column(name = "TenKhu", nullable = false, unique = true, length = 100)
    private String tenKhu;

    @Column(name = "DiaChi", nullable = false, length = 250)
    private String diaChi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaQuanLy", nullable = false)
    private NguoiDung quanLy;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "TrangThai", nullable = false)
    private Boolean trangThai = Boolean.TRUE;

    @Column(name = "NgayTao", nullable = false, updatable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        if (ngayTao == null) ngayTao = LocalDateTime.now();
        if (trangThai == null) trangThai = Boolean.TRUE;
    }

    public Integer getMaKhu() { return maKhu; }
    public void setMaKhu(Integer maKhu) { this.maKhu = maKhu; }
    public String getTenKhu() { return tenKhu; }
    public void setTenKhu(String tenKhu) { this.tenKhu = tenKhu; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public NguoiDung getQuanLy() { return quanLy; }
    public void setQuanLy(NguoiDung quanLy) { this.quanLy = quanLy; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}
