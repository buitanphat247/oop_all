package vn.nhatro.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.nhatro.mis.entity.ThongBao;

import java.time.LocalDate;
import java.util.List;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    @Query("""
        select t from ThongBao t
        where t.trangThai = vn.nhatro.mis.entity.enums.TrangThaiThongBao.DA_DANG
          and t.ngayKetThuc >= :tuNgay
          and t.ngayBatDau <= :denNgay
        order by t.ngayBatDau asc, t.maThongBao asc
        """)
    List<ThongBao> findActiveInWindow(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);
}
