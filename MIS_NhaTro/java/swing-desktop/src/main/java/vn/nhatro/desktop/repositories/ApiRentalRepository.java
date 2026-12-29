package vn.nhatro.desktop.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import vn.nhatro.desktop.config.AppConfig;
import vn.nhatro.desktop.models.RentalModels.*;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository kết nối trực tiếp Spring Boot REST API (cổng 8081) + SQL Server với JWT Bearer Token.
 */
public class ApiRentalRepository extends AbstractJsonRepository<Object> implements IRentalDataRepository {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private String jwtToken;

    private String base() {
        return AppConfig.getInstance().getApiBaseUrl().replaceAll("/+$", "");
    }

    private <R> R send(String method, String path, Object body, TypeReference<R> type) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base() + path)).timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (jwtToken != null && !jwtToken.isBlank()) b.header("Authorization", "Bearer " + jwtToken);
        if (body != null) {
            b.header("Content-Type", "application/json");
            b.method(method, HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
        } else {
            b.method(method, HttpRequest.BodyPublishers.noBody());
        }
        HttpResponse<String> res = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            String msg = res.body();
            try {
                JsonNode err = mapper.readTree(msg);
                if (err.has("message")) msg = err.get("message").asText();
            } catch (Exception ignored) {}
            throw new IllegalStateException("HTTP " + res.statusCode() + ": " + msg);
        }
        if (type == null || res.body() == null || res.body().isBlank()) return null;
        return mapper.readValue(res.body(), type);
    }

    @Override
    public AuthSession login(String username, String password) throws Exception {
        AuthSession s = send("POST", "/api/auth/login", Map.of("tenDangNhap", username, "matKhau", password), new TypeReference<>() {});
        this.jwtToken = s.token;
        return s;
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) throws Exception {
        send("POST", "/api/auth/change-password", Map.of("matKhauCu", oldPassword, "matKhauMoi", newPassword), null);
    }

    @Override
    public boolean testHealth() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(base() + "/api/health")).timeout(Duration.ofSeconds(3)).GET().build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            return res.statusCode() >= 200 && res.statusCode() < 300;
        } catch (Exception e) {
            return false;
        }
    }

    @Override public List<VaiTro> listRoles() throws Exception { return send("GET", "/api/roles", null, new TypeReference<>() {}); }
    @Override public List<NguoiDung> listUsers() throws Exception { return send("GET", "/api/users", null, new TypeReference<>() {}); }
    @Override public List<NguoiDung> listManagers() throws Exception { return send("GET", "/api/users/managers", null, new TypeReference<>() {}); }
    @Override public NguoiDung createUser(String vaiTro, String username, String password, String hoTen, String email, String sdt) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("vaiTro", vaiTro); m.put("tenDangNhap", username); m.put("matKhau", password);
        m.put("hoTen", hoTen); m.put("email", email); m.put("soDienThoai", sdt);
        return send("POST", "/api/users", m, new TypeReference<>() {});
    }
    @Override public NguoiDung toggleUserStatus(int maNguoiDung, boolean active) throws Exception {
        return send("PATCH", "/api/users/" + maNguoiDung + "/status?active=" + active, null, new TypeReference<>() {});
    }

    @Override public List<KhuTro> listKhuTro() throws Exception { return send("GET", "/api/khu-tro", null, new TypeReference<>() {}); }
    @Override public KhuTro saveKhuTro(Integer maKhu, String tenKhu, String diaChi, int maQuanLy, String sdt, boolean trangThai) throws Exception {
        Map<String, Object> m = Map.of("tenKhu", tenKhu, "diaChi", diaChi, "maQuanLy", maQuanLy, "soDienThoai", sdt == null ? "" : sdt, "trangThai", trangThai);
        return maKhu == null ? send("POST", "/api/khu-tro", m, new TypeReference<>() {}) : send("PUT", "/api/khu-tro/" + maKhu, m, new TypeReference<>() {});
    }
    @Override public void deleteKhuTro(int maKhu) throws Exception { send("DELETE", "/api/khu-tro/" + maKhu, null, null); }

    @Override public List<Phong> listPhong(Integer maKhu) throws Exception {
        String p = maKhu == null ? "/api/phong" : "/api/phong?maKhu=" + maKhu;
        return send("GET", p, null, new TypeReference<>() {});
    }
    @Override public List<Phong> findAvailableRooms(Integer maKhu, String tuNgay, String denNgay) throws Exception {
        StringBuilder sb = new StringBuilder("/api/phong/trong?");
        if (maKhu != null) sb.append("maKhu=").append(maKhu).append("&");
        if (tuNgay != null) sb.append("tuNgay=").append(tuNgay).append("&");
        if (denNgay != null) sb.append("denNgay=").append(denNgay);
        return send("GET", sb.toString(), null, new TypeReference<>() {});
    }
    @Override public Phong savePhong(Integer maPhong, int maKhu, String soPhong, BigDecimal dienTich, BigDecimal giaPhong, short sucChua, String trangThai, String moTa) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maKhu", maKhu); m.put("soPhong", soPhong); m.put("dienTich", dienTich);
        m.put("giaPhong", giaPhong); m.put("sucChua", sucChua); m.put("trangThai", trangThai); m.put("moTa", moTa);
        return maPhong == null ? send("POST", "/api/phong", m, new TypeReference<>() {}) : send("PUT", "/api/phong/" + maPhong, m, new TypeReference<>() {});
    }
    @Override public void deletePhong(int maPhong) throws Exception { send("DELETE", "/api/phong/" + maPhong, null, null); }

    @Override public List<CuDan> listCuDan(String keyword) throws Exception {
        String p = (keyword == null || keyword.isBlank()) ? "/api/cu-dan" : "/api/cu-dan?keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        return send("GET", p, null, new TypeReference<>() {});
    }
    @Override public CuDan saveCuDan(Integer maCuDan, String hoTen, String cccd, String ngaySinh, String gioiTinh, String sdt, String diaChi, Integer maNguoiDung, boolean trangThai) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("hoTen", hoTen); m.put("cccd", cccd); m.put("ngaySinh", ngaySinh); m.put("gioiTinh", gioiTinh);
        m.put("soDienThoai", sdt); m.put("diaChiThuongTru", diaChi); m.put("maNguoiDung", maNguoiDung); m.put("trangThai", trangThai);
        return maCuDan == null ? send("POST", "/api/cu-dan", m, new TypeReference<>() {}) : send("PUT", "/api/cu-dan/" + maCuDan, m, new TypeReference<>() {});
    }
    @Override public void deleteCuDan(int maCuDan) throws Exception { send("DELETE", "/api/cu-dan/" + maCuDan, null, null); }

    @Override public List<HopDongThue> listHopDong() throws Exception { return send("GET", "/api/hop-dong", null, new TypeReference<>() {}); }
    @Override public HopDongThue createHopDong(int maPhong, int maCuDan, String soHopDong, String ngayBd, String ngayKt, BigDecimal giaThue, BigDecimal tienCoc, String ghiChu) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maPhong", maPhong); m.put("maCuDan", maCuDan); m.put("soHopDong", soHopDong);
        m.put("ngayBatDau", ngayBd); m.put("ngayKetThuc", ngayKt); m.put("giaThue", giaThue);
        m.put("tienCoc", tienCoc); m.put("ghiChu", ghiChu);
        return send("POST", "/api/hop-dong", m, new TypeReference<>() {});
    }
    @Override public HopDongThue giaHanHopDong(int maHopDong, String ngayKtMoi, BigDecimal giaThueMoi, String ghiChu) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("ngayKetThucMoi", ngayKtMoi); m.put("giaThueMoi", giaThueMoi); m.put("ghiChu", ghiChu);
        return send("PATCH", "/api/hop-dong/" + maHopDong + "/gia-han", m, new TypeReference<>() {});
    }
    @Override public HopDongThue thanhLyHopDong(int maHopDong, String ngayThanhLy, String ghiChu) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("ngayThanhLy", ngayThanhLy); m.put("ghiChu", ghiChu);
        return send("PATCH", "/api/hop-dong/" + maHopDong + "/thanh-ly", m, new TypeReference<>() {});
    }

    @Override public List<DichVu> listDichVu() throws Exception { return send("GET", "/api/dich-vu", null, new TypeReference<>() {}); }
    @Override public DichVu saveDichVu(Integer maDichVu, String ten, String loai, String dvt, BigDecimal donGia, boolean trangThai, String moTa) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("tenDichVu", ten); m.put("loaiDichVu", loai); m.put("donViTinh", dvt);
        m.put("donGia", donGia); m.put("trangThai", trangThai); m.put("moTa", moTa);
        return maDichVu == null ? send("POST", "/api/dich-vu", m, new TypeReference<>() {}) : send("PUT", "/api/dich-vu/" + maDichVu, m, new TypeReference<>() {});
    }
    @Override public List<DangKyDichVu> listDangKyDichVu(int maHopDong) throws Exception {
        return send("GET", "/api/dang-ky-dich-vu?maHopDong=" + maHopDong, null, new TypeReference<>() {});
    }
    @Override public DangKyDichVu registerService(int maHopDong, int maDichVu, String ngayBd, BigDecimal donGia, int soLuong) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maHopDong", maHopDong); m.put("maDichVu", maDichVu); m.put("ngayBatDau", ngayBd);
        m.put("donGiaApDung", donGia); m.put("soLuong", soLuong);
        return send("POST", "/api/dang-ky-dich-vu", m, new TypeReference<>() {});
    }
    @Override public DangKyDichVu cancelRegisteredService(int maDangKy) throws Exception {
        return send("PATCH", "/api/dang-ky-dich-vu/" + maDangKy + "/huy", null, new TypeReference<>() {});
    }

    @Override public List<ChiSoDienNuoc> listChiSo(int thang, int nam) throws Exception {
        return send("GET", "/api/chi-so?thang=" + thang + "&nam=" + nam, null, new TypeReference<>() {});
    }
    @Override public List<ChiSoDienNuoc> recordBatchChiSo(List<ChiSoDienNuoc> items) throws Exception {
        return send("POST", "/api/chi-so/batch", items, new TypeReference<>() {});
    }

    @Override public List<HoaDon> listHoaDon() throws Exception { return send("GET", "/api/hoa-don", null, new TypeReference<>() {}); }
    @Override public HoaDon getHoaDonById(int maHoaDon) throws Exception { return send("GET", "/api/hoa-don/" + maHoaDon, null, new TypeReference<>() {}); }
    @Override public BatchInvoiceResult generateBatchInvoices(Integer maKhu, int thang, int nam, String hanThanhToan) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maKhu", maKhu); m.put("thang", thang); m.put("nam", nam); m.put("hanThanhToan", hanThanhToan);
        return send("POST", "/api/hoa-don/generate-batch", m, new TypeReference<>() {});
    }
    @Override public HoaDon phatHanhHoaDon(int maHoaDon) throws Exception {
        return send("PATCH", "/api/hoa-don/" + maHoaDon + "/phat-hanh", null, new TypeReference<>() {});
    }

    @Override public List<ThanhToan> listThanhToan() throws Exception { return send("GET", "/api/thanh-toan", null, new TypeReference<>() {}); }
    @Override public ThanhToan recordPayment(int maHoaDon, BigDecimal soTien, String phuongThuc, String ghiChu) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("soTien", soTien); m.put("phuongThuc", phuongThuc); m.put("ghiChu", ghiChu);
        return send("POST", "/api/hoa-don/" + maHoaDon + "/thanh-toan", m, new TypeReference<>() {});
    }

    @Override public List<SuCoBaoTri> listSuCo() throws Exception { return send("GET", "/api/su-co", null, new TypeReference<>() {}); }
    @Override public SuCoBaoTri createSuCo(int maPhong, Integer maCuDan, String tieuDe, String moTa, int mucUuTien) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maPhong", maPhong); m.put("maCuDan", maCuDan); m.put("tieuDe", tieuDe); m.put("moTa", moTa);
        m.put("mucUuTien", mucUuTien == 3 ? "KhanCap" : (mucUuTien == 2 ? "Cao" : "BinhThuong"));
        return send("POST", "/api/su-co", m, new TypeReference<>() {});
    }
    @Override public SuCoBaoTri processSuCo(int maSuCo, Integer maNguoiXuLy, String trangThai, BigDecimal chiPhi) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("maNguoiXuLy", maNguoiXuLy); m.put("trangThai", trangThai); m.put("chiPhi", chiPhi);
        return send("PATCH", "/api/su-co/" + maSuCo + "/xu-ly", m, new TypeReference<>() {});
    }

    @Override public List<ThongBao> listThongBao(String ngay) throws Exception {
        String p = ngay == null ? "/api/thong-bao/hieu-luc" : "/api/thong-bao/hieu-luc?ngay=" + ngay;
        return send("GET", p, null, new TypeReference<>() {});
    }
    @Override public ThongBao createThongBao(String tieuDe, String noiDung, String doiTuong, Integer maKhu, Integer maPhong, String ngayBd, String ngayKt) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("tieuDe", tieuDe); m.put("noiDung", noiDung); m.put("doiTuong", doiTuong);
        m.put("maKhu", maKhu); m.put("maPhong", maPhong); m.put("ngayBatDau", ngayBd); m.put("ngayKetThuc", ngayKt);
        m.put("trangThai", "DaDang");
        return send("POST", "/api/thong-bao", m, new TypeReference<>() {});
    }
}
