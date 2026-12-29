package vn.nhatro.mis.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.nhatro.mis.entity.Phong;
import vn.nhatro.mis.entity.enums.TrangThaiHopDong;
import vn.nhatro.mis.entity.enums.TrangThaiPhong;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PhongRepository extends JpaRepository<Phong, Integer> {
    List<Phong> findByKhuTro_MaKhuOrderBySoPhongAsc(Integer maKhu);
    List<Phong> findByKhuTro_QuanLy_MaNguoiDungOrderByKhuTro_MaKhuAscSoPhongAsc(Integer maQuanLy);
    boolean existsByKhuTro_MaKhuAndSoPhong(Integer maKhu, String soPhong);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Phong p where p.maPhong = :maPhong")
    Optional<Phong> findByIdWithLock(@Param("maPhong") Integer maPhong);

    @Query("""
        select p from Phong p
        where p.trangThai = :sanSang
          and (:maKhu is null or p.khuTro.maKhu = :maKhu)
          and (:maQuanLy is null or p.khuTro.quanLy.maNguoiDung = :maQuanLy)
          and not exists (
              select h.maHopDong from HopDongThue h
              where h.phong.maPhong = p.maPhong
                and h.trangThai = :hieuLuc
                and h.ngayBatDau <= :denNgay
                and h.ngayKetThuc >= :tuNgay
          )
        order by p.khuTro.maKhu asc, p.soPhong asc
        """)
    List<Phong> findAvailableRooms(
            @Param("maKhu") Integer maKhu,
            @Param("maQuanLy") Integer maQuanLy,
            @Param("tuNgay") LocalDate tuNgay,
            @Param("denNgay") LocalDate denNgay,
            @Param("sanSang") TrangThaiPhong sanSang,
            @Param("hieuLuc") TrangThaiHopDong hieuLuc);
}
