package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.CatalogDtos.*;
import vn.sport.mis.service.CatalogService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/cum-san")
    public List<CumSanDto> listCumSan() {
        return catalogService.listCumSan();
    }

    @PostMapping("/cum-san")
    @ResponseStatus(HttpStatus.CREATED)
    public CumSanDto createCumSan(@Valid @RequestBody CumSanRequest req) {
        return catalogService.createCumSan(req);
    }

    @PutMapping("/cum-san/{id}")
    public CumSanDto updateCumSan(@PathVariable Integer id, @Valid @RequestBody CumSanRequest req) {
        return catalogService.updateCumSan(id, req);
    }

    @GetMapping("/san")
    public List<SanDto> listSan(@RequestParam(required = false) Integer maCum) {
        return catalogService.listSan(maCum);
    }

    @PostMapping("/san")
    @ResponseStatus(HttpStatus.CREATED)
    public SanDto createSan(@Valid @RequestBody SanRequest req) {
        return catalogService.createSan(req);
    }

    @PutMapping("/san/{id}")
    public SanDto updateSan(@PathVariable Integer id, @Valid @RequestBody SanRequest req) {
        return catalogService.updateSan(id, req);
    }

    @GetMapping("/khung-gio-gia")
    public List<KhungGioGiaDto> listKhungGio(@RequestParam(required = false) Integer maCum) {
        return catalogService.listKhungGio(maCum);
    }

    @PostMapping("/khung-gio-gia")
    @ResponseStatus(HttpStatus.CREATED)
    public KhungGioGiaDto createKhungGio(@Valid @RequestBody KhungGioGiaRequest req) {
        return catalogService.createKhungGio(req);
    }

    @GetMapping("/khach-hang")
    public List<KhachHangDto> searchKhachHang(@RequestParam(required = false) String keyword) {
        return catalogService.searchKhachHang(keyword);
    }

    @PostMapping("/khach-hang")
    @ResponseStatus(HttpStatus.CREATED)
    public KhachHangDto createKhachHang(@Valid @RequestBody KhachHangRequest req) {
        return catalogService.createKhachHang(req);
    }

    @PutMapping("/khung-gio-gia/{id}")
    public KhungGioGiaDto updateKhungGio(@PathVariable Integer id, @Valid @RequestBody KhungGioGiaRequest req) {
        return catalogService.updateKhungGio(id, req);
    }

    @PutMapping("/khach-hang/{id}")
    public KhachHangDto updateKhachHang(@PathVariable Integer id, @Valid @RequestBody KhachHangRequest req) {
        return catalogService.updateKhachHang(id, req);
    }

    @DeleteMapping("/cum-san/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCumSan(@PathVariable Integer id) { catalogService.deleteCumSan(id); }

    @DeleteMapping("/san/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSan(@PathVariable Integer id) { catalogService.deleteSan(id); }

    @DeleteMapping("/khung-gio-gia/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKhungGio(@PathVariable Integer id) { catalogService.deleteKhungGio(id); }

    @DeleteMapping("/khach-hang/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKhachHang(@PathVariable Integer id) { catalogService.deleteKhachHang(id); }
}
