package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.DangKyDichVu;
import vn.nhatro.mis.entity.enums.TrangThaiDangKy;

import java.util.List;

public interface DangKyDichVuRepository extends JpaRepository<DangKyDichVu, Integer> {
    List<DangKyDichVu> findByHopDong_MaHopDongOrderByMaDangKyAsc(Integer maHopDong);
    List<DangKyDichVu> findByHopDong_MaHopDongAndTrangThai(Integer maHopDong, TrangThaiDangKy trangThai);
}
