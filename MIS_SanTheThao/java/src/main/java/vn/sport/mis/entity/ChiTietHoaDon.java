package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.LoaiKhoanThu;
import java.math.BigDecimal;

@Entity
@Table(name = "ChiTietHoaDon")
public class ChiTietHoaDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaChiTiet")
    private Integer maChiTiet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon", nullable = false)
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaThue")
    private ThueDungCu thueDungCu;

    @Column(name = "LoaiKhoan", nullable = false, length = 20)
    private LoaiKhoanThu loaiKhoan;

    @Column(name = "TenKhoan", nullable = false, length = 120)
    private String tenKhoan;

    @Column(name = "SoLuong", nullable = false, precision = 10, scale = 2)
    private BigDecimal soLuong;

    @Column(name = "DonGia", nullable = false, precision = 18, scale = 0)
    private BigDecimal donGia;

    @Column(name = "ThanhTien", precision = 18, scale = 0, insertable = false, updatable = false)
    private BigDecimal thanhTien;

    public Integer getMaChiTiet() { return maChiTiet; }
    public void setMaChiTiet(Integer maChiTiet) { this.maChiTiet = maChiTiet; }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }
    public ThueDungCu getThueDungCu() { return thueDungCu; }
    public void setThueDungCu(ThueDungCu thueDungCu) { this.thueDungCu = thueDungCu; }
    public LoaiKhoanThu getLoaiKhoan() { return loaiKhoan; }
    public void setLoaiKhoan(LoaiKhoanThu loaiKhoan) { this.loaiKhoan = loaiKhoan; }
    public String getTenKhoan() { return tenKhoan; }
    public void setTenKhoan(String tenKhoan) { this.tenKhoan = tenKhoan; }
    public BigDecimal getSoLuong() { return soLuong; }
    public void setSoLuong(BigDecimal soLuong) { this.soLuong = soLuong; }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }
    public BigDecimal getThanhTien() { return thanhTien; }
    public void setThanhTien(BigDecimal thanhTien) { this.thanhTien = thanhTien; }
}
