package vn.sport.mis.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.SanTheThao;
import vn.sport.mis.entity.enums.LoaiSan;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface SanTheThaoRepository extends JpaRepository<SanTheThao, Integer> {
    List<SanTheThao> findByCumSan_MaCum(Integer maCum);
    List<SanTheThao> findByCumSan_QuanLy_MaNguoiDung(Integer maQuanLy);
    boolean existsByCumSan_MaCumAndMaSoSan(Integer maCum, String maSoSan);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SanTheThao s JOIN FETCH s.cumSan WHERE s.maSan = :maSan")
    Optional<SanTheThao> findByIdForUpdate(@Param("maSan") Integer maSan);

    @Query("""
        SELECT s FROM SanTheThao s JOIN FETCH s.cumSan c
        WHERE s.trangThai = vn.sport.mis.entity.enums.TrangThaiSan.SAN_SANG
          AND c.trangThai = true
          AND (:maCum IS NULL OR c.maCum = :maCum)
          AND (:loaiSan IS NULL OR s.loaiSan = :loaiSan)
          AND c.gioMoCua <= :gioBatDau AND c.gioDongCua >= :gioKetThuc
          AND NOT EXISTS (
              SELECT d.maDatSan FROM DatSan d
              WHERE d.sanTheThao.maSan = s.maSan
                AND d.ngayDat = :ngayDat
                AND d.trangThai <> vn.sport.mis.entity.enums.TrangThaiDatSan.HUY
                AND d.gioBatDau < :gioKetThuc
                AND d.gioKetThuc > :gioBatDau
          )
        ORDER BY c.tenCum, s.maSoSan
        """)
    List<SanTheThao> findAvailableCourts(
            @Param("maCum") Integer maCum,
            @Param("loaiSan") LoaiSan loaiSan,
            @Param("ngayDat") LocalDate ngayDat,
            @Param("gioBatDau") LocalTime gioBatDau,
            @Param("gioKetThuc") LocalTime gioKetThuc);
}
