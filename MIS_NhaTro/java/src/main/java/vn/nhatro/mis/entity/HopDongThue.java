package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.TrangThaiHopDong;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "HopDongThue")
public class HopDongThue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaHopDong")
    private Integer maHopDong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private Phong phong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaCuDan", nullable = false)
    private CuDan cuDan;

    @Column(name = "SoHopDong", nullable = false, unique = true, length = 30)
    private String soHopDong;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap = LocalDate.now();

    @Column(name = "NgayBatDau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Column(name = "GiaThue", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaThue;

    @Column(name = "TienCoc", nullable = false, precision = 18, scale = 0)
    private BigDecimal tienCoc = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiHopDong trangThai = TrangThaiHopDong.HIEU_LUC;

    @Column(name = "NgayThanhLy")
    private LocalDate ngayThanhLy;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @PrePersist
    protected void onCreate() {
        if (ngayLap == null) ngayLap = LocalDate.now();
        if (tienCoc == null) tienCoc = BigDecimal.ZERO;
        if (trangThai == null) trangThai = TrangThaiHopDong.HIEU_LUC;
    }

    public Integer getMaHopDong() { return maHopDong; }
    public void setMaHopDong(Integer maHopDong) { this.maHopDong = maHopDong; }
    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
    public CuDan getCuDan() { return cuDan; }
    public void setCuDan(CuDan cuDan) { this.cuDan = cuDan; }
    public String getSoHopDong() { return soHopDong; }
    public void setSoHopDong(String soHopDong) { this.soHopDong = soHopDong; }
    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public BigDecimal getGiaThue() { return giaThue; }
    public void setGiaThue(BigDecimal giaThue) { this.giaThue = giaThue; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc; }
    public TrangThaiHopDong getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHopDong trangThai) { this.trangThai = trangThai; }
    public LocalDate getNgayThanhLy() { return ngayThanhLy; }
    public void setNgayThanhLy(LocalDate ngayThanhLy) { this.ngayThanhLy = ngayThanhLy; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
