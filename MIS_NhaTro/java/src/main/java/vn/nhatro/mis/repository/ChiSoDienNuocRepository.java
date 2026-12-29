package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.ChiSoDienNuoc;

import java.util.List;
import java.util.Optional;

public interface ChiSoDienNuocRepository extends JpaRepository<ChiSoDienNuoc, Integer> {
    Optional<ChiSoDienNuoc> findByPhong_MaPhongAndThangAndNam(Integer maPhong, Byte thang, Short nam);
    Optional<ChiSoDienNuoc> findTopByPhong_MaPhongOrderByNamDescThangDesc(Integer maPhong);
    List<ChiSoDienNuoc> findByNamAndThangOrderByPhong_KhuTro_MaKhuAscPhong_SoPhongAsc(Short nam, Byte thang);
    List<ChiSoDienNuoc> findByPhong_KhuTro_QuanLy_MaNguoiDungAndNamAndThangOrderByPhong_SoPhongAsc(
            Integer maQuanLy, Short nam, Byte thang);
}
