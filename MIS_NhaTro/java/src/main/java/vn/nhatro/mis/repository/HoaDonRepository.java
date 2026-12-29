package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.HoaDon;

import java.util.List;
import java.util.Optional;

public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {
    Optional<HoaDon> findByHopDong_MaHopDongAndThangAndNam(Integer maHopDong, Byte thang, Short nam);
    boolean existsByHopDong_MaHopDongAndThangAndNam(Integer maHopDong, Byte thang, Short nam);
    List<HoaDon> findAllByOrderByNamDescThangDescMaHoaDonDesc();
    List<HoaDon> findByHopDong_Phong_KhuTro_QuanLy_MaNguoiDungOrderByNamDescThangDescMaHoaDonDesc(Integer maQuanLy);
    List<HoaDon> findByHopDong_CuDan_MaCuDanOrderByNamDescThangDescMaHoaDonDesc(Integer maCuDan);
}
