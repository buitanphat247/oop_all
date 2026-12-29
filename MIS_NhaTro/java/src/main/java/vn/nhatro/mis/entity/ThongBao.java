package vn.nhatro.mis.entity;

import jakarta.persistence.*;
import vn.nhatro.mis.entity.enums.DoiTuongThongBao;
import vn.nhatro.mis.entity.enums.TrangThaiThongBao;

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
    @JoinColumn(name = "MaKhu")
    private KhuTro khuTro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhong")
    private Phong phong;

    @Column(name = "NgayBatDau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Column(name = "TrangThai", nullable = false, length = 15)
    private TrangThaiThongBao trangThai = TrangThaiThongBao.DA_DANG;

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
    public KhuTro getKhuTro() { return khuTro; }
    public void setKhuTro(KhuTro khuTro) { this.khuTro = khuTro; }
    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public TrangThaiThongBao getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiThongBao trangThai) { this.trangThai = trangThai; }
}
