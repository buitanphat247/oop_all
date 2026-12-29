package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.nhatro.mis.entity.VaiTro;
import vn.nhatro.mis.entity.enums.TenVaiTro;

import java.util.Optional;

public interface VaiTroRepository extends JpaRepository<VaiTro, Integer> {
    Optional<VaiTro> findByTenVaiTro(TenVaiTro tenVaiTro);
}
