package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.nhatro.mis.entity.HopDongThue;
import vn.nhatro.mis.entity.enums.TrangThaiHopDong;

import java.time.LocalDate;
import java.util.List;

public interface HopDongThueRepository extends JpaRepository<HopDongThue, Integer> {
    List<HopDongThue> findByPhong_KhuTro_QuanLy_MaNguoiDungOrderByNgayLapDesc(Integer maQuanLy);
    List<HopDongThue> findByCuDan_MaCuDanOrderByNgayLapDesc(Integer maCuDan);
    List<HopDongThue> findByTrangThaiOrderByNgayLapDesc(TrangThaiHopDong trangThai);

    @Query("""
        select count(h) > 0 from HopDongThue h
        where h.phong.maPhong = :maPhong
          and h.trangThai = :hieuLuc
          and (:excludeId is null or h.maHopDong <> :excludeId)
          and h.ngayBatDau <= :ngayKetThuc
          and h.ngayKetThuc >= :ngayBatDau
        """)
    boolean existsOverlappingActiveContract(
            @Param("maPhong") Integer maPhong,
            @Param("ngayBatDau") LocalDate ngayBatDau,
            @Param("ngayKetThuc") LocalDate ngayKetThuc,
            @Param("excludeId") Integer excludeId,
            @Param("hieuLuc") TrangThaiHopDong hieuLuc);

    @Query("""
        select h from HopDongThue h
        where h.trangThai = :hieuLuc
          and h.ngayBatDau <= :cuoiKy
          and h.ngayKetThuc >= :dauKy
          and (:maKhu is null or h.phong.khuTro.maKhu = :maKhu)
          and (:maQuanLy is null or h.phong.khuTro.quanLy.maNguoiDung = :maQuanLy)
        order by h.phong.khuTro.maKhu asc, h.phong.soPhong asc
        """)
    List<HopDongThue> findActiveForPeriod(
            @Param("dauKy") LocalDate dauKy,
            @Param("cuoiKy") LocalDate cuoiKy,
            @Param("maKhu") Integer maKhu,
            @Param("maQuanLy") Integer maQuanLy,
            @Param("hieuLuc") TrangThaiHopDong hieuLuc);
}
