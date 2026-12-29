package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.BillingDtos.*;
import vn.sport.mis.service.HoaDonThanhToanService;

import java.util.List;

@RestController
@RequestMapping("/api/hoa-don")
public class HoaDonThanhToanController {
    private final HoaDonThanhToanService service;

    public HoaDonThanhToanController(HoaDonThanhToanService service) {
        this.service = service;
    }

    @GetMapping
    public List<HoaDonDto> listInvoices() {
        return service.listInvoices();
    }

    @GetMapping("/{id}")
    public HoaDonDto getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping("/tu-dat-san/{maDatSan}")
    @ResponseStatus(HttpStatus.CREATED)
    public HoaDonDto createFromBooking(@PathVariable Integer maDatSan,
                                     @RequestBody(required = false) TaoHoaDonRequest req) {
        return service.createFromBooking(maDatSan, req);
    }

    @PostMapping("/{maHoaDon}/thanh-toan")
    @ResponseStatus(HttpStatus.CREATED)
    public ThanhToanDto recordPayment(@PathVariable Integer maHoaDon,
                                      @Valid @RequestBody ThanhToanRequest req) {
        return service.recordPayment(maHoaDon, req);
    }
}
