package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.sport.mis.entity.CumSan;
import java.util.List;

public interface CumSanRepository extends JpaRepository<CumSan, Integer> {
    boolean existsByTenCum(String tenCum);
    List<CumSan> findByQuanLy_MaNguoiDung(Integer maQuanLy);
}
