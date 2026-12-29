package vn.nhatro.mis.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.nhatro.mis.dto.PropertyDtos.*;
import vn.nhatro.mis.service.PropertyService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PropertyController {
    private final PropertyService service;

    public PropertyController(PropertyService service) {
        this.service = service;
    }

    @GetMapping("/khu-tro")
    public List<KhuTroDto> listKhuTro() {
        return service.listKhuTro();
    }

    @PostMapping("/khu-tro")
    @ResponseStatus(HttpStatus.CREATED)
    public KhuTroDto createKhuTro(@Valid @RequestBody KhuTroRequest req) {
        return service.createKhuTro(req);
    }

    @PutMapping("/khu-tro/{id}")
    public KhuTroDto updateKhuTro(@PathVariable Integer id, @Valid @RequestBody KhuTroRequest req) {
        return service.updateKhuTro(id, req);
    }

    @GetMapping("/phong")
    public List<PhongDto> listPhong(@RequestParam(required = false) Integer maKhu) {
        return service.listPhong(maKhu);
    }

    @GetMapping("/phong/trong")
    public List<PhongDto> findAvailableRooms(
            @RequestParam(required = false) Integer maKhu,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return service.findAvailableRooms(maKhu, tuNgay, denNgay);
    }

    @PostMapping("/phong")
    @ResponseStatus(HttpStatus.CREATED)
    public PhongDto createPhong(@Valid @RequestBody PhongRequest req) {
        return service.createPhong(req);
    }

    @PutMapping("/phong/{id}")
    public PhongDto updatePhong(@PathVariable Integer id, @Valid @RequestBody PhongRequest req) {
        return service.updatePhong(id, req);
    }

    @GetMapping("/cu-dan")
    public List<CuDanDto> searchCuDan(@RequestParam(required = false) String keyword) {
        return service.searchCuDan(keyword);
    }

    @PostMapping("/cu-dan")
    @ResponseStatus(HttpStatus.CREATED)
    public CuDanDto createCuDan(@Valid @RequestBody CuDanRequest req) {
        return service.createCuDan(req);
    }

    @PostMapping("/cu-dan/{id}/link-account")
    public CuDanDto linkAccount(@PathVariable Integer id, @RequestParam Integer maNguoiDung) {
        return service.linkAccount(id, maNguoiDung);
    }

    @PutMapping("/cu-dan/{id}")
    public CuDanDto updateCuDan(@PathVariable Integer id, @Valid @RequestBody CuDanRequest req) {
        return service.updateCuDan(id, req);
    }

    @DeleteMapping("/khu-tro/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKhuTro(@PathVariable Integer id) { service.deleteKhuTro(id); }

    @DeleteMapping("/phong/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhong(@PathVariable Integer id) { service.deletePhong(id); }

    @DeleteMapping("/cu-dan/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCuDan(@PathVariable Integer id) { service.deleteCuDan(id); }
}
