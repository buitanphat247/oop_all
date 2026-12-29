package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.MucUuTienSuCo;
import vn.nhatro.mis.entity.enums.TrangThaiSuCo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "SuCoBaoTri")
public class SuCoBaoTri {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaSuCo")
    private Integer maSuCo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private Phong phong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaCuDan")
    private CuDan cuDan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiXuLy")
    private NguoiDung nguoiXuLy;

    @Column(name = "TieuDe", nullable = false, length = 150)
    private String tieuDe;

    @Column(name = "MoTa", nullable = false, length = 1000)
    private String moTa;

    @Column(name = "MucUuTien", nullable = false)
    private MucUuTienSuCo mucUuTien = MucUuTienSuCo.VUA;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiSuCo trangThai = TrangThaiSuCo.MOI;

    @Column(name = "NgayBao", nullable = false)
    private LocalDateTime ngayBao = LocalDateTime.now();

    @Column(name = "NgayHoanTat")
    private LocalDateTime ngayHoanTat;

    @Column(name = "ChiPhi", nullable = false, precision = 18, scale = 0)
    private BigDecimal chiPhi = BigDecimal.ZERO;

    @PrePersist
    protected void onCreate() {
        if (ngayBao == null) ngayBao = LocalDateTime.now();
        if (mucUuTien == null) mucUuTien = MucUuTienSuCo.VUA;
        if (trangThai == null) trangThai = TrangThaiSuCo.MOI;
        if (chiPhi == null) chiPhi = BigDecimal.ZERO;
    }

    public Integer getMaSuCo() { return maSuCo; }
    public void setMaSuCo(Integer maSuCo) { this.maSuCo = maSuCo; }
    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
    public CuDan getCuDan() { return cuDan; }
    public void setCuDan(CuDan cuDan) { this.cuDan = cuDan; }
    public NguoiDung getNguoiXuLy() { return nguoiXuLy; }
    public void setNguoiXuLy(NguoiDung nguoiXuLy) { this.nguoiXuLy = nguoiXuLy; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public MucUuTienSuCo getMucUuTien() { return mucUuTien; }
    public void setMucUuTien(MucUuTienSuCo mucUuTien) { this.mucUuTien = mucUuTien; }
    public TrangThaiSuCo getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiSuCo trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getNgayBao() { return ngayBao; }
    public void setNgayBao(LocalDateTime ngayBao) { this.ngayBao = ngayBao; }
    public LocalDateTime getNgayHoanTat() { return ngayHoanTat; }
    public void setNgayHoanTat(LocalDateTime ngayHoanTat) { this.ngayHoanTat = ngayHoanTat; }
    public BigDecimal getChiPhi() { return chiPhi; }
    public void setChiPhi(BigDecimal chiPhi) { this.chiPhi = chiPhi; }
}
