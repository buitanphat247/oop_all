package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.LoaiDungCu;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "DungCu")
public class DungCu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDungCu")
    private Integer maDungCu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaCum", nullable = false)
    private CumSan cumSan;

    @Column(name = "TenDungCu", nullable = false, length = 100)
    private String tenDungCu;

    @Column(name = "LoaiDungCu", nullable = false, length = 20)
    private LoaiDungCu loaiDungCu;

    @Column(name = "SoLuongTong", nullable = false)
    private Integer soLuongTong;

    @Column(name = "SoLuongKhaDung", nullable = false)
    private Integer soLuongKhaDung;

    @Column(name = "DonGiaThue", nullable = false, precision = 18, scale = 0)
    private BigDecimal donGiaThue;

    @Column(name = "GiaBoiThuong", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaBoiThuong = BigDecimal.ZERO;

    @Column(name = "TrangThai", nullable = false)
    private Boolean trangThai = true;

    @OneToMany(mappedBy = "dungCu")
    private List<ThueDungCu> danhSachThue = new ArrayList<>();

    @OneToMany(mappedBy = "dungCu")
    private List<BaoTriSan> danhSachBaoTri = new ArrayList<>();

    public Integer getMaDungCu() { return maDungCu; }
    public void setMaDungCu(Integer maDungCu) { this.maDungCu = maDungCu; }
    public CumSan getCumSan() { return cumSan; }
    public void setCumSan(CumSan cumSan) { this.cumSan = cumSan; }
    public String getTenDungCu() { return tenDungCu; }
    public void setTenDungCu(String tenDungCu) { this.tenDungCu = tenDungCu; }
    public LoaiDungCu getLoaiDungCu() { return loaiDungCu; }
    public void setLoaiDungCu(LoaiDungCu loaiDungCu) { this.loaiDungCu = loaiDungCu; }
    public Integer getSoLuongTong() { return soLuongTong; }
    public void setSoLuongTong(Integer soLuongTong) { this.soLuongTong = soLuongTong; }
    public Integer getSoLuongKhaDung() { return soLuongKhaDung; }
    public void setSoLuongKhaDung(Integer soLuongKhaDung) { this.soLuongKhaDung = soLuongKhaDung; }
    public BigDecimal getDonGiaThue() { return donGiaThue; }
    public void setDonGiaThue(BigDecimal donGiaThue) { this.donGiaThue = donGiaThue; }
    public BigDecimal getGiaBoiThuong() { return giaBoiThuong; }
    public void setGiaBoiThuong(BigDecimal giaBoiThuong) { this.giaBoiThuong = giaBoiThuong; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public List<ThueDungCu> getDanhSachThue() { return danhSachThue; }
    public List<BaoTriSan> getDanhSachBaoTri() { return danhSachBaoTri; }
}
