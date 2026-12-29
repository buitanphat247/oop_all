package vn.sport.mis.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.HoaDon;
import java.util.List;
import java.util.Optional;

public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {
    Optional<HoaDon> findByDatSan_MaDatSan(Integer maDatSan);
    boolean existsByDatSan_MaDatSan(Integer maDatSan);
    List<HoaDon> findByDatSan_SanTheThao_CumSan_QuanLy_MaNguoiDungOrderByNgayLapDesc(Integer maQuanLy);
    List<HoaDon> findByDatSan_KhachHang_NguoiDung_MaNguoiDungOrderByNgayLapDesc(Integer maNguoiDung);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM HoaDon h JOIN FETCH h.datSan d JOIN FETCH d.sanTheThao s JOIN FETCH s.cumSan WHERE h.maHoaDon = :id")
    Optional<HoaDon> findByIdForUpdate(@Param("id") Integer id);
}
