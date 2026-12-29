package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.nhatro.mis.entity.ThanhToan;

import java.math.BigDecimal;
import java.util.List;

public interface ThanhToanRepository extends JpaRepository<ThanhToan, Integer> {
    List<ThanhToan> findByHoaDon_MaHoaDonOrderByNgayThanhToanAsc(Integer maHoaDon);
    List<ThanhToan> findAllByOrderByNgayThanhToanDesc();
    List<ThanhToan> findByHoaDon_HopDong_Phong_KhuTro_QuanLy_MaNguoiDungOrderByNgayThanhToanDesc(Integer maQuanLy);

    @Query("select coalesce(sum(t.soTien), 0) from ThanhToan t where t.hoaDon.maHoaDon = :maHoaDon")
    BigDecimal sumPaidByHoaDon(@Param("maHoaDon") Integer maHoaDon);
}
