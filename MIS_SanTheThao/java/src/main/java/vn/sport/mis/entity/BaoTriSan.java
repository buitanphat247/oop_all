package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.MucUuTienBaoTri;
import vn.sport.mis.entity.enums.TrangThaiBaoTri;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BaoTriSan")
public class BaoTriSan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBaoTri")
    private Integer maBaoTri;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaSan")
    private SanTheThao sanTheThao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDungCu")
    private DungCu dungCu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiBao", nullable = false)
    private NguoiDung nguoiBao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiXuLy")
    private NguoiDung nguoiXuLy;

    @Column(name = "TieuDe", nullable = false, length = 150)
    private String tieuDe;

    @Column(name = "MoTa", nullable = false, length = 1000)
    private String moTa;

    @Column(name = "MucUuTien", nullable = false)
    private MucUuTienBaoTri mucUuTien = MucUuTienBaoTri.VUA;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private TrangThaiBaoTri trangThai = TrangThaiBaoTri.MOI;

    @Column(name = "NgayBao", nullable = false)
    private LocalDateTime ngayBao = LocalDateTime.now();

    @Column(name = "NgayHoanTat")
    private LocalDateTime ngayHoanTat;

    @Column(name = "ChiPhi", nullable = false, precision = 18, scale = 0)
    private BigDecimal chiPhi = BigDecimal.ZERO;

    public Integer getMaBaoTri() { return maBaoTri; }
    public void setMaBaoTri(Integer maBaoTri) { this.maBaoTri = maBaoTri; }
    public SanTheThao getSanTheThao() { return sanTheThao; }
    public void setSanTheThao(SanTheThao sanTheThao) { this.sanTheThao = sanTheThao; }
    public DungCu getDungCu() { return dungCu; }
    public void setDungCu(DungCu dungCu) { this.dungCu = dungCu; }
    public NguoiDung getNguoiBao() { return nguoiBao; }
    public void setNguoiBao(NguoiDung nguoiBao) { this.nguoiBao = nguoiBao; }
    public NguoiDung getNguoiXuLy() { return nguoiXuLy; }
    public void setNguoiXuLy(NguoiDung nguoiXuLy) { this.nguoiXuLy = nguoiXuLy; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public MucUuTienBaoTri getMucUuTien() { return mucUuTien; }
    public void setMucUuTien(MucUuTienBaoTri mucUuTien) { this.mucUuTien = mucUuTien; }
    public TrangThaiBaoTri getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiBaoTri trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getNgayBao() { return ngayBao; }
    public void setNgayBao(LocalDateTime ngayBao) { this.ngayBao = ngayBao; }
    public LocalDateTime getNgayHoanTat() { return ngayHoanTat; }
    public void setNgayHoanTat(LocalDateTime ngayHoanTat) { this.ngayHoanTat = ngayHoanTat; }
    public BigDecimal getChiPhi() { return chiPhi; }
    public void setChiPhi(BigDecimal chiPhi) { this.chiPhi = chiPhi; }
}
