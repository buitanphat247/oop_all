package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.BookingDtos.*;
import vn.sport.mis.service.DungCuService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DungCuController {
    private final DungCuService dungCuService;

    public DungCuController(DungCuService dungCuService) {
        this.dungCuService = dungCuService;
    }

    @GetMapping("/dung-cu")
    public List<DungCuDto> listDungCu(@RequestParam(required = false) Integer maCum) {
        return dungCuService.listDungCu(maCum);
    }

    @PostMapping("/dung-cu")
    @ResponseStatus(HttpStatus.CREATED)
    public DungCuDto createDungCu(@Valid @RequestBody DungCuRequest req) {
        return dungCuService.createDungCu(req);
    }

    @PutMapping("/dung-cu/{id}")
    public DungCuDto updateDungCu(@PathVariable Integer id, @Valid @RequestBody DungCuRequest req) {
        return dungCuService.updateDungCu(id, req);
    }

    @GetMapping("/thue-dung-cu")
    public List<ThueDungCuDto> listRentals(@RequestParam(required = false) Integer maDatSan) {
        return dungCuService.listRentals(maDatSan);
    }

    @PostMapping("/thue-dung-cu")
    @ResponseStatus(HttpStatus.CREATED)
    public ThueDungCuDto rentEquipment(@Valid @RequestBody ThueDungCuRequest req) {
        return dungCuService.rentEquipment(req);
    }

    @PatchMapping("/thue-dung-cu/{id}/hoan-tra")
    public ThueDungCuDto returnEquipment(@PathVariable Integer id, @Valid @RequestBody HoanTraDungCuRequest req) {
        return dungCuService.returnEquipment(id, req);
    }
}
