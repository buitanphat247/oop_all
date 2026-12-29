package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.LoaiNgayGia;
import vn.sport.mis.entity.enums.LoaiSan;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "KhungGioGia")
public class KhungGioGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKhungGio")
    private Integer maKhungGio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaCum", nullable = false)
    private CumSan cumSan;

    @Column(name = "LoaiSan", nullable = false, length = 20)
    private LoaiSan loaiSan;

    @Column(name = "LoaiNgay", nullable = false, length = 15)
    private LoaiNgayGia loaiNgay;

    @Column(name = "TenKhungGio", nullable = false, length = 60)
    private String tenKhungGio;

    @Column(name = "GioBatDau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    private LocalTime gioKetThuc;

    @Column(name = "DonGiaGio", nullable = false, precision = 18, scale = 0)
    private BigDecimal donGiaGio;

    @Column(name = "TrangThai", nullable = false)
    private Boolean trangThai = true;

    public Integer getMaKhungGio() { return maKhungGio; }
    public void setMaKhungGio(Integer maKhungGio) { this.maKhungGio = maKhungGio; }
    public CumSan getCumSan() { return cumSan; }
    public void setCumSan(CumSan cumSan) { this.cumSan = cumSan; }
    public LoaiSan getLoaiSan() { return loaiSan; }
    public void setLoaiSan(LoaiSan loaiSan) { this.loaiSan = loaiSan; }
    public LoaiNgayGia getLoaiNgay() { return loaiNgay; }
    public void setLoaiNgay(LoaiNgayGia loaiNgay) { this.loaiNgay = loaiNgay; }
    public String getTenKhungGio() { return tenKhungGio; }
    public void setTenKhungGio(String tenKhungGio) { this.tenKhungGio = tenKhungGio; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
    public BigDecimal getDonGiaGio() { return donGiaGio; }
    public void setDonGiaGio(BigDecimal donGiaGio) { this.donGiaGio = donGiaGio; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
}
