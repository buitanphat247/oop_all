package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.BookingDtos.*;
import vn.sport.mis.dto.CatalogDtos.SanDto;
import vn.sport.mis.entity.enums.LoaiSan;
import vn.sport.mis.service.DatSanService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DatSanController {
    private final DatSanService datSanService;

    public DatSanController(DatSanService datSanService) {
        this.datSanService = datSanService;
    }

    @GetMapping("/san/trong")
    public List<SanDto> findAvailableCourts(
            @RequestParam(required = false) Integer maCum,
            @RequestParam(required = false) String loaiSan,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayDat,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioBatDau,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioKetThuc) {
        LoaiSan ls = (loaiSan != null && !loaiSan.isBlank()) ? LoaiSan.fromValue(loaiSan) : null;
        return datSanService.findAvailableCourts(maCum, ls, ngayDat, gioBatDau, gioKetThuc);
    }

    @GetMapping("/dat-san")
    public List<DatSanDto> listBookings(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return datSanService.listBookings(ngay);
    }

    @PostMapping("/dat-san")
    @ResponseStatus(HttpStatus.CREATED)
    public DatSanDto createBooking(@Valid @RequestBody DatSanRequest req) {
        return datSanService.createBooking(req);
    }

    @PatchMapping("/dat-san/{id}/trang-thai")
    public DatSanDto updateStatus(@PathVariable Integer id, @Valid @RequestBody UpdateDatSanStatusRequest req) {
        return datSanService.updateStatus(id, req);
    }

    @PatchMapping("/dat-san/{id}/huy")
    public DatSanDto cancelBooking(@PathVariable Integer id, @RequestParam(required = false) String lyDo) {
        return datSanService.cancelBooking(id, lyDo);
    }
}
