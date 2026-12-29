package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.TrangThaiDangKy;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "DangKyDichVu", uniqueConstraints = {
        @UniqueConstraint(name = "UQ_DangKyDichVu", columnNames = {"MaHopDong", "MaDichVu", "NgayBatDau"})
})
public class DangKyDichVu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDangKy")
    private Integer maDangKy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHopDong", nullable = false)
    private HopDongThue hopDong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaDichVu", nullable = false)
    private DichVu dichVu;

    @Column(name = "NgayBatDau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc")
    private LocalDate ngayKetThuc;

    @Column(name = "DonGiaApDung", nullable = false, precision = 18, scale = 0)
    private BigDecimal donGiaApDung;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong = 1;

    @Column(name = "TrangThai", nullable = false, length = 15)
    private TrangThaiDangKy trangThai = TrangThaiDangKy.HOAT_DONG;

    public Integer getMaDangKy() { return maDangKy; }
    public void setMaDangKy(Integer maDangKy) { this.maDangKy = maDangKy; }
    public HopDongThue getHopDong() { return hopDong; }
    public void setHopDong(HopDongThue hopDong) { this.hopDong = hopDong; }
    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public BigDecimal getDonGiaApDung() { return donGiaApDung; }
    public void setDonGiaApDung(BigDecimal donGiaApDung) { this.donGiaApDung = donGiaApDung; }
    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }
    public TrangThaiDangKy getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiDangKy trangThai) { this.trangThai = trangThai; }
}
