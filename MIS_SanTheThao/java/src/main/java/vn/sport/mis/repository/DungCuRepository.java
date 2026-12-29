package vn.sport.mis.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.DungCu;
import java.util.List;
import java.util.Optional;

public interface DungCuRepository extends JpaRepository<DungCu, Integer> {
    List<DungCu> findByCumSan_MaCum(Integer maCum);
    List<DungCu> findByCumSan_QuanLy_MaNguoiDung(Integer maQuanLy);
    boolean existsByCumSan_MaCumAndTenDungCu(Integer maCum, String tenDungCu);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DungCu d JOIN FETCH d.cumSan WHERE d.maDungCu = :maDungCu")
    Optional<DungCu> findByIdForUpdate(@Param("maDungCu") Integer maDungCu);
}
