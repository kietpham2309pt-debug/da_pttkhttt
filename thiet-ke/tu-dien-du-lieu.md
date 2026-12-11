# Từ điển dữ liệu

Sinh tự động từ `website/src/main/resources/db/schema.sql` (MySQL 8, `utf8mb4_unicode_ci`). Kiểu `BIT(1)` là đúng/sai; tiền lưu `BIGINT` theo đồng.

Khoá: **PK** khoá chính, **FK → Bảng** khoá ngoại.


## G1 · Quản trị hệ thống


### VaiTro

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maVaiTro | VARCHAR(30) | PK | Không |  | Mã vai trò |
| tenVaiTro | VARCHAR(60) |  | Không |  | Tên vai trò |

### TaiKhoan

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maTaiKhoan | BIGINT | PK | Không | Tự tăng | Mã tài khoản |
| tenDangNhap | VARCHAR(50) |  | Không | UNIQUE | Tên đăng nhập, duy nhất |
| matKhau | VARCHAR(100) |  | Không |  | Mật khẩu đã băm (BCrypt) |
| trangThai | VARCHAR(20) |  | Không | CHECK trangThai IN ('DANG_DUNG','DA_KHOA'); Mặc định 'DANG_DUNG' | Trạng thái |
| ngayTao | DATETIME |  | Không |  | Thời điểm tạo |
| soLanSaiLienTiep | INT |  | Không | Mặc định 0 | Số lần nhập sai mật khẩu liên tiếp |
| khoaDenLuc | DATETIME |  | Có |  | Thời điểm hết tạm khoá đăng nhập |
| phaiDoiMatKhau | BIT(1) |  | Không | Mặc định 0 | Phải đổi mật khẩu ở lần đăng nhập tới |

### NhanVien

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maNhanVien | BIGINT | PK | Không | Tự tăng | Mã nhân viên |
| hoTen | VARCHAR(100) |  | Không |  | Họ tên |
| soDienThoai | VARCHAR(15) |  | Không |  | Số điện thoại |
| maTaiKhoan | BIGINT | FK → TaiKhoan | Không | UNIQUE | Mã tài khoản |

### LichSuSerial

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maLichSu | BIGINT | PK | Không | Tự tăng | Mã dòng lịch sử |
| soSerial | VARCHAR(50) | FK → SanPhamSerial | Không |  | Số serial hãng in trên chiếc máy |
| trangThaiCu | VARCHAR(25) |  | Không | CHECK trangThaiCu IN ('TRONG_KHO','DA_XUAT','DA_BAN','DANG_BAO_HANH','TRA_VE_KHO','LOI_CHO_GUI_HANG') | Trạng thái trước khi đổi |
| trangThaiMoi | VARCHAR(25) |  | Không | CHECK trangThaiMoi IN ('TRONG_KHO','DA_XUAT','DA_BAN','DANG_BAO_HANH','TRA_VE_KHO','LOI_CHO_GUI_HANG') | Trạng thái sau khi đổi |
| thoiDiem | DATETIME |  | Không |  | Thời điểm chiếc máy đổi trạng thái |

### PhienTuVan

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhien | BIGINT | PK | Không | Tự tăng | Mã phiên tư vấn |
| maKhachHang | BIGINT | FK → KhachHang | Có | CHECK maKhachHang IS NOT NULL OR maPhienKhach IS NOT NULL | Khách hàng đã đăng nhập (rỗng với khách vãng lai) |
| maPhienKhach | VARCHAR(64) |  | Có | UNIQUE; CHECK maKhachHang IS NOT NULL OR maPhienKhach IS NOT NULL | Mã ngẫu nhiên lưu ở cookie của khách vãng lai, duy nhất |
| hoTenKhach | VARCHAR(100) |  | Có |  | Họ tên khách để lại trong khung chat |
| soDienThoai | VARCHAR(15) |  | Có |  | Số điện thoại |
| trangThai | VARCHAR(20) |  | Không | CHECK trangThai IN ('TU_DONG','CHO_NHAN_VIEN','DANG_TU_VAN'); Mặc định 'TU_DONG' | Trạng thái |
| maNhanVien | BIGINT | FK → NhanVien | Có |  | Nhân viên đang nhận phiên |
| soChuaDocNhanVien | INT |  | Không | Mặc định 0 | Số tin của khách nhân viên chưa đọc |
| soChuaDocKhach | INT |  | Không | Mặc định 0 | Số tin trả lời khách chưa đọc |
| ngayTao | DATETIME |  | Không |  | Thời điểm tạo |
| capNhatLuc | DATETIME |  | Không |  | Thời điểm có tin mới nhất |

### TinNhanTuVan

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maTinNhan | BIGINT | PK | Không | Tự tăng | Mã tin nhắn |
| maPhien | BIGINT | FK → PhienTuVan | Không |  | Phiên tư vấn chứa tin |
| nguoiGui | VARCHAR(15) |  | Không | CHECK nguoiGui IN ('KHACH','NHAN_VIEN','TU_DONG','HE_THONG') | Bên gửi tin: khách, nhân viên, trợ lý tự động, hệ thống |
| maNhanVien | BIGINT | FK → NhanVien | Có |  | Nhân viên gửi tin (khi bên gửi là nhân viên) |
| noiDung | VARCHAR(1000) |  | Không |  | Nội dung |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |

## G2 · Sản phẩm và khuyến mãi


### DanhMuc

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDanhMuc | VARCHAR(30) | PK | Không |  | Mã danh mục |
| tenDanhMuc | VARCHAR(100) |  | Không | UNIQUE | Tên danh mục |
| thuTu | INT |  | Không | Mặc định 0 | Thứ tự hiển thị |

### ThuongHieu

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maThuongHieu | BIGINT | PK | Không | Tự tăng | Mã thương hiệu |
| tenThuongHieu | VARCHAR(60) |  | Không | UNIQUE | Tên thương hiệu |
| xuatXu | VARCHAR(60) |  | Có |  | Xuất xứ thương hiệu |

### SanPham

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maSanPham | BIGINT | PK | Không | Tự tăng | Mã mẫu máy |
| tenSanPham | VARCHAR(200) |  | Không |  | Tên mẫu máy |
| model | VARCHAR(60) |  | Không | UNIQUE | Mã model của hãng, duy nhất |
| maDanhMuc | VARCHAR(30) | FK → DanhMuc | Không |  | Mã danh mục |
| maThuongHieu | BIGINT | FK → ThuongHieu | Không |  | Mã thương hiệu |
| giaBan | BIGINT |  | Có | CHECK giaBan IS NULL OR giaBan > 0 | Giá bán hiện tại (đã gồm VAT) |
| giaNiemYet | BIGINT |  | Có |  | Giá niêm yết của hãng |
| thoiHanBaoHanh | INT |  | Không | CHECK thoiHanBaoHanh >= 0; Mặc định 12 | Thời hạn bảo hành (tháng) |
| canLapDat | BIT(1) |  | Không | Mặc định 0 | Có cần lắp đặt tận nơi hay không |
| moTa | TEXT |  | Có |  | Mô tả chi tiết |
| anh | VARCHAR(255) |  | Có |  | Đường dẫn ảnh đại diện của mẫu máy |
| nhanNangLuong | VARCHAR(60) |  | Có |  | Nhãn năng lượng của mẫu máy (số sao), hiện ở trang chi tiết |
| trangThai | VARCHAR(20) |  | Không | CHECK trangThai IN ('CHUA_MO_BAN','DANG_BAN','NGUNG_BAN'); Mặc định 'CHUA_MO_BAN' | Trạng thái |
| ngayTao | DATETIME |  | Không |  | Thời điểm tạo |
| tonToiThieu | INT |  | Không | CHECK tonToiThieu BETWEEN 0 AND 999; Mặc định 2 | Tồn tối thiểu riêng của mẫu máy; 0 là không theo dõi |

### ThongSoKyThuat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maThongSo | BIGINT | PK | Không | Tự tăng | Mã thông số |
| maSanPham | BIGINT | FK → SanPham | Không | Xoá dây chuyền | Mã mẫu máy |
| tenThongSo | VARCHAR(80) |  | Không |  | Tên thông số kỹ thuật |
| giaTri | VARCHAR(120) |  | Không |  | Giá trị thông số |

### LichSuGia

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maLichSu | BIGINT | PK | Không | Tự tăng | Mã dòng lịch sử |
| maSanPham | BIGINT | FK → SanPham | Không |  | Mã mẫu máy |
| giaCu | BIGINT |  | Có |  | Giá trước khi đổi |
| giaMoi | BIGINT |  | Không |  | Giá sau khi đổi |
| lyDo | VARCHAR(255) |  | Có |  | Lý do |
| duoiGiaNhap | BIT(1) |  | Không | Mặc định 0 | Giá mới thấp hơn giá nhập gần nhất |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |
| maNhanVien | BIGINT | FK → NhanVien | Không |  | Mã nhân viên |

### KhuyenMai

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maKhuyenMai | BIGINT | PK | Không | Tự tăng | Mã khuyến mãi |
| tenKhuyenMai | VARCHAR(150) |  | Không |  | Tên chương trình khuyến mãi |
| loai | VARCHAR(25) |  | Không | CHECK loai IN ('GIAM_THEO_SAN_PHAM','MA_GIAM_GIA') | Loại |
| maCode | VARCHAR(30) |  | Có | UNIQUE | Mã giảm giá khách nhập, duy nhất |
| kieuGiam | VARCHAR(15) |  | Không | CHECK kieuGiam IN ('PHAN_TRAM','SO_TIEN') | Kiểu giảm: phần trăm hay số tiền |
| mucGiam | BIGINT |  | Không | CHECK mucGiam > 0 | Mức giảm (phần trăm hoặc số tiền) |
| giamToiDa | BIGINT |  | Có |  | Số tiền giảm tối đa với kiểu giảm phần trăm |
| donToiThieu | BIGINT |  | Không | Mặc định 0 | Giá trị đơn tối thiểu để áp mã giảm giá |
| quaTang | VARCHAR(150) |  | Có |  | Quà tặng kèm |
| ngayBatDau | DATE |  | Không | CHECK ngayKetThuc >= ngayBatDau | Ngày bắt đầu áp dụng |
| ngayKetThuc | DATE |  | Không | CHECK ngayKetThuc >= ngayBatDau | Ngày kết thúc áp dụng |
| soLuotToiDa | INT |  | Có |  | Số lượt dùng tối đa của mã |
| soLuotDaDung | INT |  | Không | Mặc định 0 | Số lượt mã đã được dùng |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('DANG_CHAY','TAM_DUNG'); Mặc định 'DANG_CHAY' | Trạng thái |
| maNguoiTao | BIGINT | FK → NhanVien | Không |  | Nhân viên tạo |
| maThuongHieu | BIGINT | FK → ThuongHieu | Có |  | Mã thương hiệu |

### DanhGia

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDanhGia | BIGINT | PK | Không | Tự tăng | Mã đánh giá |
| maSanPham | BIGINT | FK → SanPham | Không | UNIQUE (cùng maDonHang) | Mã mẫu máy |
| maKhachHang | BIGINT | FK → KhachHang | Không |  | Mã khách hàng |
| maDonHang | BIGINT | FK → DonHang | Không | UNIQUE (cùng maSanPham) | Mã đơn hàng |
| soSao | INT |  | Không | CHECK soSao BETWEEN 1 AND 5 | Số sao đánh giá (1–5) |
| noiDung | VARCHAR(1000) |  | Có |  | Nội dung |
| ngayDanhGia | DATETIME |  | Không |  | Ngày đánh giá |

## G3 · Mua hàng và thanh toán


### KhachHang

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maKhachHang | BIGINT | PK | Không | Tự tăng | Mã khách hàng |
| hoTen | VARCHAR(100) |  | Không |  | Họ tên |
| soDienThoai | VARCHAR(15) |  | Không |  | Số điện thoại |
| email | VARCHAR(100) |  | Có |  | Địa chỉ email |
| ngayDangKy | DATETIME |  | Không |  | Ngày đăng ký tài khoản |
| maTaiKhoan | BIGINT | FK → TaiKhoan | Không | UNIQUE | Mã tài khoản |

### DiaChiGiaoHang

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDiaChi | BIGINT | PK | Không | Tự tăng | Mã địa chỉ |
| maKhachHang | BIGINT | FK → KhachHang | Không |  | Mã khách hàng |
| hoTenNguoiNhan | VARCHAR(100) |  | Không |  | Họ tên người nhận hàng |
| soDienThoai | VARCHAR(15) |  | Không |  | Số điện thoại |
| diaChi | VARCHAR(255) |  | Không |  | Địa chỉ |
| quanHuyen | VARCHAR(60) |  | Có |  | Quận, huyện của địa chỉ |
| tinhThanh | VARCHAR(60) |  | Có |  | Tỉnh, thành phố của địa chỉ |
| maKhuVuc | VARCHAR(20) | FK → KhuVucGiao | Có |  | Khu vực giao của địa chỉ, quyết định phí giao |
| noiThanh | BIT(1) |  | Không | Mặc định 1 | Giao trong nội thành (cửa hàng tự giao) |
| macDinh | BIT(1) |  | Không | Mặc định 0 | Địa chỉ mặc định |

### KhuVucGiao

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maKhuVuc | VARCHAR(20) | PK | Không |  | Mã khu vực giao |
| tenKhuVuc | VARCHAR(80) |  | Không |  | Tên khu vực giao |
| moTa | VARCHAR(255) |  | Có |  | Các tỉnh, thành thuộc khu vực |
| noiThanh | BIT(1) |  | Không | Mặc định 0 | Khu vực cửa hàng tự giao (nội thành) |
| phiGiao | BIGINT |  | Không | CHECK phiGiao >= 0 AND (mienPhiTu IS NULL OR mienPhiTu > 0); Mặc định 0 | Phí giao của khu vực |
| mienPhiTu | BIGINT |  | Có | CHECK phiGiao >= 0 AND (mienPhiTu IS NULL OR mienPhiTu > 0) | Giá trị đơn (sau giảm) từ mức này thì miễn phí giao; rỗng là không miễn |
| thuTu | INT |  | Không | Mặc định 0 | Thứ tự hiển thị |

### DonHang

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDonHang | BIGINT | PK | Không | Tự tăng | Mã đơn hàng |
| maKhachHang | BIGINT | FK → KhachHang | Có |  | Mã khách hàng |
| hoTenNguoiNhan | VARCHAR(100) |  | Không |  | Họ tên người nhận hàng |
| soDienThoaiNhan | VARCHAR(15) |  | Không |  | Số điện thoại người nhận, dùng tra đơn |
| email | VARCHAR(100) |  | Có |  | Địa chỉ email |
| diaChiGiao | VARCHAR(255) |  | Không |  | Địa chỉ giao hàng của đơn |
| noiThanh | BIT(1) |  | Không | Mặc định 1 | Giao trong nội thành (cửa hàng tự giao) |
| canLapDat | BIT(1) |  | Không | Mặc định 0 | Có cần lắp đặt tận nơi hay không |
| ngayDat | DATETIME |  | Không |  | Thời điểm đặt hàng |
| ngayHoanThanh | DATETIME |  | Có |  | Thời điểm đơn hoàn thành, mốc tính doanh thu |
| tienHang | BIGINT |  | Không | CHECK tienHang >= 0 AND tienGiam >= 0 AND tongTien >= 0 AND tienCoc >= 0 | Tổng tiền hàng |
| tienGiam | BIGINT |  | Không | CHECK tienHang >= 0 AND tienGiam >= 0 AND tongTien >= 0 AND tienCoc >= 0; Mặc định 0 | Tiền giảm do khuyến mãi |
| phiGiao | BIGINT |  | Không | Mặc định 0 | Phí giao hàng |
| phiLapDat | BIGINT |  | Không | Mặc định 0 | Phí lắp đặt |
| tongTien | BIGINT |  | Không | CHECK tienHang >= 0 AND tienGiam >= 0 AND tongTien >= 0 AND tienCoc >= 0 | Tổng tiền phải trả |
| tienCoc | BIGINT |  | Không | CHECK tienHang >= 0 AND tienGiam >= 0 AND tongTien >= 0 AND tienCoc >= 0; Mặc định 0 | Tiền cọc đã thu hoặc phải thu |
| phuongThucThanhToan | VARCHAR(20) |  | Không | CHECK phuongThucThanhToan IN ('TIEN_MAT_KHI_NHAN','CONG_THANH_TOAN') | Cách khách chọn trả tiền |
| trangThaiThanhToan | VARCHAR(20) |  | Không | CHECK trangThaiThanhToan IN ('CHUA_THANH_TOAN','DA_DAT_COC','DA_THANH_TOAN','DA_HOAN_TIEN'); Mặc định 'CHUA_THANH_TOAN' | Trạng thái thanh toán của đơn |
| trangThai | VARCHAR(25) |  | Không | CHECK trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DANG_GIAO','HOAN_THANH','GIAO_KHONG_THANH_CONG','DA_HUY','DA_TRA_HANG'); Mặc định 'CHO_XAC_NHAN' | Trạng thái |
| maKhuyenMai | BIGINT | FK → KhuyenMai | Có |  | Mã khuyến mãi |
| maNhanVienDuyet | BIGINT | FK → NhanVien | Có |  | Nhân viên bán hàng xác nhận đơn |
| ghiChu | VARCHAR(500) |  | Có |  | Ghi chú |
| lyDoHuy | VARCHAR(255) |  | Có |  | Lý do huỷ đơn |
| soHoaDon | VARCHAR(30) |  | Có |  | Số hoá đơn điện tử đã phát hành |
| dongYXuLyDuLieu | BIT(1) |  | Không | CHECK dongYXuLyDuLieu = 1; Mặc định 0 | Khách đồng ý xử lý dữ liệu để giao hàng, bảo hành |
| dongYQuangCao | BIT(1) |  | Không | Mặc định 0 | Khách đồng ý nhận quảng cáo (không tích sẵn) |

### ChiTietDonHang

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maChiTiet | BIGINT | PK | Không | Tự tăng | Mã dòng chi tiết |
| maDonHang | BIGINT | FK → DonHang | Không | Xoá dây chuyền | Mã đơn hàng |
| maSanPham | BIGINT | FK → SanPham | Không |  | Mã mẫu máy |
| tenSanPhamLucBan | VARCHAR(200) |  | Không |  | Tên mẫu máy lúc bán (giữ nguyên khi tên đổi) |
| soLuong | INT |  | Không | CHECK soLuong > 0 | Số lượng |
| donGia | BIGINT |  | Không | CHECK donGia >= 0 | Đơn giá lúc đặt (không đổi khi giá bán đổi) |

### GiaoDichThanhToan

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maGiaoDich | BIGINT | PK | Không | Tự tăng | Mã giao dịch |
| maDonHang | BIGINT | FK → DonHang | Không |  | Mã đơn hàng |
| loai | VARCHAR(15) |  | Không | CHECK loai IN ('COC','THANH_TOAN','HOAN_TIEN') | Loại |
| soTien | BIGINT |  | Không | CHECK soTien > 0 | Số tiền |
| phuongThuc | VARCHAR(30) |  | Không |  | Cách trả tiền của giao dịch |
| maGiaoDichCong | VARCHAR(40) |  | Có | UNIQUE | Mã giao dịch cổng thanh toán trả về, chống ghi trùng |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('THANH_CONG','THAT_BAI') | Trạng thái |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |

### YeuThich

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maKhachHang | BIGINT | PK, FK → KhachHang | Không |  | Mã khách hàng |
| maSanPham | BIGINT | PK, FK → SanPham | Không |  | Mã mẫu máy |
| ngayThem | DATETIME |  | Không |  | Thời điểm khách thêm mẫu máy vào danh sách yêu thích |

### LanDongY

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maLanDongY | BIGINT | PK | Không | Tự tăng | Mã lần đồng ý |
| mucDich | VARCHAR(30) |  | Không | CHECK mucDich IN ('DIEU_KHOAN_BAO_MAT','DIEU_KIEN_GIAO_DICH','XU_LY_DU_LIEU','NHAN_TIN_KHUYEN_MAI') | Mục đích khách đồng ý (điều khoản, điều kiện giao dịch, xử lý dữ liệu, nhận tin khuyến mãi) |
| maKhachHang | BIGINT | FK → KhachHang | Có | CHECK maKhachHang IS NOT NULL OR maDonHang IS NOT NULL | Khách hàng đồng ý (rỗng nếu là khách vãng lai) |
| maDonHang | BIGINT | FK → DonHang | Có | CHECK maKhachHang IS NOT NULL OR maDonHang IS NOT NULL | Đơn hàng kèm lần đồng ý (nếu đồng ý lúc đặt hàng) |
| thoiDiem | DATETIME |  | Không |  | Thời điểm đồng ý |

## G4 · Đơn hàng, giao lắp, đổi trả


### LichSuTrangThaiDon

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maLichSu | BIGINT | PK | Không | Tự tăng | Mã dòng lịch sử |
| maDonHang | BIGINT | FK → DonHang | Không | Xoá dây chuyền | Mã đơn hàng |
| trangThaiCu | VARCHAR(25) |  | Có |  | Trạng thái trước khi đổi |
| trangThaiMoi | VARCHAR(25) |  | Không |  | Trạng thái sau khi đổi |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |
| maNhanVien | BIGINT | FK → NhanVien | Có |  | Mã nhân viên |
| ghiChu | VARCHAR(255) |  | Có |  | Ghi chú |

### PhieuGiaoHang

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuGiao | BIGINT | PK | Không | Tự tăng | Mã phiếu giao hàng |
| maDonHang | BIGINT | FK → DonHang | Không |  | Mã đơn hàng |
| loaiViec | VARCHAR(15) |  | Không | CHECK loaiViec IN ('GIAO','GIAO_LAP','KHAO_SAT') | Loại việc: giao, giao kèm lắp, khảo sát |
| maNhanVienGiao | BIGINT | FK → NhanVien | Có | CHECK maNhanVienGiao IS NOT NULL OR donViVanChuyen IS NOT NULL; CHECK maNhanVienDiCung IS NULL OR maNhanVienDiCung <> maNhanVienGiao | Nhân viên giao hàng – kỹ thuật |
| donViVanChuyen | VARCHAR(80) |  | Có | CHECK maNhanVienGiao IS NOT NULL OR donViVanChuyen IS NOT NULL | Tên đơn vị vận chuyển (đơn đi tỉnh) |
| maVanDon | VARCHAR(40) |  | Có |  | Mã vận đơn của đơn vị vận chuyển |
| ngayHen | DATE |  | Không |  | Ngày hẹn giao, lắp |
| gioBatDau | TIME |  | Không | CHECK gioKetThuc > gioBatDau | Giờ bắt đầu khung hẹn |
| gioKetThuc | TIME |  | Không | CHECK gioKetThuc > gioBatDau | Giờ kết thúc khung hẹn |
| lyDoTrungLich | VARCHAR(255) |  | Có |  | Lý do vẫn xếp khi trùng giờ |
| trangThai | VARCHAR(25) |  | Không | CHECK trangThai IN ('DA_PHAN_CONG','DA_GIAO','DA_KHAO_SAT','KHONG_THANH_CONG'); Mặc định 'DA_PHAN_CONG' | Trạng thái |
| lyDoKhongThanhCong | VARCHAR(255) |  | Có |  | Lý do giao không thành công |
| tienThuKhiGiao | BIGINT |  | Không | Mặc định 0 | Tiền nhân viên thu khi giao |
| maKeToanXacNhan | BIGINT | FK → NhanVien | Có |  | Kế toán xác nhận tiền thu |
| thoiDiemXacNhanTien | DATETIME |  | Có |  | Thời điểm kế toán xác nhận đã nhận tiền |
| maNguoiPhanCong | BIGINT | FK → NhanVien | Không |  | Quản lý phân công |
| maNhanVienDiCung | BIGINT | FK → NhanVien | Có | CHECK maNhanVienDiCung IS NULL OR maNhanVienDiCung <> maNhanVienGiao | Nhân viên đi cùng (lắp đặt cần hai người) |
| ketQuaKhaoSat | VARCHAR(255) |  | Có |  | Kết quả khảo sát chỗ lắp đặt |
| sanSangLap | BIT(1) |  | Có |  | Chỗ lắp đặt đã sẵn sàng sau khảo sát |
| maKhoanLech | BIGINT | FK → KhoanLechTienThu | Có |  | Khoản lệch tiền thu gắn với lần xác nhận (nếu có) |

### LichSuDoiLich

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maLichSu | BIGINT | PK | Không | Tự tăng | Mã dòng lịch sử |
| maPhieuGiao | BIGINT | FK → PhieuGiaoHang | Không |  | Mã phiếu giao hàng |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |
| maNguoiDoi | BIGINT | FK → NhanVien | Không |  | Nhân viên đổi lịch |
| ngayHenCu | DATE |  | Không |  | Ngày hẹn trước khi đổi lịch |
| gioBatDauCu | TIME |  | Không |  | Giờ bắt đầu trước khi đổi lịch |
| gioKetThucCu | TIME |  | Không |  | Giờ kết thúc trước khi đổi lịch |
| maNhanVienGiaoCu | BIGINT | FK → NhanVien | Có |  | Nhân viên phụ trách trước khi đổi lịch |
| maNhanVienDiCungCu | BIGINT | FK → NhanVien | Có |  | Nhân viên đi cùng trước khi đổi lịch |
| donViVanChuyenCu | VARCHAR(80) |  | Có |  | Đơn vị vận chuyển trước khi đổi lịch |
| lyDo | VARCHAR(255) |  | Không |  | Lý do |

### KhoanLechTienThu

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maKhoanLech | BIGINT | PK | Không | Tự tăng | Mã khoản lệch |
| thoiDiem | DATETIME |  | Không |  | Thời điểm kế toán ghi nhận khoản lệch |
| maKeToan | BIGINT | FK → NhanVien | Không |  | Kế toán ghi nhận |
| tongPhaiThu | BIGINT |  | Không | CHECK tongPhaiThu > 0 AND soTienNhan >= 0 AND soTienLech <> 0 | Tổng tiền phải thu theo các phiếu giao được xác nhận |
| soTienNhan | BIGINT |  | Không | CHECK tongPhaiThu > 0 AND soTienNhan >= 0 AND soTienLech <> 0 | Số tiền kế toán thực nhận |
| soTienLech | BIGINT |  | Không | CHECK tongPhaiThu > 0 AND soTienNhan >= 0 AND soTienLech <> 0 | Số tiền lệch (thực nhận trừ phải thu, khác 0) |
| ghiChu | VARCHAR(255) |  | Không |  | Giải thích của kế toán |
| maQuanLyXem | BIGINT | FK → NhanVien | Có |  | Quản lý đã xem khoản lệch |
| thoiDiemXem | DATETIME |  | Có |  | Thời điểm quản lý ghi đã xem, đã xử lý |
| ghiChuQuanLy | VARCHAR(255) |  | Có |  | Cách quản lý đã xử lý khoản lệch |

### PhieuLapDat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuLapDat | BIGINT | PK | Không | Tự tăng | Mã biên bản lắp đặt |
| maPhieuGiao | BIGINT | FK → PhieuGiaoHang | Không | UNIQUE | Mã phiếu giao hàng |
| ketQuaChayThu | VARCHAR(255) |  | Không |  | Kết quả chạy thử sau khi lắp |
| tinhTrangCongTrinh | VARCHAR(255) |  | Có |  | Tình trạng chỗ lắp đặt |
| phatSinh | VARCHAR(255) |  | Có |  | Việc, vật tư phát sinh khi lắp |
| phiLapDat | BIGINT |  | Không | CHECK phiLapDat >= 0 AND phiVatTu >= 0 AND phiPhatSinh >= 0; Mặc định 0 | Phí lắp đặt |
| phiVatTu | BIGINT |  | Không | CHECK phiLapDat >= 0 AND phiVatTu >= 0 AND phiPhatSinh >= 0; Mặc định 0 | Phí vật tư phát sinh |
| phiPhatSinh | BIGINT |  | Không | CHECK phiLapDat >= 0 AND phiVatTu >= 0 AND phiPhatSinh >= 0; Mặc định 0 | Phí vật tư, công việc phát sinh ngoài bảng giá |
| khachDaKy | BIT(1) |  | Không | Mặc định 0 | Khách đã ký biên bản |
| ngayLap | DATETIME |  | Không |  | Thời điểm lập |

### ChiTietLapDat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maChiTiet | BIGINT | PK | Không | Tự tăng | Mã dòng chi tiết |
| maPhieuLapDat | BIGINT | FK → PhieuLapDat | Không | UNIQUE (cùng maMuc); Xoá dây chuyền | Mã biên bản lắp đặt |
| maMuc | BIGINT | FK → BangGiaLapDat | Không | UNIQUE (cùng maPhieuLapDat) | Mục trong bảng giá lắp đặt |
| soLuong | INT |  | Không | CHECK soLuong > 0 | Số lượng công hoặc vật tư đã dùng |
| donGia | BIGINT |  | Không | CHECK donGia >= 0 | Đơn giá của mục lúc lập biên bản |

### BangGiaLapDat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maMuc | BIGINT | PK | Không | Tự tăng | Mã mục bảng giá |
| tenMuc | VARCHAR(120) |  | Không | UNIQUE | Tên mục công lắp hoặc vật tư, duy nhất |
| loai | VARCHAR(10) |  | Không | CHECK loai IN ('CONG_LAP','VAT_TU') | Loại mục: công lắp hay vật tư |
| donVi | VARCHAR(20) |  | Không |  | Đơn vị tính |
| donGia | BIGINT |  | Không | CHECK donGia >= 0 | Đơn giá hiện hành của mục |
| dangDung | BIT(1) |  | Không | Mặc định 1 | Mục còn được dùng khi lập biên bản lắp đặt |

### YeuCauDoiTra

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maYeuCau | BIGINT | PK | Không | Tự tăng | Mã yêu cầu đổi trả |
| maDonHang | BIGINT | FK → DonHang | Không |  | Mã đơn hàng |
| ngayYeuCau | DATETIME |  | Không |  | Thời điểm khách yêu cầu |
| loaiLyDo | VARCHAR(25) |  | Không | CHECK loaiLyDo IN ('LOI_NHA_SAN_XUAT','KHONG_DUNG_MO_TA','DOI_Y') | Loại lý do đổi trả |
| lyDo | VARCHAR(500) |  | Không |  | Lý do khách nêu |
| hinhThuc | VARCHAR(10) |  | Không | CHECK hinhThuc IN ('DOI_MAY','TRA_HANG') | Hình thức xử lý: đổi máy hay trả hàng |
| tinhTrangMay | VARCHAR(255) |  | Không |  | Tình trạng máy khi nhận lại |
| conSeal | BIT(1) |  | Không | Mặc định 0 | Máy còn niêm phong của hãng khi khách yêu cầu đổi trả |
| phiKhauTru | BIGINT |  | Không | CHECK phiKhauTru >= 0 AND soTienHoan >= 0; Mặc định 0 | Phí khấu trừ khi đổi trả |
| soTienHoan | BIGINT |  | Không | CHECK phiKhauTru >= 0 AND soTienHoan >= 0; Mặc định 0 | Số tiền hoàn cho khách |
| laNgoaiLe | BIT(1) |  | Không | Mặc định 0 | Yêu cầu ngoài quy định, phải xin ý kiến chủ |
| ghiChuYKienChu | VARCHAR(255) |  | Có |  | Ý kiến của chủ cửa hàng với trường hợp ngoại lệ |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('CHO_DUYET','DA_DUYET','TU_CHOI','HOAN_TAT'); Mặc định 'CHO_DUYET' | Trạng thái |
| maNhanVienTiepNhan | BIGINT | FK → NhanVien | Không |  | Nhân viên bán hàng tiếp nhận |
| maNguoiDuyet | BIGINT | FK → NhanVien | Có |  | Nhân viên duyệt |
| ngayDuyet | DATETIME |  | Có |  | Thời điểm duyệt |
| lyDoTuChoi | VARCHAR(255) |  | Có |  | Lý do từ chối yêu cầu |
| ngayNhanMay | DATETIME |  | Có |  | Thời điểm cửa hàng nhận lại máy của khách |
| maNhanVienNhanMay | BIGINT | FK → NhanVien | Có |  | Nhân viên bán hàng nhận lại máy |
| cachHoanTien | VARCHAR(30) |  | Có |  | Cách hoàn tiền (tiền mặt, chuyển khoản, qua cổng) |
| ngayHoanTien | DATETIME |  | Có |  | Thời điểm kế toán hoàn tiền |
| maKeToanHoan | BIGINT | FK → NhanVien | Có |  | Kế toán hoàn tiền |
| loiKhiChayThu | BIT(1) |  | Không | Mặc định 0 | Yêu cầu đổi máy tự tạo do máy lỗi khi chạy thử lúc lắp |

## G5 · Kho, nhà cung cấp, bảo hành


### NhaCungCap

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maNhaCungCap | BIGINT | PK | Không | Tự tăng | Mã nhà cung cấp |
| tenNhaCungCap | VARCHAR(150) |  | Không | UNIQUE | Tên nhà cung cấp |
| soDienThoai | VARCHAR(15) |  | Không |  | Số điện thoại |
| email | VARCHAR(100) |  | Có |  | Địa chỉ email |
| diaChi | VARCHAR(255) |  | Có |  | Địa chỉ |
| dangHopTac | BIT(1) |  | Không | Mặc định 1 | Cửa hàng còn hợp tác với nhà cung cấp |
| maNguoiCapNhat | BIGINT | FK → NhanVien | Có |  | Người sửa thông tin nhà cung cấp gần nhất |
| ngayCapNhat | DATETIME |  | Có |  | Thời điểm sửa thông tin nhà cung cấp gần nhất |

### DonDatHangNCC

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDonDat | BIGINT | PK | Không | Tự tăng | Mã đơn đặt hàng |
| maNhaCungCap | BIGINT | FK → NhaCungCap | Không |  | Mã nhà cung cấp |
| ngayLap | DATETIME |  | Không |  | Thời điểm lập |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('DE_XUAT','DA_GUI','DA_NHAN','DA_HUY'); Mặc định 'DE_XUAT' | Trạng thái |
| maNguoiLap | BIGINT | FK → NhanVien | Không |  | Thủ kho lập đề xuất |
| maNguoiGui | BIGINT | FK → NhanVien | Có |  | Quản lý gửi đơn cho nhà cung cấp |
| ghiChu | VARCHAR(255) |  | Có |  | Ghi chú |
| ngayGiaoDuKien | DATE |  | Có |  | Ngày nhà cung cấp dự kiến giao (không trước ngày lập) |
| yKienChu | VARCHAR(255) |  | Có |  | Ý kiến của chủ cửa hàng về đơn đặt |
| lyDoHuy | VARCHAR(255) |  | Có |  | Lý do huỷ đơn đặt |
| maDonHangKhach | BIGINT | FK → DonHang | Có |  | Đơn của khách mà đơn đặt nhập hàng về để giao |

### ChiTietDonDatHangNCC

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maDonDat | BIGINT | PK, FK → DonDatHangNCC | Không | Xoá dây chuyền | Mã đơn đặt hàng |
| maSanPham | BIGINT | PK, FK → SanPham | Không |  | Mã mẫu máy |
| soLuong | INT |  | Không | CHECK soLuong > 0 | Số lượng |

### PhieuNhap

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuNhap | BIGINT | PK | Không | Tự tăng | Mã phiếu nhập |
| maNhaCungCap | BIGINT | FK → NhaCungCap | Không |  | Mã nhà cung cấp |
| maDonDat | BIGINT | FK → DonDatHangNCC | Có |  | Mã đơn đặt hàng |
| soHoaDonNCC | VARCHAR(30) |  | Có |  | Số hoá đơn của nhà cung cấp |
| ngayNhap | DATETIME |  | Không |  | Thời điểm nhập kho |
| maThuKho | BIGINT | FK → NhanVien | Không |  | Thủ kho lập phiếu |
| ghiChu | VARCHAR(255) |  | Có |  | Ghi chú |
| nguoiGiao | VARCHAR(60) |  | Có |  | Họ tên người giao hàng của nhà cung cấp (mẫu 01-VT) |
| ngayHoaDon | DATE |  | Có |  | Ngày trên hoá đơn của nhà cung cấp |

### ChiTietPhieuNhap

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maChiTietNhap | BIGINT | PK | Không | Tự tăng | Dòng phiếu nhập đã nhập chiếc máy |
| maPhieuNhap | BIGINT | FK → PhieuNhap | Không |  | Mã phiếu nhập |
| maSanPham | BIGINT | FK → SanPham | Không |  | Mã mẫu máy |
| soLuongChungTu | INT |  | Không | CHECK soLuongChungTu > 0 AND soLuongThucNhap >= 0 | Số lượng theo chứng từ (mẫu 01-VT) |
| soLuongThucNhap | INT |  | Không | CHECK soLuongChungTu > 0 AND soLuongThucNhap >= 0 | Số lượng thực nhập (mẫu 01-VT) |
| donGiaNhap | BIGINT |  | Không | CHECK donGiaNhap > 0 | Đơn giá nhập của mẫu máy trên phiếu nhập |

### SanPhamSerial

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| soSerial | VARCHAR(50) | PK | Không |  | Số serial hãng in trên chiếc máy |
| maSanPham | BIGINT | FK → SanPham | Không |  | Mã mẫu máy |
| maChiTietNhap | BIGINT | FK → ChiTietPhieuNhap | Không |  | Dòng phiếu nhập đã nhập chiếc máy |
| ngayNhap | DATETIME |  | Không |  | Thời điểm nhập kho |
| ngayBan | DATETIME |  | Có |  | Ngày bán (giao xong), mốc tính bảo hành và đổi trả |
| maDonHangBan | BIGINT | FK → DonHang | Có |  | Đơn hàng đã bán chiếc máy |
| trangThai | VARCHAR(25) |  | Không | CHECK trangThai IN ('TRONG_KHO','DA_XUAT','DA_BAN','DANG_BAO_HANH','TRA_VE_KHO','LOI_CHO_GUI_HANG','DANG_GUI_HANG','DA_TRA_NCC','DA_LOAI_BO'); Mặc định 'TRONG_KHO' | Trạng thái |

### PhieuXuat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuXuat | BIGINT | PK | Không | Tự tăng | Mã phiếu xuất |
| maDonHang | BIGINT | FK → DonHang | Không |  | Mã đơn hàng |
| ngayXuat | DATETIME |  | Không |  | Thời điểm xuất kho |
| lyDoXuat | VARCHAR(100) |  | Không |  | Lý do xuất kho |
| maThuKho | BIGINT | FK → NhanVien | Không |  | Thủ kho lập phiếu |

### DongPhieuXuat

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuXuat | BIGINT | PK, FK → PhieuXuat | Không |  | Mã phiếu xuất |
| maSanPham | BIGINT | PK, FK → SanPham | Không |  | Mã mẫu máy |
| soLuongYeuCau | INT |  | Không | CHECK soLuongYeuCau > 0 AND soLuongThucXuat >= 0 AND soLuongThucXuat <= soLuongYeuCau | Số lượng phải xuất theo đơn (mẫu 02-VT) |
| soLuongThucXuat | INT |  | Không | CHECK soLuongYeuCau > 0 AND soLuongThucXuat >= 0 AND soLuongThucXuat <= soLuongYeuCau | Số lượng thực xuất (mẫu 02-VT) |

### PhieuBaoHanh

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieu | BIGINT | PK | Không | Tự tăng | Mã phiếu tiếp nhận bảo hành |
| soSerial | VARCHAR(50) | FK → SanPhamSerial | Không |  | Số serial hãng in trên chiếc máy |
| hoTenKhach | VARCHAR(100) |  | Không |  | Họ tên khách mang máy tới bảo hành |
| soDienThoaiKhach | VARCHAR(15) |  | Không |  | Số điện thoại khách bảo hành |
| ngayNhan | DATETIME |  | Không |  | Thời điểm tiếp nhận máy |
| moTaLoi | VARCHAR(500) |  | Không |  | Mô tả lỗi khách báo |
| tinhTrangBenNgoai | VARCHAR(255) |  | Không |  | Tình trạng bên ngoài của máy khi nhận |
| ngayHenTra | DATE |  | Không |  | Ngày hẹn trả máy cho khách |
| lanThu | INT |  | Không | CHECK lanThu >= 1 | Lần bảo hành thứ mấy của chiếc máy |
| ngayGuiHang | DATETIME |  | Có |  | Ngày gửi máy cho trung tâm bảo hành hãng |
| ngayNhanTuHang | DATETIME |  | Có |  | Ngày nhận máy về từ hãng |
| ngayTraKhach | DATETIME |  | Có |  | Ngày trả máy cho khách |
| ketQua | VARCHAR(255) |  | Có |  | Kết quả sửa chữa của hãng |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('DA_TIEP_NHAN','DA_GUI_HANG','DA_NHAN_VE','DA_TRA_KHACH'); Mặc định 'DA_TIEP_NHAN' | Trạng thái |
| maNhanVien | BIGINT | FK → NhanVien | Không |  | Mã nhân viên |
| loaiXuLy | VARCHAR(15) |  | Không | CHECK loaiXuLy IN ('GUI_HANG','LAP_DAT','TAI_NHA'); Mặc định 'GUI_HANG' | Cách xử lý bảo hành: gửi hãng, lỗi do lắp đặt, bảo hành tại nhà |
| coPhi | BIT(1) |  | Không | Mặc định 0 | Bảo hành có thu phí (hết hạn hoặc lỗi do người dùng) |
| hanBaoHanhMoi | DATE |  | Có |  | Hạn bảo hành sau khi trả khách (hạn gốc cộng số ngày máy ở hãng) |

### PhieuGuiMayLoi

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuGui | BIGINT | PK | Không | Tự tăng | Mã phiếu gửi máy lỗi |
| soSerial | VARCHAR(50) | FK → SanPhamSerial | Không |  | Số serial hãng in trên chiếc máy |
| maNhaCungCap | BIGINT | FK → NhaCungCap | Có |  | Nhà cung cấp nhận máy (khi đổi với nhà cung cấp) |
| noiNhan | VARCHAR(150) |  | Không |  | Nơi nhận máy lỗi: trung tâm bảo hành hãng hoặc nhà cung cấp |
| ngayGui | DATETIME |  | Không |  | Thời điểm gửi máy đi |
| maNguoiGui | BIGINT | FK → NhanVien | Không |  | Thủ kho gửi máy |
| ngayNhanVe | DATETIME |  | Có |  | Thời điểm nhận máy về |
| maNguoiNhan | BIGINT | FK → NhanVien | Có |  | Thủ kho nhận máy về |
| ketQua | VARCHAR(20) |  | Có | CHECK ketQua IS NULL OR ketQua IN ('SUA_XONG','DOI_MAY_MOI','KHONG_SUA_DUOC') | Kết quả: sửa xong, đổi máy mới, không sửa được |
| soSerialMoi | VARCHAR(50) | FK → SanPhamSerial | Có |  | Serial máy mới hãng đổi cho |
| ghiChu | VARCHAR(255) |  | Có |  | Ghi chú |
| trangThai | VARCHAR(15) |  | Không | CHECK trangThai IN ('DANG_GUI','DA_NHAN_VE'); Mặc định 'DANG_GUI' | Trạng thái |

### PhienKiemKe

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhien | BIGINT | PK | Không | Tự tăng | Mã phiên kiểm kê |
| thoiDiem | DATETIME |  | Không |  | Thời điểm ghi |
| maNguoiLap | BIGINT | FK → NhanVien | Không |  | Thủ kho hoặc quản lý lưu phiên |
| ghiChu | VARCHAR(255) |  | Có |  | Ghi chú |

### ChiTietKiemKe

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhien | BIGINT | PK, FK → PhienKiemKe | Không | Xoá dây chuyền | Phiên kiểm kê |
| maSanPham | BIGINT | PK, FK → SanPham | Không |  | Mã mẫu máy |
| soHeThong | INT |  | Không | CHECK soHeThong >= 0 AND soThucTe >= 0 | Số máy Trong kho theo hệ thống lúc kiểm |
| soThucTe | INT |  | Không | CHECK soHeThong >= 0 AND soThucTe >= 0 | Số máy đếm được thực tế |

### PhieuDieuChinh

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maPhieuDieuChinh | BIGINT | PK | Không | Tự tăng | Mã phiếu điều chỉnh |
| loai | VARCHAR(20) |  | Không | CHECK loai IN ('DIEU_CHINH_NHAP','HAO_HUT') | Loại: điều chỉnh phiếu nhập hay biên bản hao hụt |
| maPhieuNhap | BIGINT | FK → PhieuNhap | Có |  | Phiếu nhập gốc được điều chỉnh |
| maPhien | BIGINT | FK → PhienKiemKe | Có |  | Phiên kiểm kê sinh ra biên bản hao hụt |
| lyDo | VARCHAR(255) |  | Không |  | Lý do |
| ngayLap | DATETIME |  | Không |  | Thời điểm lập |
| maNguoiLap | BIGINT | FK → NhanVien | Không |  | Thủ kho lập phiếu |

### ChiTietDieuChinh

| Cột | Kiểu | Khoá | Null | Ràng buộc | Ý nghĩa |
|---|---|---|---|---|---|
| maChiTietDieuChinh | BIGINT | PK | Không | Tự tăng | Mã dòng điều chỉnh |
| maPhieuDieuChinh | BIGINT | FK → PhieuDieuChinh | Không | UNIQUE (cùng soSerial) | Mã phiếu điều chỉnh |
| soSerial | VARCHAR(50) | FK → SanPhamSerial | Không | UNIQUE (cùng maPhieuDieuChinh) | Số serial hãng in trên chiếc máy |
| thaoTac | VARCHAR(10) |  | Không | CHECK thaoTac IN ('THEM','BO') | Thêm hay bỏ serial |
