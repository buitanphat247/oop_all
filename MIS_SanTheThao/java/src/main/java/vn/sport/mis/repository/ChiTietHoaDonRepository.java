package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.sport.mis.entity.ChiTietHoaDon;
import java.util.List;

public interface ChiTietHoaDonRepository extends JpaRepository<ChiTietHoaDon, Integer> {
    List<ChiTietHoaDon> findByHoaDon_MaHoaDonOrderByMaChiTietAsc(Integer maHoaDon);
}
