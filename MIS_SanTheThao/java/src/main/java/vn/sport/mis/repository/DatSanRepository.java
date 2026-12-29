package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.DatSan;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface DatSanRepository extends JpaRepository<DatSan, Integer> {
    boolean existsByMaPhieuDat(String maPhieuDat);
    List<DatSan> findByKhachHang_NguoiDung_MaNguoiDungOrderByNgayDatDescGioBatDauDesc(Integer maNguoiDung);
    List<DatSan> findBySanTheThao_CumSan_QuanLy_MaNguoiDungOrderByNgayDatDescGioBatDauDesc(Integer maQuanLy);

    @Query("""
        SELECT COUNT(d) > 0 FROM DatSan d
        WHERE d.sanTheThao.maSan = :maSan
          AND d.ngayDat = :ngayDat
          AND d.trangThai <> vn.sport.mis.entity.enums.TrangThaiDatSan.HUY
          AND (:excludeId IS NULL OR d.maDatSan <> :excludeId)
          AND d.gioBatDau < :gioKetThuc AND d.gioKetThuc > :gioBatDau
        """)
    boolean existsOverlappingBooking(
            @Param("maSan") Integer maSan,
            @Param("ngayDat") LocalDate ngayDat,
            @Param("gioBatDau") LocalTime gioBatDau,
            @Param("gioKetThuc") LocalTime gioKetThuc,
            @Param("excludeId") Integer excludeId);

    @Query("""
        SELECT d FROM DatSan d
        JOIN FETCH d.sanTheThao s JOIN FETCH s.cumSan c JOIN FETCH d.khachHang kh
        WHERE (:ngay IS NULL OR d.ngayDat = :ngay)
          AND (:maQuanLy IS NULL OR c.quanLy.maNguoiDung = :maQuanLy)
        ORDER BY d.ngayDat DESC, d.gioBatDau ASC
        """)
    List<DatSan> searchSchedule(@Param("ngay") LocalDate ngay, @Param("maQuanLy") Integer maQuanLy);
}
