package vn.sport.mis.entity;

import jakarta.persistence.*;
import vn.sport.mis.entity.enums.DoiTuongThongBao;
import vn.sport.mis.entity.enums.TrangThaiThongBao;
import java.time.LocalDate;

@Entity
@Table(name = "ThongBao")
public class ThongBao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThongBao")
    private Integer maThongBao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNguoiDang", nullable = false)
    private NguoiDung nguoiDang;

    @Column(name = "TieuDe", nullable = false, length = 150)
    private String tieuDe;

    @Column(name = "NoiDung", nullable = false, length = 2000)
    private String noiDung;

    @Column(name = "DoiTuong", nullable = false, length = 15)
    private DoiTuongThongBao doiTuong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaCum")
    private CumSan cumSan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKhachHang")
    private KhachHang khachHang;

    @Column(name = "NgayBatDau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Column(name = "TrangThai", nullable = false, length = 15)
    private TrangThaiThongBao trangThai = TrangThaiThongBao.NHAP;

    public Integer getMaThongBao() { return maThongBao; }
    public void setMaThongBao(Integer maThongBao) { this.maThongBao = maThongBao; }
    public NguoiDung getNguoiDang() { return nguoiDang; }
    public void setNguoiDang(NguoiDung nguoiDang) { this.nguoiDang = nguoiDang; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public DoiTuongThongBao getDoiTuong() { return doiTuong; }
    public void setDoiTuong(DoiTuongThongBao doiTuong) { this.doiTuong = doiTuong; }
    public CumSan getCumSan() { return cumSan; }
    public void setCumSan(CumSan cumSan) { this.cumSan = cumSan; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public TrangThaiThongBao getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiThongBao trangThai) { this.trangThai = trangThai; }
}
