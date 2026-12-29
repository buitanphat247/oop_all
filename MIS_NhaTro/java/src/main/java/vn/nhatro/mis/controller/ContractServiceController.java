package vn.nhatro.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.nhatro.mis.dto.ContractServiceDtos.*;
import vn.nhatro.mis.service.HopDongDichVuService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContractServiceController {
    private final HopDongDichVuService service;

    public ContractServiceController(HopDongDichVuService service) {
        this.service = service;
    }

    @GetMapping("/hop-dong")
    public List<HopDongDto> listHopDong() {
        return service.listHopDong();
    }

    @PostMapping("/hop-dong")
    @ResponseStatus(HttpStatus.CREATED)
    public HopDongDto createHopDong(@Valid @RequestBody HopDongRequest req) {
        return service.createHopDong(req);
    }

    @PatchMapping("/hop-dong/{id}/gia-han")
    public HopDongDto giaHanHopDong(@PathVariable Integer id, @Valid @RequestBody GiaHanHopDongRequest req) {
        return service.giaHanHopDong(id, req);
    }

    @PatchMapping("/hop-dong/{id}/thanh-ly")
    public HopDongDto thanhLyHopDong(@PathVariable Integer id, @RequestBody(required = false) ThanhLyHopDongRequest req) {
        return service.thanhLyHopDong(id, req);
    }

    @GetMapping("/dich-vu")
    public List<DichVuDto> listDichVu() {
        return service.listDichVu();
    }

    @PostMapping("/dich-vu")
    @ResponseStatus(HttpStatus.CREATED)
    public DichVuDto createDichVu(@Valid @RequestBody DichVuRequest req) {
        return service.createDichVu(req);
    }

    @PutMapping("/dich-vu/{id}")
    public DichVuDto updateDichVu(@PathVariable Integer id, @Valid @RequestBody DichVuRequest req) {
        return service.updateDichVu(id, req);
    }

    @GetMapping("/dang-ky-dich-vu")
    public List<DangKyDichVuDto> listDangKy(@RequestParam Integer maHopDong) {
        return service.listDangKy(maHopDong);
    }

    @PostMapping("/dang-ky-dich-vu")
    @ResponseStatus(HttpStatus.CREATED)
    public DangKyDichVuDto registerService(@Valid @RequestBody DangKyDichVuRequest req) {
        return service.registerService(req);
    }

    @PatchMapping("/dang-ky-dich-vu/{id}/huy")
    public DangKyDichVuDto cancelService(@PathVariable Integer id) {
        return service.cancelService(id);
    }
}
