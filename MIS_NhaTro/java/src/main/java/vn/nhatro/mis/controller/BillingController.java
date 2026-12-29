package vn.nhatro.mis.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.nhatro.mis.dto.BillingDtos.*;
import vn.nhatro.mis.service.ChiSoHoaDonThanhToanService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BillingController {
    private final ChiSoHoaDonThanhToanService service;

    public BillingController(ChiSoHoaDonThanhToanService service) {
        this.service = service;
    }

    @GetMapping("/chi-so")
    public List<ChiSoDto> listChiSo(
            @RequestParam(required = false) Integer thang,
            @RequestParam(required = false) Integer nam) {
        LocalDate now = LocalDate.now();
        return service.listChiSo(thang != null ? thang : now.getMonthValue(), nam != null ? nam : now.getYear());
    }

    @PostMapping("/chi-so/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ChiSoDto> recordBatchChiSo(@Valid @RequestBody List<ChiSoRequest> items) {
        return service.recordBatchChiSo(items);
    }

    @GetMapping("/hoa-don")
    public List<HoaDonDto> listInvoices() {
        return service.listInvoices();
    }

    @GetMapping("/hoa-don/{id}")
    public HoaDonDto getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping("/hoa-don/generate-batch")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchHoaDonResultDto generateBatch(@Valid @RequestBody GenerateBatchHoaDonRequest req) {
        return service.generateBatchInvoices(req);
    }

    @PatchMapping("/hoa-don/{id}/phat-hanh")
    public HoaDonDto phatHanh(@PathVariable Integer id) {
        return service.phatHanhHoaDon(id);
    }

    @GetMapping("/thanh-toan")
    public List<ThanhToanDto> listThanhToan() {
        return service.listThanhToan();
    }

    @PostMapping("/hoa-don/{id}/thanh-toan")
    @ResponseStatus(HttpStatus.CREATED)
    public ThanhToanDto recordPayment(@PathVariable Integer id, @Valid @RequestBody ThanhToanRequest req) {
        return service.recordPayment(id, req);
    }
}
