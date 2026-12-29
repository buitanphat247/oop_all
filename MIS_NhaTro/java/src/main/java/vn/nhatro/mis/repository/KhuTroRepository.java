package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.KhuTro;

import java.util.List;

public interface KhuTroRepository extends JpaRepository<KhuTro, Integer> {
    boolean existsByTenKhu(String tenKhu);
    List<KhuTro> findByQuanLy_MaNguoiDung(Integer maQuanLy);
}
