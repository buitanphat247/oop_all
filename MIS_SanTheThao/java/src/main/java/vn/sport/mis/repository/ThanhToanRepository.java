package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.ThanhToan;
import java.math.BigDecimal;
import java.util.List;

public interface ThanhToanRepository extends JpaRepository<ThanhToan, Integer> {
    List<ThanhToan> findByHoaDon_MaHoaDonOrderByNgayThanhToanAsc(Integer maHoaDon);
    boolean existsByMaBienLai(String maBienLai);

    @Query("SELECT COALESCE(SUM(t.soTien), 0) FROM ThanhToan t WHERE t.hoaDon.maHoaDon = :maHoaDon")
    BigDecimal sumPaidByHoaDon(@Param("maHoaDon") Integer maHoaDon);
}
