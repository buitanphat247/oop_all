package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.SuCoBaoTri;

import java.util.List;

public interface SuCoBaoTriRepository extends JpaRepository<SuCoBaoTri, Integer> {
    List<SuCoBaoTri> findAllByOrderByMucUuTienDescNgayBaoAsc();
    List<SuCoBaoTri> findByPhong_KhuTro_QuanLy_MaNguoiDungOrderByMucUuTienDescNgayBaoAsc(Integer maQuanLy);
    List<SuCoBaoTri> findByCuDan_MaCuDanOrderByNgayBaoDesc(Integer maCuDan);
}
