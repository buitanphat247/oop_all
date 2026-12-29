package vn.sport.desktop.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import vn.sport.desktop.config.AppConfig;
import vn.sport.desktop.models.SportModels.*;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/**
 * Cài đặt giao tiếp Spring Boot REST API qua Java HttpClient + Jackson (API Mode).
 */
public class ApiSportRepository implements ISportDataRepository {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private <T> T send(String method, String path, AuthSession session, Object body, TypeReference<T> typeRef) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.get().getApiBaseUrl() + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json");
            if (session != null && session.token != null) {
                builder.header("Authorization", "Bearer " + session.token);
            }
            HttpRequest.BodyPublisher pub = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));
            builder.method(method, pub);

            HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() < 200 || res.statusCode() >= 300) {
                throw new BusinessException(extractError(res.statusCode(), res.body()));
            }
            if (typeRef == null || res.body() == null || res.body().isBlank()) return null;
            return mapper.readValue(res.body(), typeRef);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("Không thể kết nối API (" + AppConfig.get().getApiBaseUrl() + "): " + ex.getMessage());
        }
    }

    private String extractError(int status, String body) {
        try {
            JsonNode n = mapper.readTree(body);
            if (n.has("message")) return n.get("message").asText();
            if (n.has("error")) return n.get("error").asText();
        } catch (Exception ignored) {}
        return "Lỗi API HTTP " + status;
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    @Override
    public boolean testConnection() {
        try {
            Map<String, String> res = send("GET", "/api/health", null, null, new TypeReference<>() {});
            return res != null && "UP".equalsIgnoreCase(res.get("status"));
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public AuthSession login(String username, String password) {
        return send("POST", "/api/auth/login", null, Map.of("tenDangNhap", username, "matKhau", password), new TypeReference<>() {});
    }

    @Override
    public void changePassword(AuthSession session, String oldPassword, String newPassword) {
        send("POST", "/api/auth/change-password", session, Map.of("matKhauCu", oldPassword, "matKhauMoi", newPassword), null);
    }

    @Override public List<VaiTro> listVaiTro() {
        return send("GET", "/api/roles", null, null, new TypeReference<>() {});
    }

    @Override public List<NguoiDung> listUsers(AuthSession session) {
        return send("GET", "/api/users", session, null, new TypeReference<>() {});
    }

    @Override public List<NguoiDung> listManagers(AuthSession session) {
        return send("GET", "/api/users/managers", session, null, new TypeReference<>() {});
    }

    @Override public NguoiDung createUser(AuthSession session, NguoiDung user, String rawPassword) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("vaiTro", user.tenVaiTro);
        req.put("tenDangNhap", user.tenDangNhap);
        req.put("matKhau", rawPassword);
        req.put("hoTen", user.hoTen);
        req.put("email", user.email);
        req.put("soDienThoai", user.soDienThoai);
        return send("POST", "/api/users", session, req, new TypeReference<>() {});
    }

    @Override public void toggleUserStatus(AuthSession session, Integer userId, boolean active) {
        send("PATCH", "/api/users/" + userId + "/status?trangThai=" + active, session, null, new TypeReference<NguoiDung>() {});
    }

    @Override public List<CumSan> listCumSan(AuthSession session) {
        return send("GET", "/api/cum-san", session, null, new TypeReference<>() {});
    }

    @Override public CumSan saveCumSan(AuthSession session, CumSan item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("tenCum", item.tenCum); req.put("diaChi", item.diaChi);
        req.put("maQuanLy", item.maQuanLy); req.put("soDienThoai", item.soDienThoai);
        req.put("gioMoCua", item.gioMoCua); req.put("gioDongCua", item.gioDongCua);
        req.put("trangThai", item.trangThai);
        if (item.maCum == null) return send("POST", "/api/cum-san", session, req, new TypeReference<>() {});
        return send("PUT", "/api/cum-san/" + item.maCum, session, req, new TypeReference<>() {});
    }

    @Override public void deleteCumSan(AuthSession session, Integer id) {
        send("DELETE", "/api/cum-san/" + id, session, null, null);
    }

    @Override public List<SanTheThao> listSan(AuthSession session, Integer maCum) {
        String p = maCum != null ? "/api/san?maCum=" + maCum : "/api/san";
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override public List<SanTheThao> findAvailableCourts(AuthSession session, Integer maCum, String loaiSan, String ngayDat, String gioBd, String gioKt) {
        StringBuilder sb = new StringBuilder("/api/san/trong?ngayDat=").append(enc(ngayDat))
                .append("&gioBatDau=").append(enc(gioBd))
                .append("&gioKetThuc=").append(enc(gioKt));
        if (maCum != null) sb.append("&maCum=").append(maCum);
        if (loaiSan != null && !loaiSan.isBlank()) sb.append("&loaiSan=").append(enc(loaiSan));
        return send("GET", sb.toString(), session, null, new TypeReference<>() {});
    }

    @Override public SanTheThao saveSan(AuthSession session, SanTheThao item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maCum", item.maCum); req.put("maSoSan", item.maSoSan);
        req.put("loaiSan", item.loaiSan); req.put("giaCoBan", item.giaCoBan);
        req.put("trangThai", item.trangThai); req.put("moTa", item.moTa);
        if (item.maSan == null) return send("POST", "/api/san", session, req, new TypeReference<>() {});
        return send("PUT", "/api/san/" + item.maSan, session, req, new TypeReference<>() {});
    }

    @Override public void deleteSan(AuthSession session, Integer id) {
        send("DELETE", "/api/san/" + id, session, null, null);
    }

    @Override public List<KhachHang> searchKhachHang(AuthSession session, String keyword) {
        String p = (keyword == null || keyword.isBlank()) ? "/api/khach-hang" : "/api/khach-hang?keyword=" + enc(keyword.trim());
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override public KhachHang saveKhachHang(AuthSession session, KhachHang item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("hoTen", item.hoTen); req.put("soDienThoai", item.soDienThoai);
        req.put("cccd", item.cccd); req.put("gioiTinh", item.gioiTinh);
        req.put("hangThanhVien", item.hangThanhVien); req.put("maNguoiDung", item.maNguoiDung);
        req.put("trangThai", item.trangThai);
        if (item.maKhachHang == null) return send("POST", "/api/khach-hang", session, req, new TypeReference<>() {});
        return send("PUT", "/api/khach-hang/" + item.maKhachHang, session, req, new TypeReference<>() {});
    }

    @Override public void deleteKhachHang(AuthSession session, Integer id) {
        send("DELETE", "/api/khach-hang/" + id, session, null, null);
    }

    @Override public List<KhungGioGia> listKhungGio(Integer maCum) {
        String p = maCum != null ? "/api/khung-gio-gia?maCum=" + maCum : "/api/khung-gio-gia";
        return send("GET", p, null, null, new TypeReference<>() {});
    }

    @Override public KhungGioGia saveKhungGio(AuthSession session, KhungGioGia item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maCum", item.maCum); req.put("loaiSan", item.loaiSan); req.put("loaiNgay", item.loaiNgay);
        req.put("tenKhungGio", item.tenKhungGio); req.put("gioBatDau", item.gioBatDau);
        req.put("gioKetThuc", item.gioKetThuc); req.put("donGiaGio", item.donGiaGio); req.put("trangThai", item.trangThai);
        if (item.maKhungGio == null) return send("POST", "/api/khung-gio-gia", session, req, new TypeReference<>() {});
        return send("PUT", "/api/khung-gio-gia/" + item.maKhungGio, session, req, new TypeReference<>() {});
    }

    @Override public void deleteKhungGio(AuthSession session, Integer id) {
        send("DELETE", "/api/khung-gio-gia/" + id, session, null, null);
    }

    @Override public List<DatSan> listDatSan(AuthSession session, String ngay) {
        String p = (ngay == null || ngay.isBlank()) ? "/api/dat-san" : "/api/dat-san?ngay=" + enc(ngay);
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override
    public DatSan createDatSan(AuthSession session, Integer maSan, Integer maKhachHang, String ngayDat,
                               String gioBd, String gioKt, BigDecimal tienCoc, String ghiChu,
                               Integer maDungCuKem, int soLuongKem) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maSan", maSan); req.put("maKhachHang", maKhachHang);
        req.put("ngayDat", ngayDat); req.put("gioBatDau", gioBd); req.put("gioKetThuc", gioKt);
        req.put("tienCoc", tienCoc); req.put("ghiChu", ghiChu);
        if (maDungCuKem != null && soLuongKem > 0) {
            req.put("dungCuKemTheo", List.of(Map.of("maDungCu", maDungCuKem, "soLuong", soLuongKem)));
        }
        return send("POST", "/api/dat-san", session, req, new TypeReference<>() {});
    }

    @Override
    public DatSan updateDatSanStatus(AuthSession session, Integer id, String status, String ghiChu) {
        if ("Huy".equals(status)) {
            String p = "/api/dat-san/" + id + "/huy" + (ghiChu != null && !ghiChu.isBlank() ? "?lyDo=" + enc(ghiChu) : "");
            return send("PATCH", p, session, null, new TypeReference<>() {});
        }
        return send("PATCH", "/api/dat-san/" + id + "/trang-thai", session, Map.of("trangThai", status, "ghiChu", ghiChu == null ? "" : ghiChu), new TypeReference<>() {});
    }

    @Override public List<DungCu> listDungCu(AuthSession session, Integer maCum) {
        String p = maCum != null ? "/api/dung-cu?maCum=" + maCum : "/api/dung-cu";
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override public DungCu saveDungCu(AuthSession session, DungCu item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maCum", item.maCum); req.put("tenDungCu", item.tenDungCu);
        req.put("loaiDungCu", item.loaiDungCu); req.put("soLuongTong", item.soLuongTong);
        req.put("soLuongKhaDung", item.soLuongKhaDung); req.put("donGiaThue", item.donGiaThue);
        req.put("giaBoiThuong", item.giaBoiThuong); req.put("trangThai", item.trangThai);
        if (item.maDungCu == null) return send("POST", "/api/dung-cu", session, req, new TypeReference<>() {});
        return send("PUT", "/api/dung-cu/" + item.maDungCu, session, req, new TypeReference<>() {});
    }

    @Override public void deleteDungCu(AuthSession session, Integer id) {
        send("DELETE", "/api/dung-cu/" + id, session, null, null);
    }

    @Override public List<ThueDungCu> listThueDungCu(AuthSession session, Integer maDatSan) {
        String p = maDatSan != null ? "/api/thue-dung-cu?maDatSan=" + maDatSan : "/api/thue-dung-cu";
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override public ThueDungCu rentDungCu(AuthSession session, Integer maDatSan, Integer maDungCu, int soLuong, String ghiChu) {
        return send("POST", "/api/thue-dung-cu", session, Map.of("maDatSan", maDatSan, "maDungCu", maDungCu, "soLuong", soLuong, "ghiChu", ghiChu == null ? "" : ghiChu), new TypeReference<>() {});
    }

    @Override public ThueDungCu returnDungCu(AuthSession session, Integer maThue, String trangThai, String ghiChu) {
        return send("PATCH", "/api/thue-dung-cu/" + maThue + "/hoan-tra", session, Map.of("trangThai", trangThai, "ghiChu", ghiChu == null ? "" : ghiChu), new TypeReference<>() {});
    }

    @Override public List<HoaDon> listHoaDon(AuthSession session) {
        return send("GET", "/api/hoa-don", session, null, new TypeReference<>() {});
    }

    @Override public HoaDon getHoaDonDetail(AuthSession session, Integer maHoaDon) {
        return send("GET", "/api/hoa-don/" + maHoaDon, session, null, new TypeReference<>() {});
    }

    @Override
    public HoaDon createHoaDonFromBooking(AuthSession session, Integer maDatSan, String hanThanhToan,
                                          boolean doiTruCoc, String phuongThucCoc, String tenPhuThu, BigDecimal tienPhuThu) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("hanThanhToan", hanThanhToan);
        req.put("doiTruTienCoc", doiTruCoc);
        req.put("phuongThucCoc", phuongThucCoc);
        if (tenPhuThu != null && !tenPhuThu.isBlank() && tienPhuThu != null && tienPhuThu.compareTo(BigDecimal.ZERO) > 0) {
            req.put("phuThu", List.of(Map.of("tenKhoan", tenPhuThu, "soLuong", 1, "donGia", tienPhuThu)));
        }
        return send("POST", "/api/hoa-don/tu-dat-san/" + maDatSan, session, req, new TypeReference<>() {});
    }

    @Override
    public List<ThanhToan> listThanhToan(AuthSession session) {
        List<HoaDon> invoices = listHoaDon(session);
        List<ThanhToan> out = new ArrayList<>();
        for (HoaDon h : invoices) {
            HoaDon detail = getHoaDonDetail(session, h.maHoaDon);
            if (detail.thanhToan != null) out.addAll(detail.thanhToan);
        }
        return out;
    }

    @Override public ThanhToan recordPayment(AuthSession session, Integer maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) {
        return send("POST", "/api/hoa-don/" + maHoaDon + "/thanh-toan", session, Map.of("soTien", soTien, "phuongThuc", phuongThuc, "ghiChu", ghiChu == null ? "" : ghiChu), new TypeReference<>() {});
    }

    @Override public List<BaoTriSan> listBaoTri(AuthSession session) {
        return send("GET", "/api/bao-tri", session, null, new TypeReference<>() {});
    }

    @Override public BaoTriSan createBaoTri(AuthSession session, BaoTriSan item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maSan", item.maSan); req.put("maDungCu", item.maDungCu);
        req.put("tieuDe", item.tieuDe); req.put("moTa", item.moTa); req.put("mucUuTien", item.mucUuTien);
        return send("POST", "/api/bao-tri", session, req, new TypeReference<>() {});
    }

    @Override public BaoTriSan processBaoTri(AuthSession session, Integer id, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("maNguoiXuLy", maNguoiXuLy); req.put("trangThai", trangThai); req.put("chiPhi", chiPhi);
        return send("PATCH", "/api/bao-tri/" + id + "/xu-ly", session, req, new TypeReference<>() {});
    }

    @Override public List<ThongBao> listThongBao(AuthSession session, String ngay) {
        String p = (ngay == null || ngay.isBlank()) ? "/api/thong-bao/hieu-luc" : "/api/thong-bao/hieu-luc?ngay=" + enc(ngay);
        return send("GET", p, session, null, new TypeReference<>() {});
    }

    @Override public ThongBao createThongBao(AuthSession session, ThongBao item) {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("tieuDe", item.tieuDe); req.put("noiDung", item.noiDung);
        req.put("doiTuong", item.doiTuong); req.put("maCum", item.maCum); req.put("maKhachHang", item.maKhachHang);
        req.put("ngayBatDau", item.ngayBatDau); req.put("ngayKetThuc", item.ngayKetThuc); req.put("trangThai", item.trangThai);
        return send("POST", "/api/thong-bao", session, req, new TypeReference<>() {});
    }

    @Override public Map<String, Object> loadDashboardRaw(AuthSession session, int nam, int thang) {
        return send("GET", "/api/bao-cao/dashboard?nam=" + nam + "&thang=" + thang, session, null, new TypeReference<>() {});
    }
}
