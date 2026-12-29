package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.sport.mis.entity.ThueDungCu;
import vn.sport.mis.entity.enums.TrangThaiThueDungCu;
import java.util.List;

public interface ThueDungCuRepository extends JpaRepository<ThueDungCu, Integer> {
    List<ThueDungCu> findByDatSan_MaDatSan(Integer maDatSan);
    List<ThueDungCu> findByTrangThaiOrderByThoiGianGiaoAsc(TrangThaiThueDungCu trangThai);
    List<ThueDungCu> findByDatSan_SanTheThao_CumSan_QuanLy_MaNguoiDungOrderByThoiGianGiaoDesc(Integer maQuanLy);
}
