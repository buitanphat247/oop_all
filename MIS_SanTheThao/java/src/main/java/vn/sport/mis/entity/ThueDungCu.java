package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.TrangThaiThueDungCu;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThueDungCu")
public class ThueDungCu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThue")
    private Integer maThue;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDatSan", nullable = false)
    private DatSan datSan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDungCu", nullable = false)
    private DungCu dungCu;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    @Column(name = "DonGiaApDung", nullable = false, precision = 18, scale = 0)
    private BigDecimal donGiaApDung;

    @Column(name = "ThoiGianGiao", nullable = false)
    private LocalDateTime thoiGianGiao = LocalDateTime.now();

    @Column(name = "ThoiGianTra")
    private LocalDateTime thoiGianTra;

    @Column(name = "TrangThai", nullable = false, length = 15)
    private TrangThaiThueDungCu trangThai = TrangThaiThueDungCu.DANG_THUE;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    public Integer getMaThue() { return maThue; }
    public void setMaThue(Integer maThue) { this.maThue = maThue; }
    public DatSan getDatSan() { return datSan; }
    public void setDatSan(DatSan datSan) { this.datSan = datSan; }
    public DungCu getDungCu() { return dungCu; }
    public void setDungCu(DungCu dungCu) { this.dungCu = dungCu; }
    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }
    public BigDecimal getDonGiaApDung() { return donGiaApDung; }
    public void setDonGiaApDung(BigDecimal donGiaApDung) { this.donGiaApDung = donGiaApDung; }
    public LocalDateTime getThoiGianGiao() { return thoiGianGiao; }
    public void setThoiGianGiao(LocalDateTime thoiGianGiao) { this.thoiGianGiao = thoiGianGiao; }
    public LocalDateTime getThoiGianTra() { return thoiGianTra; }
    public void setThoiGianTra(LocalDateTime thoiGianTra) { this.thoiGianTra = thoiGianTra; }
    public TrangThaiThueDungCu getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiThueDungCu trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
