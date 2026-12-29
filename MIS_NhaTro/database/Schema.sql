-- ============================================================
-- HỆ THỐNG MIS: QUẢN LÝ NHÀ TRỌ & DỊCH VỤ CƯ DÂN (SQL SERVER)
-- 14 THỰC THỂ CHUẨN HÓA + RÀNG BUỘC TOÀN VẸN + CHỈ MỤC + DỮ LIỆU MẪU
-- ============================================================

-- 1. VaiTro
CREATE TABLE VaiTro (
    MaVaiTro    INT IDENTITY(1,1) PRIMARY KEY,
    TenVaiTro   VARCHAR(20)   NOT NULL UNIQUE CHECK (TenVaiTro IN ('Admin','QuanLy','CuDan')),
    MoTa        NVARCHAR(255) NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    NgayCapNhat DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 2. NguoiDung
CREATE TABLE NguoiDung (
    MaNguoiDung INT IDENTITY(1,1) PRIMARY KEY,
    MaVaiTro    INT           NOT NULL REFERENCES VaiTro(MaVaiTro),
    TenDangNhap VARCHAR(50)   NOT NULL UNIQUE,
    MatKhauHash VARCHAR(100)  NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    Email       VARCHAR(254)  NULL,
    SoDienThoai VARCHAR(15)   NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 3. KhuTro
CREATE TABLE KhuTro (
    MaKhu       INT IDENTITY(1,1) PRIMARY KEY,
    TenKhu      NVARCHAR(100) NOT NULL UNIQUE,
    DiaChi      NVARCHAR(250) NOT NULL,
    MaQuanLy    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    SoDienThoai VARCHAR(15)   NULL,
    TrangThai   BIT           NOT NULL DEFAULT 1,
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);

-- 4. Phong
CREATE TABLE Phong (
    MaPhong     INT IDENTITY(1,1) PRIMARY KEY,
    MaKhu       INT           NOT NULL REFERENCES KhuTro(MaKhu),
    SoPhong     VARCHAR(20)   NOT NULL,
    DienTich    DECIMAL(6,2)  NOT NULL CHECK (DienTich > 0),
    GiaPhong    DECIMAL(18,0) NOT NULL CHECK (GiaPhong >= 0),
    SucChua     SMALLINT      NOT NULL CHECK (SucChua > 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'SanSang' CHECK (TrangThai IN ('SanSang','BaoTri','Ngung')),
    MoTa        NVARCHAR(255) NULL,
    CONSTRAINT UQ_Phong_Khu_SoPhong UNIQUE (MaKhu, SoPhong)
);

-- 5. CuDan
CREATE TABLE CuDan (
    MaCuDan         INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDung     INT           NULL REFERENCES NguoiDung(MaNguoiDung),
    HoTen           NVARCHAR(100) NOT NULL,
    CCCD            VARCHAR(12)   NOT NULL UNIQUE,
    NgaySinh        DATE          NOT NULL,
    GioiTinh        NVARCHAR(10)  NOT NULL CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác')),
    SoDienThoai     VARCHAR(15)   NOT NULL,
    DiaChiThuongTru NVARCHAR(250) NULL,
    TrangThai       BIT           NOT NULL DEFAULT 1,
    NgayTao         DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);
CREATE UNIQUE INDEX UQ_CuDan_MaNguoiDung ON CuDan(MaNguoiDung) WHERE MaNguoiDung IS NOT NULL;

-- 6. HopDongThue
CREATE TABLE HopDongThue (
    MaHopDong   INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT           NOT NULL REFERENCES Phong(MaPhong),
    MaCuDan     INT           NOT NULL REFERENCES CuDan(MaCuDan),
    SoHopDong   VARCHAR(30)   NOT NULL UNIQUE,
    NgayLap     DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    NgayBatDau  DATE          NOT NULL,
    NgayKetThuc DATE          NOT NULL,
    GiaThue     DECIMAL(18,0) NOT NULL CHECK (GiaThue >= 0),
    TienCoc     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TienCoc >= 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'HieuLuc' CHECK (TrangThai IN ('HieuLuc','ThanhLy','Huy')),
    NgayThanhLy DATE          NULL,
    GhiChu      NVARCHAR(255) NULL,
    CONSTRAINT CK_HopDong_Ngay CHECK (NgayKetThuc >= NgayBatDau)
);

-- 7. DichVu
CREATE TABLE DichVu (
    MaDichVu    INT IDENTITY(1,1) PRIMARY KEY,
    TenDichVu   NVARCHAR(100) NOT NULL UNIQUE,
    LoaiDichVu  VARCHAR(15)   NOT NULL CHECK (LoaiDichVu IN ('Dien','Nuoc','CoDinh')),
    DonViTinh   NVARCHAR(20)  NOT NULL,
    DonGia      DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    TrangThai   BIT           NOT NULL DEFAULT 1,
    MoTa        NVARCHAR(255) NULL
);

-- 8. DangKyDichVu
CREATE TABLE DangKyDichVu (
    MaDangKy     INT IDENTITY(1,1) PRIMARY KEY,
    MaHopDong    INT           NOT NULL REFERENCES HopDongThue(MaHopDong),
    MaDichVu     INT           NOT NULL REFERENCES DichVu(MaDichVu),
    NgayBatDau   DATE          NOT NULL,
    NgayKetThuc  DATE          NULL,
    DonGiaApDung DECIMAL(18,0) NOT NULL CHECK (DonGiaApDung >= 0),
    SoLuong      INT           NOT NULL DEFAULT 1 CHECK (SoLuong > 0),
    TrangThai    VARCHAR(15)   NOT NULL DEFAULT 'HoatDong' CHECK (TrangThai IN ('HoatDong','Huy')),
    CONSTRAINT UQ_DangKyDichVu UNIQUE (MaHopDong, MaDichVu, NgayBatDau),
    CONSTRAINT CK_DangKy_Ngay CHECK (NgayKetThuc IS NULL OR NgayKetThuc >= NgayBatDau)
);

-- 9. ChiSoDienNuoc
CREATE TABLE ChiSoDienNuoc (
    MaChiSo     INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT          NOT NULL REFERENCES Phong(MaPhong),
    Thang       TINYINT      NOT NULL CHECK (Thang BETWEEN 1 AND 12),
    Nam         SMALLINT     NOT NULL CHECK (Nam BETWEEN 2000 AND 2099),
    DienCu      INT          NOT NULL CHECK (DienCu >= 0),
    DienMoi     INT          NOT NULL,
    NuocCu      INT          NOT NULL CHECK (NuocCu >= 0),
    NuocMoi     INT          NOT NULL,
    NgayGhi     DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    MaNguoiGhi  INT          NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    CONSTRAINT UQ_ChiSo_Phong_Ky UNIQUE (MaPhong, Thang, Nam),
    CONSTRAINT CK_ChiSo_Dien CHECK (DienMoi >= DienCu),
    CONSTRAINT CK_ChiSo_Nuoc CHECK (NuocMoi >= NuocCu)
);

-- 10. HoaDon
CREATE TABLE HoaDon (
    MaHoaDon     INT IDENTITY(1,1) PRIMARY KEY,
    MaHopDong    INT           NOT NULL REFERENCES HopDongThue(MaHopDong),
    Thang        TINYINT       NOT NULL CHECK (Thang BETWEEN 1 AND 12),
    Nam          SMALLINT      NOT NULL CHECK (Nam BETWEEN 2000 AND 2099),
    NgayLap      DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    HanThanhToan DATE          NOT NULL,
    TongTien     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai    VARCHAR(20)   NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaPhatHanh')),
    MaNguoiLap   INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    CONSTRAINT UQ_HoaDon_HD_Ky UNIQUE (MaHopDong, Thang, Nam),
    CONSTRAINT CK_HoaDon_Han CHECK (HanThanhToan >= NgayLap)
);

-- 11. ChiTietHoaDon
CREATE TABLE ChiTietHoaDon (
    MaChiTiet   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon    INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaDangKy    INT           NULL REFERENCES DangKyDichVu(MaDangKy),
    MaChiSo     INT           NULL REFERENCES ChiSoDienNuoc(MaChiSo),
    LoaiKhoan   VARCHAR(15)   NOT NULL CHECK (LoaiKhoan IN ('TienPhong','Dien','Nuoc','DichVu')),
    TenKhoan    NVARCHAR(100) NOT NULL,
    SoLuong     DECIMAL(12,2) NOT NULL CHECK (SoLuong >= 0),
    DonGia      DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    ThanhTien   AS CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0)) PERSISTED
);

-- 12. ThanhToan
CREATE TABLE ThanhToan (
    MaThanhToan   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon      INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaNguoiThu    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaBienLai     VARCHAR(40)   NOT NULL UNIQUE,
    SoTien        DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
    PhuongThuc    VARCHAR(20)   NOT NULL CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan')),
    NgayThanhToan DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu        NVARCHAR(255) NULL
);

-- 13. SuCoBaoTri
CREATE TABLE SuCoBaoTri (
    MaSuCo      INT IDENTITY(1,1) PRIMARY KEY,
    MaPhong     INT            NOT NULL REFERENCES Phong(MaPhong),
    MaCuDan     INT            NULL REFERENCES CuDan(MaCuDan),
    MaNguoiXuLy INT            NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    MoTa        NVARCHAR(1000) NOT NULL,
    MucUuTien   TINYINT        NOT NULL DEFAULT 2 CHECK (MucUuTien BETWEEN 1 AND 3),
    TrangThai   VARCHAR(20)    NOT NULL DEFAULT 'Moi' CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy')),
    NgayBao     DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    NgayHoanTat DATETIME2(0)   NULL,
    ChiPhi      DECIMAL(18,0)  NOT NULL DEFAULT 0 CHECK (ChiPhi >= 0)
);

-- 14. ThongBao
CREATE TABLE ThongBao (
    MaThongBao  INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDang INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    NoiDung     NVARCHAR(2000) NOT NULL,
    DoiTuong    VARCHAR(15)    NOT NULL CHECK (DoiTuong IN ('TatCa','KhuTro','Phong')),
    MaKhu       INT            NULL REFERENCES KhuTro(MaKhu),
    MaPhong     INT            NULL REFERENCES Phong(MaPhong),
    NgayBatDau  DATE           NOT NULL,
    NgayKetThuc DATE           NOT NULL,
    TrangThai   VARCHAR(15)    NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaDang','Huy')),
    CONSTRAINT CK_ThongBao_Ngay CHECK (NgayKetThuc >= NgayBatDau),
    CONSTRAINT CK_ThongBao_PhamVi CHECK (
        (DoiTuong = 'TatCa'  AND MaKhu IS NULL     AND MaPhong IS NULL) OR
        (DoiTuong = 'KhuTro' AND MaKhu IS NOT NULL AND MaPhong IS NULL) OR
        (DoiTuong = 'Phong'  AND MaKhu IS NULL     AND MaPhong IS NOT NULL)
    )
);

-- ============================================================
-- CHI MUC TOI UU TRUY VAN
-- ============================================================
CREATE INDEX IX_Phong_Khu_TrangThai ON Phong(MaKhu, TrangThai);
CREATE INDEX IX_HopDong_Phong_TrangThai ON HopDongThue(MaPhong, TrangThai, NgayKetThuc);
CREATE INDEX IX_HoaDon_Ky_TrangThai ON HoaDon(Nam, Thang, TrangThai);
CREATE INDEX IX_ThanhToan_Ngay ON ThanhToan(NgayThanhToan, MaHoaDon);
CREATE INDEX IX_SuCo_TrangThai_UuTien ON SuCoBaoTri(TrangThai, MucUuTien DESC, NgayBao ASC);
CREATE INDEX IX_ThongBao_HieuLuc ON ThongBao(TrangThai, NgayBatDau, NgayKetThuc);

-- ============================================================
-- DU LIEU MAU CHO 14 BANG
-- ============================================================
-- 1. VaiTro
INSERT INTO VaiTro (TenVaiTro, MoTa) VALUES
('Admin',  N'Quản trị toàn hệ thống'),
('QuanLy', N'Quản lý khu trọ được phân công'),
('CuDan',  N'Cư dân tra cứu hóa đơn và báo sự cố');

-- 2. NguoiDung (DataInitializer trong Java Spring Boot sẽ chuẩn hóa BCrypt khi khởi chạy)
INSERT INTO NguoiDung (MaVaiTro, TenDangNhap, MatKhauHash, HoTen, Email, SoDienThoai) VALUES
(1, 'admin',    '$2a$10$demoHashAdmin0000000000000000000000000000000', N'Huỳnh Thị Thùy Trang', 'trang@nhatro.vn', '0901000001'),
(2, 'ql_khua',  '$2a$10$demoHashQLA000000000000000000000000000000000', N'Lê Thị Tuyết Nhi',    'nhi@nhatro.vn',   '0901000002'),
(2, 'ql_khub',  '$2a$10$demoHashQLB000000000000000000000000000000000', N'Bùi Tấn Phát',         'phat@nhatro.vn',  '0901000003'),
(3, 'cd_an',    '$2a$10$demoHashCD1000000000000000000000000000000000', N'Nguyễn Văn An',        'an@gmail.com',    '0912000001'),
(3, 'cd_binh',  '$2a$10$demoHashCD2000000000000000000000000000000000', N'Trần Thị Bình',        'binh@gmail.com',  '0912000002');

-- 3. KhuTro
INSERT INTO KhuTro (TenKhu, DiaChi, MaQuanLy, SoDienThoai) VALUES
(N'Khu A – Thủ Đức',   N'12 Võ Văn Ngân, TP. Thủ Đức, TP.HCM', 2, '0283800001'),
(N'Khu B – Bình Thạnh', N'45 Điện Biên Phủ, Bình Thạnh, TP.HCM', 3, '0283800002');

-- 4. Phong
INSERT INTO Phong (MaKhu, SoPhong, DienTich, GiaPhong, SucChua, TrangThai, MoTa) VALUES
(1, 'P101', 25.00, 2500000, 2, 'SanSang', N'Có gác lửng, máy lạnh'),
(1, 'P102', 30.00, 3000000, 3, 'SanSang', N'Ban công thoáng, máy nước nóng'),
(2, 'P201', 22.00, 2800000, 2, 'SanSang', N'Gần mặt tiền, nội thất cơ bản'),
(2, 'P202', 28.00, 3200000, 3, 'BaoTri',  N'Đang sửa hệ thống ống nước');

-- 5. CuDan
INSERT INTO CuDan (MaNguoiDung, HoTen, CCCD, NgaySinh, GioiTinh, SoDienThoai, DiaChiThuongTru) VALUES
(4,    N'Nguyễn Văn An', '079099001122', '1999-05-14', N'Nam', '0912000001', N'TP. Biên Hòa, Đồng Nai'),
(5,    N'Trần Thị Bình', '079198003344', '1998-11-20', N'Nữ',  '0912000002', N'TP. Mỹ Tho, Tiền Giang'),
(NULL, N'Lê Minh Cường', '079095005566', '1995-03-08', N'Nam', '0912000003', N'Quận Hải Châu, Đà Nẵng');

-- 6. HopDongThue
INSERT INTO HopDongThue (MaPhong, MaCuDan, SoHopDong, NgayLap, NgayBatDau, NgayKetThuc, GiaThue, TienCoc, TrangThai) VALUES
(2, 1, 'HD-2026-001', '2026-06-25', '2026-07-01', '2027-06-30', 3000000, 3000000, 'HieuLuc'),
(3, 2, 'HD-2026-002', '2026-01-10', '2026-01-15', '2027-01-15', 2800000, 2800000, 'HieuLuc');

-- 7. DichVu
INSERT INTO DichVu (TenDichVu, LoaiDichVu, DonViTinh, DonGia, MoTa) VALUES
(N'Điện sinh hoạt', 'Dien',   N'kWh',   3500,   N'Tính theo công tơ phòng'),
(N'Nước máy',       'Nuoc',   N'm³',    11000,  N'Tính theo đồng hồ nước phòng'),
(N'Internet Wi-Fi', 'CoDinh', N'Tháng', 150000, N'Cáp quang tốc độ cao'),
(N'Gửi xe máy',     'CoDinh', N'Xe',    100000, N'Giữ xe có thẻ từ');

-- 8. DangKyDichVu
INSERT INTO DangKyDichVu (MaHopDong, MaDichVu, NgayBatDau, NgayKetThuc, DonGiaApDung, SoLuong, TrangThai) VALUES
(1, 1, '2026-07-01', NULL, 3500,   1, 'HoatDong'),
(1, 2, '2026-07-01', NULL, 11000,  1, 'HoatDong'),
(1, 3, '2026-07-01', NULL, 150000, 1, 'HoatDong'),
(2, 1, '2026-01-15', NULL, 3500,   1, 'HoatDong'),
(2, 2, '2026-01-15', NULL, 11000,  1, 'HoatDong'),
(2, 4, '2026-01-15', NULL, 100000, 2, 'HoatDong');

-- 9. ChiSoDienNuoc (Tháng 12/2026)
INSERT INTO ChiSoDienNuoc (MaPhong, Thang, Nam, DienCu, DienMoi, NuocCu, NuocMoi, MaNguoiGhi) VALUES
(2, 12, 2026, 1200, 1260, 100, 107, 2),
(3, 12, 2026, 800,  850,  70,  75,  3);

-- 10. HoaDon (Tháng 12/2026)
INSERT INTO HoaDon (MaHopDong, Thang, Nam, NgayLap, HanThanhToan, TongTien, TrangThai, MaNguoiLap) VALUES
(1, 12, 2026, '2026-12-05', '2026-12-15', 3437000, 'DaPhatHanh', 2),
(2, 12, 2026, '2026-12-05', '2026-12-15', 3230000, 'DaPhatHanh', 3);

-- 11. ChiTietHoaDon
INSERT INTO ChiTietHoaDon (MaHoaDon, MaDangKy, MaChiSo, LoaiKhoan, TenKhoan, SoLuong, DonGia) VALUES
(1, NULL, NULL, 'TienPhong', N'Tiền phòng P102 (12/2026)', 1,  3000000),
(1, 1,    1,    'Dien',      N'Điện sinh hoạt (60 kWh)',    60, 3500),
(1, 2,    1,    'Nuoc',      N'Nước máy (7 m³)',            7,  11000),
(1, 3,    NULL, 'DichVu',    N'Internet Wi-Fi',             1,  150000),
(2, NULL, NULL, 'TienPhong', N'Tiền phòng P201 (12/2026)', 1,  2800000),
(2, 4,    2,    'Dien',      N'Điện sinh hoạt (50 kWh)',    50, 3500),
(2, 5,    2,    'Nuoc',      N'Nước máy (5 m³)',            5,  11000),
(2, 6,    NULL, 'DichVu',    N'Gửi xe máy (2 xe)',          2,  100000);

-- 12. ThanhToan
INSERT INTO ThanhToan (MaHoaDon, MaNguoiThu, MaBienLai, SoTien, PhuongThuc, NgayThanhToan, GhiChu) VALUES
(1, 2, 'BL-202612-001', 2000000, 'TienMat',     '2026-12-10 09:30:00', N'Thu đợt 1'),
(2, 3, 'BL-202612-002', 3230000, 'ChuyenKhoan', '2026-12-08 14:15:00', N'VCB FT26342001');

-- 13. SuCoBaoTri
INSERT INTO SuCoBaoTri (MaPhong, MaCuDan, MaNguoiXuLy, TieuDe, MoTa, MucUuTien, TrangThai, NgayHoanTat, ChiPhi) VALUES
(2, 1,    2, N'Rò rỉ vòi nước bồn rửa', N'Nước nhỏ giọt liên tục ở khớp nối', 3, 'DangXuLy', NULL, 0),
(4, NULL, 3, N'Thay đường ống cấp nước', N'Bảo trì định kỳ phòng P202',       2, 'HoanTat', '2026-12-20 16:00:00', 450000);

-- 14. ThongBao
INSERT INTO ThongBao (MaNguoiDang, TieuDe, NoiDung, DoiTuong, MaKhu, MaPhong, NgayBatDau, NgayKetThuc, TrangThai) VALUES
(1, N'Lịch nghỉ Tết Dương lịch 2027', N'BQL thông báo lịch trực bảo vệ dịp lễ.', 'TatCa',  NULL, NULL, '2026-12-28', '2027-01-03', 'DaDang'),
(2, N'Tổng vệ sinh hành lang Khu A',  N'Đề nghị cư dân dọn gọn giày dép trước 8h.', 'KhuTro', 1,    NULL, '2026-12-29', '2026-12-31', 'DaDang');
GO
