package vn.nhatro.mis.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.nhatro.mis.dto.OperationsDtos.*;
import vn.nhatro.mis.service.SuCoThongBaoReportService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OperationsReportController {
    private final SuCoThongBaoReportService service;

    public OperationsReportController(SuCoThongBaoReportService service) {
        this.service = service;
    }

    @GetMapping("/su-co")
    public List<SuCoDto> listSuCo() {
        return service.listSuCo();
    }

    @PostMapping("/su-co")
    @ResponseStatus(HttpStatus.CREATED)
    public SuCoDto createSuCo(@Valid @RequestBody SuCoRequest req) {
        return service.createSuCo(req);
    }

    @PatchMapping("/su-co/{id}/xu-ly")
    public SuCoDto processSuCo(@PathVariable Integer id, @Valid @RequestBody XuLySuCoRequest req) {
        return service.processSuCo(id, req);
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

    @GetMapping("/bao-cao/tong-hop-thang")
    public Map<String, Object> tongHopThang(
            @RequestParam(required = false) Integer nam,
            @RequestParam(required = false) Integer thang) {
        LocalDate now = LocalDate.now();
        return service.getTongHopThang(nam != null ? nam : now.getYear(), thang != null ? thang : now.getMonthValue());
    }
}
