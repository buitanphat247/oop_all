package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.DichVu;

import java.util.List;

public interface DichVuRepository extends JpaRepository<DichVu, Integer> {
    boolean existsByTenDichVu(String tenDichVu);
    List<DichVu> findByTrangThaiTrueOrderByLoaiDichVuAsc();
}
