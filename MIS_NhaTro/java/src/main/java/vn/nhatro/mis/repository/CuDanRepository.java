package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.nhatro.mis.entity.CuDan;

import java.util.List;
import java.util.Optional;

public interface CuDanRepository extends JpaRepository<CuDan, Integer> {
    Optional<CuDan> findByNguoiDung_MaNguoiDung(Integer maNguoiDung);
    boolean existsByCccd(String cccd);

    @Query("""
        select c from CuDan c
        where (:kw is null or lower(c.hoTen) like lower(concat('%', :kw, '%'))
               or c.cccd like concat('%', :kw, '%')
               or c.soDienThoai like concat('%', :kw, '%'))
        order by c.maCuDan desc
        """)
    List<CuDan> search(@Param("kw") String keyword);
}
