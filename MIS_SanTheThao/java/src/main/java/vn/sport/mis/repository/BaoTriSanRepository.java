package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.BaoTriSan;
import java.util.List;

public interface BaoTriSanRepository extends JpaRepository<BaoTriSan, Integer> {
    @Query("""
        SELECT b FROM BaoTriSan b
        LEFT JOIN b.sanTheThao s LEFT JOIN s.cumSan cs
        LEFT JOIN b.dungCu dc LEFT JOIN dc.cumSan cdc
        WHERE :maQuanLy IS NULL
           OR (cs IS NOT NULL AND cs.quanLy.maNguoiDung = :maQuanLy)
           OR (cdc IS NOT NULL AND cdc.quanLy.maNguoiDung = :maQuanLy)
        ORDER BY b.mucUuTien DESC, b.ngayBao ASC
        """)
    List<BaoTriSan> findAllScoped(@Param("maQuanLy") Integer maQuanLy);
}
