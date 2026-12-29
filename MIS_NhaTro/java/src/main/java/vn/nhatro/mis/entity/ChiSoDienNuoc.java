package vn.nhatro.mis.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ChiSoDienNuoc", uniqueConstraints = {
        @UniqueConstraint(name = "UQ_ChiSo_Phong_Ky", columnNames = {"MaPhong", "Thang", "Nam"})
})
public class ChiSoDienNuoc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaChiSo")
    private Integer maChiSo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private Phong phong;

    @Column(name = "Thang", nullable = false)
    private Byte thang;

    @Column(name = "Nam", nullable = false)
    private Short nam;

    @Column(name = "DienCu", nullable = false)
    private Integer dienCu;

    @Column(name = "DienMoi", nullable = false)
    private Integer dienMoi;

    @Column(name = "NuocCu", nullable = false)
    private Integer nuocCu;

    @Column(name = "NuocMoi", nullable = false)
    private Integer nuocMoi;

    @Column(name = "NgayGhi", nullable = false)
    private LocalDateTime ngayGhi = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiGhi", nullable = false)
    private NguoiDung nguoiGhi;

    @PrePersist
    protected void onCreate() {
        if (ngayGhi == null) ngayGhi = LocalDateTime.now();
    }

    public Integer getMaChiSo() { return maChiSo; }
    public void setMaChiSo(Integer maChiSo) { this.maChiSo = maChiSo; }
    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
    public Byte getThang() { return thang; }
    public void setThang(Byte thang) { this.thang = thang; }
    public Short getNam() { return nam; }
    public void setNam(Short nam) { this.nam = nam; }
    public Integer getDienCu() { return dienCu; }
    public void setDienCu(Integer dienCu) { this.dienCu = dienCu; }
    public Integer getDienMoi() { return dienMoi; }
    public void setDienMoi(Integer dienMoi) { this.dienMoi = dienMoi; }
    public Integer getNuocCu() { return nuocCu; }
    public void setNuocCu(Integer nuocCu) { this.nuocCu = nuocCu; }
    public Integer getNuocMoi() { return nuocMoi; }
    public void setNuocMoi(Integer nuocMoi) { this.nuocMoi = nuocMoi; }
    public LocalDateTime getNgayGhi() { return ngayGhi; }
    public void setNgayGhi(LocalDateTime ngayGhi) { this.ngayGhi = ngayGhi; }
    public NguoiDung getNguoiGhi() { return nguoiGhi; }
    public void setNguoiGhi(NguoiDung nguoiGhi) { this.nguoiGhi = nguoiGhi; }
}
