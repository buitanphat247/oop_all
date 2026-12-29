package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.ThongBao;
import java.time.LocalDate;
import java.util.List;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    @Query("""
        SELECT t FROM ThongBao t
        WHERE t.trangThai = vn.sport.mis.entity.enums.TrangThaiThongBao.DA_DANG
          AND t.ngayKetThuc >= :ngay AND t.ngayBatDau <= :ngayWindow
        ORDER BY t.ngayBatDau ASC, t.maThongBao ASC
        """)
    List<ThongBao> findActiveInWindow(@Param("ngay") LocalDate ngay, @Param("ngayWindow") LocalDate ngayWindow);
}
