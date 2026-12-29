package vn.sport.mis.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.sport.mis.dto.OperationsDtos.*;
import vn.sport.mis.service.OperationsAndReportService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OperationsReportController {
    private final OperationsAndReportService service;

    public OperationsReportController(OperationsAndReportService service) {
        this.service = service;
    }

    @GetMapping("/bao-tri")
    public List<BaoTriDto> listBaoTri() {
        return service.listBaoTri();
    }

    @PostMapping("/bao-tri")
    @ResponseStatus(HttpStatus.CREATED)
    public BaoTriDto createBaoTri(@Valid @RequestBody BaoTriRequest req) {
        return service.createBaoTri(req);
    }

    @PatchMapping("/bao-tri/{id}/xu-ly")
    public BaoTriDto processBaoTri(@PathVariable Integer id, @Valid @RequestBody XuLyBaoTriRequest req) {
        return service.processBaoTri(id, req);
    }

    @GetMapping("/thong-bao/hieu-luc")
    public List<ThongBaoDto> listThongBao(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return service.listThongBaoHieuLuc(ngay);
    }

    @PostMapping("/thong-bao")
    @ResponseStatus(HttpStatus.CREATED)
    public ThongBaoDto createThongBao(@Valid @RequestBody ThongBaoRequest req) {
        return service.createThongBao(req);
    }

    @GetMapping("/bao-cao/dashboard")
    public Map<String, Object> dashboard(
            @RequestParam(required = false) Integer nam,
            @RequestParam(required = false) Integer thang) {
        LocalDate now = LocalDate.now();
        return service.getDashboard(nam != null ? nam : now.getYear(), thang != null ? thang : now.getMonthValue());
    }

    @GetMapping("/bao-cao/doanh-thu")
    public List<Map<String, Object>> doanhThu(@RequestParam(required = false) Integer nam) {
        return service.getDoanhThu12Thang(nam != null ? nam : LocalDate.now().getYear());
    }

    @GetMapping("/bao-cao/cong-no")
    public List<Map<String, Object>> congNo(@RequestParam(defaultValue = "false") boolean quaHan) {
        return service.getCongNo(quaHan);
    }
}
