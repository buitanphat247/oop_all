-- ============================================================
-- HỆ THỐNG MIS: CỤM SÂN THỂ THAO & CHO THUÊ DỤNG CỤ (SQL SERVER)
-- 14 THỰC THỂ CHUẨN HÓA + RÀNG BUỘC TOÀN VẸN + CHỈ MỤC + DỮ LIỆU MẪU
-- ============================================================

-- 1. VaiTro
CREATE TABLE VaiTro (
    MaVaiTro    INT IDENTITY(1,1) PRIMARY KEY,
    TenVaiTro   VARCHAR(20)   NOT NULL UNIQUE CHECK (TenVaiTro IN ('Admin','QuanLy','KhachHang')),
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

-- 3. CumSan
CREATE TABLE CumSan (
    MaCum       INT IDENTITY(1,1) PRIMARY KEY,
    TenCum      NVARCHAR(100) NOT NULL UNIQUE,
    DiaChi      NVARCHAR(250) NOT NULL,
    MaQuanLy    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    SoDienThoai VARCHAR(15)   NULL,
    GioMoCua    TIME(0)       NOT NULL DEFAULT '05:00:00',
    GioDongCua  TIME(0)       NOT NULL DEFAULT '23:00:00',
    TrangThai   BIT           NOT NULL DEFAULT 1,
    CONSTRAINT CK_CumSan_Gio CHECK (GioDongCua > GioMoCua)
);

-- 4. SanTheThao
CREATE TABLE SanTheThao (
    MaSan     INT IDENTITY(1,1) PRIMARY KEY,
    MaCum     INT           NOT NULL REFERENCES CumSan(MaCum),
    MaSoSan   VARCHAR(20)   NOT NULL,
    LoaiSan   VARCHAR(20)   NOT NULL CHECK (LoaiSan IN ('CauLong','Pickleball')),
    GiaCoBan  DECIMAL(18,0) NOT NULL CHECK (GiaCoBan >= 0),
    TrangThai VARCHAR(20)   NOT NULL DEFAULT 'SanSang' CHECK (TrangThai IN ('SanSang','BaoTri','Ngung')),
    MoTa      NVARCHAR(255) NULL,
    CONSTRAINT UQ_San_Cum_MaSo UNIQUE (MaCum, MaSoSan)
);

-- 5. KhachHang
CREATE TABLE KhachHang (
    MaKhachHang   INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDung   INT           NULL REFERENCES NguoiDung(MaNguoiDung),
    HoTen         NVARCHAR(100) NOT NULL,
    SoDienThoai   VARCHAR(15)   NOT NULL UNIQUE,
    CCCD          VARCHAR(12)   NULL,
    GioiTinh      NVARCHAR(10)  NOT NULL DEFAULT N'Nam' CHECK (GioiTinh IN (N'Nam',N'Nữ',N'Khác')),
    HangThanhVien VARCHAR(15)   NOT NULL DEFAULT 'Thuong' CHECK (HangThanhVien IN ('Thuong','VIP')),
    TrangThai     BIT           NOT NULL DEFAULT 1,
    NgayTao       DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME()
);
CREATE UNIQUE INDEX UQ_KhachHang_MaNguoiDung ON KhachHang(MaNguoiDung) WHERE MaNguoiDung IS NOT NULL;

-- 6. KhungGioGia
CREATE TABLE KhungGioGia (
    MaKhungGio  INT IDENTITY(1,1) PRIMARY KEY,
    MaCum       INT           NOT NULL REFERENCES CumSan(MaCum),
    LoaiSan     VARCHAR(20)   NOT NULL CHECK (LoaiSan IN ('CauLong','Pickleball')),
    LoaiNgay    VARCHAR(15)   NOT NULL CHECK (LoaiNgay IN ('NgayThuong','CuoiTuan')),
    TenKhungGio NVARCHAR(60)  NOT NULL,
    GioBatDau   TIME(0)       NOT NULL,
    GioKetThuc  TIME(0)       NOT NULL,
    DonGiaGio   DECIMAL(18,0) NOT NULL CHECK (DonGiaGio >= 0),
    TrangThai   BIT           NOT NULL DEFAULT 1,
    CONSTRAINT CK_KhungGio_Gio CHECK (GioKetThuc > GioBatDau)
);

-- 7. DatSan
CREATE TABLE DatSan (
    MaDatSan    INT IDENTITY(1,1) PRIMARY KEY,
    MaSan       INT           NOT NULL REFERENCES SanTheThao(MaSan),
    MaKhachHang INT           NOT NULL REFERENCES KhachHang(MaKhachHang),
    MaNguoiTao  INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaPhieuDat  VARCHAR(30)   NOT NULL UNIQUE,
    NgayDat     DATE          NOT NULL,
    GioBatDau   TIME(0)       NOT NULL,
    GioKetThuc  TIME(0)       NOT NULL,
    TienSan     DECIMAL(18,0) NOT NULL CHECK (TienSan >= 0),
    TienCoc     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TienCoc >= 0),
    TrangThai   VARCHAR(20)   NOT NULL DEFAULT 'ChoXacNhan' CHECK (TrangThai IN ('ChoXacNhan','DaXacNhan','DangChoi','HoanThanh','Huy')),
    NgayTao     DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu      NVARCHAR(255) NULL,
    CONSTRAINT CK_DatSan_Gio CHECK (GioKetThuc > GioBatDau)
);

-- 8. DungCu
CREATE TABLE DungCu (
    MaDungCu       INT IDENTITY(1,1) PRIMARY KEY,
    MaCum          INT           NOT NULL REFERENCES CumSan(MaCum),
    TenDungCu      NVARCHAR(100) NOT NULL,
    LoaiDungCu     VARCHAR(20)   NOT NULL CHECK (LoaiDungCu IN ('VotCauLong','VotPickleball','Giay','BongCau','PhuKien')),
    SoLuongTong    INT           NOT NULL CHECK (SoLuongTong >= 0),
    SoLuongKhaDung INT           NOT NULL CHECK (SoLuongKhaDung >= 0),
    DonGiaThue     DECIMAL(18,0) NOT NULL CHECK (DonGiaThue >= 0),
    GiaBoiThuong   DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (GiaBoiThuong >= 0),
    TrangThai      BIT           NOT NULL DEFAULT 1,
    CONSTRAINT UQ_DungCu_Cum_Ten UNIQUE (MaCum, TenDungCu),
    CONSTRAINT CK_DungCu_Kho CHECK (SoLuongKhaDung <= SoLuongTong)
);

-- 9. ThueDungCu
CREATE TABLE ThueDungCu (
    MaThue       INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL REFERENCES DatSan(MaDatSan),
    MaDungCu     INT           NOT NULL REFERENCES DungCu(MaDungCu),
    SoLuong      INT           NOT NULL CHECK (SoLuong > 0),
    DonGiaApDung DECIMAL(18,0) NOT NULL CHECK (DonGiaApDung >= 0),
    ThoiGianGiao DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    ThoiGianTra  DATETIME2(0)  NULL,
    TrangThai    VARCHAR(15)   NOT NULL DEFAULT 'DangThue' CHECK (TrangThai IN ('DangThue','DaTra','HuHong','Huy')),
    GhiChu       NVARCHAR(255) NULL,
    CONSTRAINT CK_ThueDungCu_ThoiGian CHECK (ThoiGianTra IS NULL OR ThoiGianTra >= ThoiGianGiao)
);

-- 10. HoaDon
CREATE TABLE HoaDon (
    MaHoaDon     INT IDENTITY(1,1) PRIMARY KEY,
    MaDatSan     INT           NOT NULL UNIQUE REFERENCES DatSan(MaDatSan),
    MaNguoiLap   INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    NgayLap      DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    HanThanhToan DATE          NOT NULL,
    TongTien     DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai    VARCHAR(20)   NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaPhatHanh')),
    CONSTRAINT CK_HoaDon_Han CHECK (HanThanhToan >= CAST(NgayLap AS DATE))
);

-- 11. ChiTietHoaDon
CREATE TABLE ChiTietHoaDon (
    MaChiTiet INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon  INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaThue    INT           NULL REFERENCES ThueDungCu(MaThue),
    LoaiKhoan VARCHAR(20)   NOT NULL CHECK (LoaiKhoan IN ('TienSan','ThueDungCu','BoiThuongHuHong','PhuThu')),
    TenKhoan  NVARCHAR(120) NOT NULL,
    SoLuong   DECIMAL(10,2) NOT NULL CHECK (SoLuong >= 0),
    DonGia    DECIMAL(18,0) NOT NULL CHECK (DonGia >= 0),
    ThanhTien AS CAST(ROUND(SoLuong * DonGia, 0) AS DECIMAL(18,0)) PERSISTED
);

-- 12. ThanhToan
CREATE TABLE ThanhToan (
    MaThanhToan   INT IDENTITY(1,1) PRIMARY KEY,
    MaHoaDon      INT           NOT NULL REFERENCES HoaDon(MaHoaDon),
    MaNguoiThu    INT           NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaBienLai     VARCHAR(40)   NOT NULL UNIQUE,
    SoTien        DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
    PhuongThuc    VARCHAR(20)   NOT NULL CHECK (PhuongThuc IN ('TienMat','ChuyenKhoan','ViDienTu')),
    NgayThanhToan DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    GhiChu        NVARCHAR(255) NULL
);

-- 13. BaoTriSan
CREATE TABLE BaoTriSan (
    MaBaoTri    INT IDENTITY(1,1) PRIMARY KEY,
    MaSan       INT            NULL REFERENCES SanTheThao(MaSan),
    MaDungCu    INT            NULL REFERENCES DungCu(MaDungCu),
    MaNguoiBao  INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    MaNguoiXuLy INT            NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    MoTa        NVARCHAR(1000) NOT NULL,
    MucUuTien   TINYINT        NOT NULL DEFAULT 2 CHECK (MucUuTien BETWEEN 1 AND 3),
    TrangThai   VARCHAR(20)    NOT NULL DEFAULT 'Moi' CHECK (TrangThai IN ('Moi','DangXuLy','HoanTat','Huy')),
    NgayBao     DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),
    NgayHoanTat DATETIME2(0)   NULL,
    ChiPhi      DECIMAL(18,0)  NOT NULL DEFAULT 0 CHECK (ChiPhi >= 0),
    CONSTRAINT CK_BaoTri_DoiTuong CHECK (
        (MaSan IS NOT NULL AND MaDungCu IS NULL) OR
        (MaSan IS NULL     AND MaDungCu IS NOT NULL)
    ),
    CONSTRAINT CK_BaoTri_Ngay CHECK (NgayHoanTat IS NULL OR NgayHoanTat >= NgayBao)
);

-- 14. ThongBao
CREATE TABLE ThongBao (
    MaThongBao  INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDang INT            NOT NULL REFERENCES NguoiDung(MaNguoiDung),
    TieuDe      NVARCHAR(150)  NOT NULL,
    NoiDung     NVARCHAR(2000) NOT NULL,
    DoiTuong    VARCHAR(15)    NOT NULL CHECK (DoiTuong IN ('TatCa','CumSan','KhachHang')),
    MaCum       INT            NULL REFERENCES CumSan(MaCum),
    MaKhachHang INT            NULL REFERENCES KhachHang(MaKhachHang),
    NgayBatDau  DATE           NOT NULL,
    NgayKetThuc DATE           NOT NULL,
    TrangThai   VARCHAR(15)    NOT NULL DEFAULT 'Nhap' CHECK (TrangThai IN ('Nhap','DaDang','Huy')),
    CONSTRAINT CK_ThongBao_Ngay CHECK (NgayKetThuc >= NgayBatDau),
    CONSTRAINT CK_ThongBao_PhamVi CHECK (
        (DoiTuong = 'TatCa'     AND MaCum IS NULL     AND MaKhachHang IS NULL) OR
        (DoiTuong = 'CumSan'    AND MaCum IS NOT NULL AND MaKhachHang IS NULL) OR
        (DoiTuong = 'KhachHang' AND MaCum IS NULL     AND MaKhachHang IS NOT NULL)
    )
);

-- Chỉ mục tối ưu
CREATE INDEX IX_DatSan_San_Ngay_Gio ON DatSan(MaSan, NgayDat, GioBatDau, GioKetThuc) INCLUDE (TrangThai);
CREATE INDEX IX_KhungGioGia_Cum_Loai ON KhungGioGia(MaCum, LoaiSan, LoaiNgay, TrangThai);
CREATE INDEX IX_ThueDungCu_DatSan_TrangThai ON ThueDungCu(MaDatSan, TrangThai) INCLUDE (MaDungCu, SoLuong);
CREATE INDEX IX_HoaDon_TrangThai_Han ON HoaDon(TrangThai, HanThanhToan) INCLUDE (MaDatSan, TongTien, NgayLap);
CREATE INDEX IX_ThanhToan_Ngay_HoaDon ON ThanhToan(NgayThanhToan, MaHoaDon) INCLUDE (SoTien, PhuongThuc);
CREATE INDEX IX_BaoTriSan_TrangThai_UuTien ON BaoTriSan(TrangThai, MucUuTien DESC, NgayBao ASC);
CREATE INDEX IX_ThongBao_TrangThai_HieuLuc ON ThongBao(TrangThai, NgayBatDau, NgayKetThuc);

-- ============================================================
-- DỮ LIỆU MẪU (14 BẢNG)
-- ============================================================
INSERT INTO VaiTro (TenVaiTro, MoTa) VALUES
('Admin',     N'Quản trị toàn hệ thống cụm sân'),
('QuanLy',    N'Quản lý cụm sân được phân công'),
('KhachHang', N'Khách hàng tra cứu sân, đặt sân và xem hóa đơn');

INSERT INTO NguoiDung (MaVaiTro, TenDangNhap, MatKhauHash, HoTen, Email, SoDienThoai) VALUES
(1, 'admin_khang', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6', N'Đặng Đoàn Minh Khang', 'khang@sportmis.vn', '0902511027'),
(2, 'ql_thanh',    '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6', N'Ngô Đức Thành',        'thanh@sportmis.vn', '0902511035'),
(2, 'ql_nam',      '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6', N'Phạm Hoàng Nam',       'nam@sportmis.vn',   '0903000003'),
(3, 'kh_minh',     '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6', N'Trần Quang Minh',      'minh@gmail.com',    '0918000001'),
(3, 'kh_vy',       '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5G5p1r6F8V5Y/pK5Q5x5M7mQ5f4W6', N'Nguyễn Thảo Vy',       'vy@gmail.com',      '0918000002');

INSERT INTO CumSan (TenCum, DiaChi, MaQuanLy, SoDienThoai) VALUES
(N'Cụm Sân Thủ Đức',    N'18 Hoàng Diệu 2, TP. Thủ Đức, TP.HCM',       2, '0283811111'),
(N'Cụm Sân Bình Thạnh', N'90 Xô Viết Nghệ Tĩnh, Bình Thạnh, TP.HCM',   3, '0283822222');

INSERT INTO SanTheThao (MaCum, MaSoSan, LoaiSan, GiaCoBan, TrangThai, MoTa) VALUES
(1, 'CL-01', 'CauLong',    90000,  'SanSang', N'Thảm Yonex tiêu chuẩn thi đấu'),
(1, 'CL-02', 'CauLong',    90000,  'SanSang', N'Thảm PVC chống trượt, đèn LED chống chói'),
(1, 'PB-01', 'Pickleball', 160000, 'SanSang', N'Sân mái che, sơn Acrylic 7 lớp'),
(2, 'PB-02', 'Pickleball', 180000, 'BaoTri',  N'Đang sơn lại vạch kẻ sân'),
(2, 'CL-03', 'CauLong',    100000, 'SanSang', N'Sân trong nhà có điều hòa');

INSERT INTO KhachHang (MaNguoiDung, HoTen, SoDienThoai, CCCD, GioiTinh, HangThanhVien) VALUES
(4,    N'Trần Quang Minh', '0918000001', '079098001122', N'Nam', 'VIP'),
(5,    N'Nguyễn Thảo Vy',  '0918000002', '079199003344', N'Nữ',  'Thuong'),
(NULL, N'Lê Hoàng Phúc',   '0918000003', NULL,           N'Nam', 'Thuong');

INSERT INTO KhungGioGia (MaCum, LoaiSan, LoaiNgay, TenKhungGio, GioBatDau, GioKetThuc, DonGiaGio) VALUES
(1, 'CauLong',    'NgayThuong', N'Giờ thường',         '05:00:00', '17:00:00', 80000),
(1, 'CauLong',    'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 120000),
(1, 'Pickleball', 'NgayThuong', N'Giờ thường',         '05:00:00', '17:00:00', 140000),
(1, 'Pickleball', 'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 200000),
(2, 'CauLong',    'NgayThuong', N'Giờ vàng',           '17:00:00', '22:00:00', 120000),
(2, 'Pickleball', 'CuoiTuan',   N'Giờ vàng cuối tuần', '16:00:00', '22:00:00', 220000);

INSERT INTO DatSan (MaSan, MaKhachHang, MaNguoiTao, MaPhieuDat, NgayDat, GioBatDau, GioKetThuc, TienSan, TienCoc, TrangThai) VALUES
(1, 1, 2, 'DS-202612-001', '2026-12-29', '18:00:00', '20:00:00', 240000, 100000, 'HoanThanh'),
(3, 2, 2, 'DS-202612-002', '2026-12-29', '19:00:00', '20:00:00', 200000, 100000, 'DangChoi'),
(5, 3, 3, 'DS-202612-003', '2026-12-28', '17:00:00', '19:00:00', 240000, 100000, 'HoanThanh');

INSERT INTO DungCu (MaCum, TenDungCu, LoaiDungCu, SoLuongTong, SoLuongKhaDung, DonGiaThue, GiaBoiThuong) VALUES
(1, N'Vợt Cầu lông Yonex Astrox',        'VotCauLong',    20, 20, 40000, 1200000),
(1, N'Vợt Pickleball Joola Perseus',     'VotPickleball', 12, 10, 60000, 1800000),
(1, N'Giày Cầu lông Mizuno Wave',        'Giay',          15, 15, 30000, 900000),
(2, N'Bộ Bóng Pickleball Franklin (3q)', 'BongCau',       30, 29, 25000, 150000);

INSERT INTO ThueDungCu (MaDatSan, MaDungCu, SoLuong, DonGiaApDung, ThoiGianGiao, ThoiGianTra, TrangThai, GhiChu) VALUES
(1, 1, 2, 40000, '2026-12-29 17:55:00', '2026-12-29 20:02:00', 'DaTra',    N'Khách trả đủ, vợt nguyên vẹn'),
(2, 2, 2, 60000, '2026-12-29 18:55:00', NULL,                  'DangThue', N'Đang sử dụng tại sân PB-01'),
(3, 4, 1, 25000, '2026-12-28 16:55:00', '2026-12-28 19:05:00', 'HuHong',   N'Bị nứt vỡ 2 quả khi trả');

INSERT INTO HoaDon (MaDatSan, MaNguoiLap, NgayLap, HanThanhToan, TongTien, TrangThai) VALUES
(1, 2, '2026-12-29 20:05:00', '2026-12-29', 320000, 'DaPhatHanh'),
(3, 3, '2026-12-28 19:10:00', '2026-12-28', 415000, 'DaPhatHanh');

INSERT INTO ChiTietHoaDon (MaHoaDon, MaThue, LoaiKhoan, TenKhoan, SoLuong, DonGia) VALUES
(1, NULL, 'TienSan',         N'Tiền sân CL-01 (18h00–20h00)',               2, 120000),
(1, 1,    'ThueDungCu',      N'Thuê 2 Vợt Cầu lông Yonex Astrox',           2, 40000),
(2, NULL, 'TienSan',         N'Tiền sân CL-03 (17h00–19h00)',               2, 120000),
(2, 3,    'ThueDungCu',      N'Thuê 1 Bộ Bóng Pickleball Franklin (3q)',    1, 25000),
(2, 3,    'BoiThuongHuHong', N'Bồi thường hỏng Bộ Bóng Pickleball Franklin',1, 150000);

INSERT INTO ThanhToan (MaHoaDon, MaNguoiThu, MaBienLai, SoTien, PhuongThuc, NgayThanhToan, GhiChu) VALUES
(1, 2, 'BL-202612-001', 100000, 'ChuyenKhoan', '2026-12-29 10:15:00', N'Đối trừ tiền cọc giữ sân'),
(1, 2, 'BL-202612-002', 220000, 'TienMat',     '2026-12-29 20:06:00', N'Thanh toán phần còn lại tại quầy'),
(2, 3, 'BL-202612-003', 100000, 'ViDienTu',    '2026-12-28 11:00:00', N'MoMo - Tiền cọc giữ sân');

INSERT INTO BaoTriSan (MaSan, MaDungCu, MaNguoiBao, MaNguoiXuLy, TieuDe, MoTa, MucUuTien, TrangThai, NgayBao, NgayHoanTat, ChiPhi) VALUES
(4,    NULL, 3, 3, N'Sơn lại vạch sân PB-02',        N'Vạch biên bị mờ do mưa tạt',                   2, 'DangXuLy', '2026-12-28 08:30:00', NULL,                  0),
(NULL, 4,    3, 3, N'Kiểm tra và thay thế bóng hỏng',N'Loại bỏ bộ bóng nứt sau lượt DS-202612-003', 1, 'HoanTat',  '2026-12-28 19:30:00', '2026-12-29 09:00:00', 120000);

INSERT INTO ThongBao (MaNguoiDang, TieuDe, NoiDung, DoiTuong, MaCum, MaKhachHang, NgayBatDau, NgayKetThuc, TrangThai) VALUES
(1, N'Ưu đãi giờ thấp điểm Tết 2027', N'Giảm 20% giá sân khung giờ 09h00–15h00 tại tất cả cụm sân.', 'TatCa',  NULL, NULL, '2026-12-28', '2027-01-05', 'DaDang'),
(2, N'Lịch kiểm tra đèn Cụm Thủ Đức', N'Sân CL-02 tạm bảo trì hệ thống đèn vào sáng 31/12/2026.',   'CumSan', 1,    NULL, '2026-12-29', '2026-12-31', 'DaDang');
