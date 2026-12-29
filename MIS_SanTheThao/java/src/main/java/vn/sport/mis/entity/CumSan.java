package vn.sport.mis.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CumSan")
public class CumSan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCum")
    private Integer maCum;

    @Column(name = "TenCum", nullable = false, unique = true, length = 100)
    private String tenCum;

    @Column(name = "DiaChi", nullable = false, length = 250)
    private String diaChi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaQuanLy", nullable = false)
    private NguoiDung quanLy;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "GioMoCua", nullable = false)
    private LocalTime gioMoCua = LocalTime.of(5, 0);

    @Column(name = "GioDongCua", nullable = false)
    private LocalTime gioDongCua = LocalTime.of(23, 0);

    @Column(name = "TrangThai", nullable = false)
    private Boolean trangThai = true;

    @OneToMany(mappedBy = "cumSan")
    private List<SanTheThao> danhSachSan = new ArrayList<>();

    @OneToMany(mappedBy = "cumSan")
    private List<KhungGioGia> danhSachKhungGio = new ArrayList<>();

    @OneToMany(mappedBy = "cumSan")
    private List<DungCu> danhSachDungCu = new ArrayList<>();

    public Integer getMaCum() { return maCum; }
    public void setMaCum(Integer maCum) { this.maCum = maCum; }
    public String getTenCum() { return tenCum; }
    public void setTenCum(String tenCum) { this.tenCum = tenCum; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public NguoiDung getQuanLy() { return quanLy; }
    public void setQuanLy(NguoiDung quanLy) { this.quanLy = quanLy; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public LocalTime getGioMoCua() { return gioMoCua; }
    public void setGioMoCua(LocalTime gioMoCua) { this.gioMoCua = gioMoCua; }
    public LocalTime getGioDongCua() { return gioDongCua; }
    public void setGioDongCua(LocalTime gioDongCua) { this.gioDongCua = gioDongCua; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public List<SanTheThao> getDanhSachSan() { return danhSachSan; }
    public List<KhungGioGia> getDanhSachKhungGio() { return danhSachKhungGio; }
    public List<DungCu> getDanhSachDungCu() { return danhSachDungCu; }
}
