package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.NguoiDung;
import vn.nhatro.mis.entity.enums.TenVaiTro;

import java.util.List;
import java.util.Optional;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Integer> {
    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);
    boolean existsByTenDangNhap(String tenDangNhap);
    List<NguoiDung> findByVaiTro_TenVaiTroAndTrangThaiTrue(TenVaiTro tenVaiTro);
}
