package vn.sport.mis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.sport.mis.entity.KhungGioGia;
import vn.sport.mis.entity.enums.LoaiNgayGia;
import vn.sport.mis.entity.enums.LoaiSan;
import java.time.LocalTime;
import java.util.List;

public interface KhungGioGiaRepository extends JpaRepository<KhungGioGia, Integer> {
    List<KhungGioGia> findByCumSan_MaCumOrderByLoaiSanAscLoaiNgayAscGioBatDauAsc(Integer maCum);

    List<KhungGioGia> findByCumSan_MaCumAndLoaiSanAndLoaiNgayAndTrangThaiTrueOrderByGioBatDauAsc(
            Integer maCum, LoaiSan loaiSan, LoaiNgayGia loaiNgay);

    @Query("""
        SELECT COUNT(k) > 0 FROM KhungGioGia k
        WHERE k.cumSan.maCum = :maCum AND k.loaiSan = :loaiSan AND k.loaiNgay = :loaiNgay
          AND k.trangThai = true
          AND (:excludeId IS NULL OR k.maKhungGio <> :excludeId)
          AND k.gioBatDau < :gioKetThuc AND k.gioKetThuc > :gioBatDau
        """)
    boolean existsOverlappingSlot(
            @Param("maCum") Integer maCum,
            @Param("loaiSan") LoaiSan loaiSan,
            @Param("loaiNgay") LoaiNgayGia loaiNgay,
            @Param("gioBatDau") LocalTime gioBatDau,
            @Param("gioKetThuc") LocalTime gioKetThuc,
            @Param("excludeId") Integer excludeId);
}
