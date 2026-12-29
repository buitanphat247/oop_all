package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.TrangThaiHoaDon;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "HoaDon", uniqueConstraints = {
        @UniqueConstraint(name = "UQ_HoaDon_HD_Ky", columnNames = {"MaHopDong", "Thang", "Nam"})
})
public class HoaDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaHoaDon")
    private Integer maHoaDon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHopDong", nullable = false)
    private HopDongThue hopDong;

    @Column(name = "Thang", nullable = false)
    private Byte thang;

    @Column(name = "Nam", nullable = false)
    private Short nam;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap = LocalDate.now();

    @Column(name = "HanThanhToan", nullable = false)
    private LocalDate hanThanhToan;

    @Column(name = "TongTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.NHAP;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiLap", nullable = false)
    private NguoiDung nguoiLap;

    @PrePersist
    protected void onCreate() {
        if (ngayLap == null) ngayLap = LocalDate.now();
        if (tongTien == null) tongTien = BigDecimal.ZERO;
        if (trangThai == null) trangThai = TrangThaiHoaDon.NHAP;
    }

    public Integer getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Integer maHoaDon) { this.maHoaDon = maHoaDon; }
    public HopDongThue getHopDong() { return hopDong; }
    public void setHopDong(HopDongThue hopDong) { this.hopDong = hopDong; }
    public Byte getThang() { return thang; }
    public void setThang(Byte thang) { this.thang = thang; }
    public Short getNam() { return nam; }
    public void setNam(Short nam) { this.nam = nam; }
    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }
    public LocalDate getHanThanhToan() { return hanThanhToan; }
    public void setHanThanhToan(LocalDate hanThanhToan) { this.hanThanhToan = hanThanhToan; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public TrangThaiHoaDon getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHoaDon trangThai) { this.trangThai = trangThai; }
    public NguoiDung getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(NguoiDung nguoiLap) { this.nguoiLap = nguoiLap; }
}
