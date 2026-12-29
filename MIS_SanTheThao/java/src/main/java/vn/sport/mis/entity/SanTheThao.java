package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.LoaiSan;
import vn.sport.mis.entity.enums.TrangThaiSan;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "SanTheThao")
public class SanTheThao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaSan")
    private Integer maSan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaCum", nullable = false)
    private CumSan cumSan;

    @Column(name = "MaSoSan", nullable = false, length = 20)
    private String maSoSan;

    @Column(name = "LoaiSan", nullable = false, length = 20)
    private LoaiSan loaiSan;

    @Column(name = "GiaCoBan", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaCoBan;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiSan trangThai = TrangThaiSan.SAN_SANG;

    @Column(name = "MoTa", length = 255)
    private String moTa;

    @OneToMany(mappedBy = "sanTheThao")
    private List<DatSan> danhSachDatSan = new ArrayList<>();

    @OneToMany(mappedBy = "sanTheThao")
    private List<BaoTriSan> danhSachBaoTri = new ArrayList<>();

    public Integer getMaSan() { return maSan; }
    public void setMaSan(Integer maSan) { this.maSan = maSan; }
    public CumSan getCumSan() { return cumSan; }
    public void setCumSan(CumSan cumSan) { this.cumSan = cumSan; }
    public String getMaSoSan() { return maSoSan; }
    public void setMaSoSan(String maSoSan) { this.maSoSan = maSoSan; }
    public LoaiSan getLoaiSan() { return loaiSan; }
    public void setLoaiSan(LoaiSan loaiSan) { this.loaiSan = loaiSan; }
    public BigDecimal getGiaCoBan() { return giaCoBan; }
    public void setGiaCoBan(BigDecimal giaCoBan) { this.giaCoBan = giaCoBan; }
    public TrangThaiSan getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiSan trangThai) { this.trangThai = trangThai; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public List<DatSan> getDanhSachDatSan() { return danhSachDatSan; }
    public List<BaoTriSan> getDanhSachBaoTri() { return danhSachBaoTri; }
}
