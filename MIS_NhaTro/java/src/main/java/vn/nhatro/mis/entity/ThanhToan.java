package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.PhuongThucThanhToan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThanhToan")
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThanhToan")
    private Integer maThanhToan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon", nullable = false)
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiThu", nullable = false)
    private NguoiDung nguoiThu;

    @Column(name = "MaBienLai", nullable = false, unique = true, length = 40)
    private String maBienLai;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal soTien;

    @Column(name = "PhuongThuc", nullable = false, length = 20)
    private PhuongThucThanhToan phuongThuc;

    @Column(name = "NgayThanhToan", nullable = false)
    private LocalDateTime ngayThanhToan = LocalDateTime.now();

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @PrePersist
    protected void onCreate() {
        if (ngayThanhToan == null) ngayThanhToan = LocalDateTime.now();
    }

    public Integer getMaThanhToan() { return maThanhToan; }
    public void setMaThanhToan(Integer maThanhToan) { this.maThanhToan = maThanhToan; }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }
    public NguoiDung getNguoiThu() { return nguoiThu; }
    public void setNguoiThu(NguoiDung nguoiThu) { this.nguoiThu = nguoiThu; }
    public String getMaBienLai() { return maBienLai; }
    public void setMaBienLai(String maBienLai) { this.maBienLai = maBienLai; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public PhuongThucThanhToan getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(PhuongThucThanhToan phuongThuc) { this.phuongThuc = phuongThuc; }
    public LocalDateTime getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(LocalDateTime ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
