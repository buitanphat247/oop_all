package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.TrangThaiHoaDon;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "HoaDon")
public class HoaDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaHoaDon")
    private Integer maHoaDon;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDatSan", nullable = false, unique = true)
    private DatSan datSan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiLap", nullable = false)
    private NguoiDung nguoiLap;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap = LocalDateTime.now();

    @Column(name = "HanThanhToan", nullable = false)
    private LocalDate hanThanhToan;

    @Column(name = "TongTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.NHAP;

    @OneToMany(mappedBy = "hoaDon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietHoaDon> danhSachChiTiet = new ArrayList<>();

    @OneToMany(mappedBy = "hoaDon")
    private List<ThanhToan> danhSachThanhToan = new ArrayList<>();

    public Integer getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Integer maHoaDon) { this.maHoaDon = maHoaDon; }
    public DatSan getDatSan() { return datSan; }
    public void setDatSan(DatSan datSan) { this.datSan = datSan; }
    public NguoiDung getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(NguoiDung nguoiLap) { this.nguoiLap = nguoiLap; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }
    public LocalDate getHanThanhToan() { return hanThanhToan; }
    public void setHanThanhToan(LocalDate hanThanhToan) { this.hanThanhToan = hanThanhToan; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public TrangThaiHoaDon getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHoaDon trangThai) { this.trangThai = trangThai; }
    public List<ChiTietHoaDon> getDanhSachChiTiet() { return danhSachChiTiet; }
    public List<ThanhToan> getDanhSachThanhToan() { return danhSachThanhToan; }
}
