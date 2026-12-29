package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.TrangThaiPhong;

import java.math.BigDecimal;

@Entity
@Table(name = "Phong", uniqueConstraints = {
        @UniqueConstraint(name = "UQ_Phong_Khu_SoPhong", columnNames = {"MaKhu", "SoPhong"})
})
public class Phong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhong")
    private Integer maPhong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaKhu", nullable = false)
    private KhuTro khuTro;

    @Column(name = "SoPhong", nullable = false, length = 20)
    private String soPhong;

    @Column(name = "DienTich", nullable = false, precision = 6, scale = 2)
    private BigDecimal dienTich;

    @Column(name = "GiaPhong", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaPhong;

    @Column(name = "SucChua", nullable = false)
    private Short sucChua;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiPhong trangThai = TrangThaiPhong.SAN_SANG;

    @Column(name = "MoTa", length = 255)
    private String moTa;

    public Integer getMaPhong() { return maPhong; }
    public void setMaPhong(Integer maPhong) { this.maPhong = maPhong; }
    public KhuTro getKhuTro() { return khuTro; }
    public void setKhuTro(KhuTro khuTro) { this.khuTro = khuTro; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public BigDecimal getDienTich() { return dienTich; }
    public void setDienTich(BigDecimal dienTich) { this.dienTich = dienTich; }
    public BigDecimal getGiaPhong() { return giaPhong; }
    public void setGiaPhong(BigDecimal giaPhong) { this.giaPhong = giaPhong; }
    public Short getSucChua() { return sucChua; }
    public void setSucChua(Short sucChua) { this.sucChua = sucChua; }
    public TrangThaiPhong getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiPhong trangThai) { this.trangThai = trangThai; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
}
