package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.KhachHang;
import java.util.List;
import java.util.Optional;

public interface KhachHangRepository extends JpaRepository<KhachHang, Integer> {
    boolean existsBySoDienThoai(String soDienThoai);
    Optional<KhachHang> findByNguoiDung_MaNguoiDung(Integer maNguoiDung);

    @Query("""
        SELECT k FROM KhachHang k
        WHERE :kw IS NULL OR LOWER(k.hoTen) LIKE LOWER(CONCAT('%', :kw, '%'))
           OR k.soDienThoai LIKE CONCAT('%', :kw, '%')
        ORDER BY k.hoTen
        """)
    List<KhachHang> searchByKeyword(@Param("kw") String keyword);
}
