package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.TrangThaiDatSan;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "DatSan")
public class DatSan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDatSan")
    private Integer maDatSan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaSan", nullable = false)
    private SanTheThao sanTheThao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaKhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiTao", nullable = false)
    private NguoiDung nguoiTao;

    @Column(name = "MaPhieuDat", nullable = false, unique = true, length = 30)
    private String maPhieuDat;

    @Column(name = "NgayDat", nullable = false)
    private LocalDate ngayDat;

    @Column(name = "GioBatDau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    private LocalTime gioKetThuc;

    @Column(name = "TienSan", nullable = false, precision = 18, scale = 0)
    private BigDecimal tienSan;

    @Column(name = "TienCoc", nullable = false, precision = 18, scale = 0)
    private BigDecimal tienCoc = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiDatSan trangThai = TrangThaiDatSan.CHO_XAC_NHAN;

    @Column(name = "NgayTao", nullable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @OneToMany(mappedBy = "datSan")
    private List<ThueDungCu> danhSachThueDungCu = new ArrayList<>();

    @OneToOne(mappedBy = "datSan")
    private HoaDon hoaDon;

    public Integer getMaDatSan() { return maDatSan; }
    public void setMaDatSan(Integer maDatSan) { this.maDatSan = maDatSan; }
    public SanTheThao getSanTheThao() { return sanTheThao; }
    public void setSanTheThao(SanTheThao sanTheThao) { this.sanTheThao = sanTheThao; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public NguoiDung getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(NguoiDung nguoiTao) { this.nguoiTao = nguoiTao; }
    public String getMaPhieuDat() { return maPhieuDat; }
    public void setMaPhieuDat(String maPhieuDat) { this.maPhieuDat = maPhieuDat; }
    public LocalDate getNgayDat() { return ngayDat; }
    public void setNgayDat(LocalDate ngayDat) { this.ngayDat = ngayDat; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
    public BigDecimal getTienSan() { return tienSan; }
    public void setTienSan(BigDecimal tienSan) { this.tienSan = tienSan; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc; }
    public TrangThaiDatSan getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiDatSan trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public List<ThueDungCu> getDanhSachThueDungCu() { return danhSachThueDungCu; }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }
}
