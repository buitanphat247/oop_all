package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.sport.mis.entity.VaiTro;
import vn.sport.mis.entity.enums.TenVaiTro;
import java.util.Optional;

public interface VaiTroRepository extends JpaRepository<VaiTro, Integer> {
    Optional<VaiTro> findByTenVaiTro(TenVaiTro tenVaiTro);
}
