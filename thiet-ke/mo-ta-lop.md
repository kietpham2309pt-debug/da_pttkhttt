# Bảng mô tả lớp

Sinh từ cùng nguồn với lớp thực thể của website, nên luôn khớp sơ đồ lớp và CSDL. Thuộc tính tham chiếu (mối kết hợp) ghi ở cột Kiểu bằng tên lớp.


## G1 · Quản trị hệ thống


### VaiTro

Vai trò trên website (khách hàng, nhân viên bán hàng, thủ kho, nhân viên giao hàng – kỹ thuật, quản lý cửa hàng, kế toán, quản trị hệ thống).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maVaiTro | String | Mã vai trò |
| tenVaiTro | String | Tên vai trò |

### TaiKhoan

Tài khoản đăng nhập của nhân viên hoặc khách hàng; một tài khoản kiêm được nhiều vai.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maTaiKhoan | long | Mã tài khoản |
| tenDangNhap | String | Tên đăng nhập, duy nhất |
| matKhau | String | Mật khẩu đã băm (BCrypt) |
| trangThai | TrangThaiTaiKhoan | Trạng thái |
| ngayTao | LocalDateTime | Thời điểm tạo |
| soLanSaiLienTiep | int | Số lần nhập sai mật khẩu liên tiếp |
| khoaDenLuc | LocalDateTime | Thời điểm hết tạm khoá đăng nhập |
| phaiDoiMatKhau | boolean | Phải đổi mật khẩu ở lần đăng nhập tới |
| vaiTro | Set<VaiTro> | Danh sách VaiTro liên quan |

Phương thức: `kiemTraMatKhau(matKhau : String)` → boolean; `khoa()` → void; `moKhoa()` → void; `ghiSaiMatKhau()` → void; `doiMatKhau(matKhauMoi : String)` → void; `coVai(maVaiTro : String)` → boolean.

### NhanVien

Người làm việc trong cửa hàng giả định; ghi người thực hiện từng nghiệp vụ.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maNhanVien | long | Mã nhân viên |
| hoTen | String | Họ tên |
| soDienThoai | String | Số điện thoại |
| taiKhoan | TaiKhoan | Mã tài khoản |

Phương thức: `capNhatThongTin(hoTen : String, soDienThoai : String)` → void.

### LichSuSerial

Mỗi lần một chiếc máy đổi trạng thái (ghi ở `SerialBUS.doiTrangThai`), nguồn của báo cáo nhập – xuất – tồn (UC-HT-05).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maLichSu | long | Mã dòng lịch sử |
| serial | SanPhamSerial | Số serial hãng in trên chiếc máy |
| trangThaiCu | TrangThaiSerial | Trạng thái trước khi đổi |
| trangThaiMoi | TrangThaiSerial | Trạng thái sau khi đổi |
| thoiDiem | LocalDateTime | Thời điểm chiếc máy đổi trạng thái |

### PhienTuVan

Một cuộc nhắn tin tư vấn của một khách (khách hàng theo tài khoản, khách vãng lai theo mã ở cookie) (UC-MH-09, UC-HT-08).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhien | long | Mã phiên tư vấn |
| khachHang | KhachHang | Khách hàng đã đăng nhập (rỗng với khách vãng lai) |
| maPhienKhach | String | Mã ngẫu nhiên lưu ở cookie của khách vãng lai, duy nhất |
| hoTenKhach | String | Họ tên khách để lại trong khung chat |
| soDienThoai | String | Số điện thoại |
| trangThai | TrangThaiPhienTuVan | Trạng thái |
| nhanVien | NhanVien | Nhân viên đang nhận phiên |
| soChuaDocNhanVien | int | Số tin của khách nhân viên chưa đọc |
| soChuaDocKhach | int | Số tin trả lời khách chưa đọc |
| ngayTao | LocalDateTime | Thời điểm tạo |
| capNhatLuc | LocalDateTime | Thời điểm có tin mới nhất |

Phương thức: `guiTin(nguoiGui : NguoiGuiTin, noiDung : String)` → TinNhanTuVan; `nhanVienNhan(nv : NhanVien)` → void; `ketThuc()` → void.

### TinNhanTuVan

Một tin trong phiên tư vấn: của khách, nhân viên, trợ lý tự động hoặc thông báo hệ thống.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maTinNhan | long | Mã tin nhắn |
| phien | PhienTuVan | Phiên tư vấn chứa tin |
| nguoiGui | NguoiGuiTin | Bên gửi tin: khách, nhân viên, trợ lý tự động, hệ thống |
| nhanVien | NhanVien | Nhân viên gửi tin (khi bên gửi là nhân viên) |
| noiDung | String | Nội dung |
| thoiDiem | LocalDateTime | Thời điểm ghi |

## G2 · Sản phẩm và khuyến mãi


### DanhMuc

Nhóm hàng: bếp điện từ, bếp hồng ngoại, máy hút mùi, máy rửa chén, lò nướng, lò vi sóng.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maDanhMuc | String | Mã danh mục |
| tenDanhMuc | String | Tên danh mục |
| thuTu | int | Thứ tự hiển thị |

Phương thức: `coSanPham()` → boolean.

### ThuongHieu

Hãng sản xuất.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maThuongHieu | long | Mã thương hiệu |
| tenThuongHieu | String | Tên thương hiệu |
| xuatXu | String | Xuất xứ thương hiệu |

### SanPham

Một mẫu máy (thông tin, giá, thời hạn bảo hành). Khác với chiếc máy cụ thể `SanPhamSerial`.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maSanPham | long | Mã mẫu máy |
| tenSanPham | String | Tên mẫu máy |
| model | String | Mã model của hãng, duy nhất |
| danhMuc | DanhMuc | Mã danh mục |
| thuongHieu | ThuongHieu | Mã thương hiệu |
| giaBan | long | Giá bán hiện tại (đã gồm VAT) |
| giaNiemYet | long | Giá niêm yết của hãng |
| thoiHanBaoHanh | int | Thời hạn bảo hành (tháng) |
| canLapDat | boolean | Có cần lắp đặt tận nơi hay không |
| moTa | String | Mô tả chi tiết |
| anh | String | Đường dẫn ảnh đại diện của mẫu máy |
| nhanNangLuong | String | Nhãn năng lượng của mẫu máy (số sao), hiện ở trang chi tiết |
| trangThai | TrangThaiSanPham | Trạng thái |
| ngayTao | LocalDateTime | Thời điểm tạo |
| tonToiThieu | int | Tồn tối thiểu riêng của mẫu máy; 0 là không theo dõi |
| thongSo | List<ThongSoKyThuat> | Danh sách ThongSoKyThuat liên quan |

Phương thức: `capNhatGia(giaMoi : long, lyDo : String, nhanVien : NhanVien)` → LichSuGia; `moBan()` → void; `ngungBan()` → void; `soMayTrongKho()` → int; `giaSauKhuyenMai()` → long; `duoiTonToiThieu()` → boolean.

### ThongSoKyThuat

Một dòng thông số của mẫu máy (công suất, kích thước khoét đá…), dùng để lọc và so sánh.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maThongSo | long | Mã thông số |
| sanPham | SanPham | Mã mẫu máy |
| tenThongSo | String | Tên thông số kỹ thuật |
| giaTri | String | Giá trị thông số |

### LichSuGia

Mỗi lần đổi giá: ai đổi, giá cũ, giá mới, lý do, có dưới giá nhập không (YC-SP-09, YC-HT-05).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maLichSu | long | Mã dòng lịch sử |
| sanPham | SanPham | Mã mẫu máy |
| giaCu | long | Giá trước khi đổi |
| giaMoi | long | Giá sau khi đổi |
| lyDo | String | Lý do |
| duoiGiaNhap | boolean | Giá mới thấp hơn giá nhập gần nhất |
| thoiDiem | LocalDateTime | Thời điểm ghi |
| nhanVien | NhanVien | Mã nhân viên |

### KhuyenMai

Chương trình giảm theo sản phẩm hoặc mã giảm giá; mỗi đơn áp tối đa một mã.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maKhuyenMai | long | Mã khuyến mãi |
| tenKhuyenMai | String | Tên chương trình khuyến mãi |
| loai | LoaiKhuyenMai | Loại |
| maCode | String | Mã giảm giá khách nhập, duy nhất |
| kieuGiam | KieuGiam | Kiểu giảm: phần trăm hay số tiền |
| mucGiam | long | Mức giảm (phần trăm hoặc số tiền) |
| giamToiDa | long | Số tiền giảm tối đa với kiểu giảm phần trăm |
| donToiThieu | long | Giá trị đơn tối thiểu để áp mã giảm giá |
| quaTang | String | Quà tặng kèm |
| ngayBatDau | LocalDate | Ngày bắt đầu áp dụng |
| ngayKetThuc | LocalDate | Ngày kết thúc áp dụng |
| soLuotToiDa | int | Số lượt dùng tối đa của mã |
| soLuotDaDung | int | Số lượt mã đã được dùng |
| trangThai | TrangThaiKhuyenMai | Trạng thái |
| nguoiTao | NhanVien | Nhân viên tạo |
| thuongHieu | ThuongHieu | Mã thương hiệu |
| sanPham | Set<SanPham> | Danh sách SanPham liên quan |

Phương thức: `conHieuLuc(ngay : LocalDate)` → boolean; `tinhTienGiam(tienHang : long)` → long; `tamDung()` → void; `tangLuotDung()` → void.

### DanhGia

Đánh giá của khách đã nhận hàng cho một mẫu máy trong một đơn.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maDanhGia | long | Mã đánh giá |
| sanPham | SanPham | Mã mẫu máy |
| khachHang | KhachHang | Mã khách hàng |
| donHang | DonHang | Mã đơn hàng |
| soSao | int | Số sao đánh giá (1–5) |
| noiDung | String | Nội dung |
| ngayDanhGia | LocalDateTime | Ngày đánh giá |

## G3 · Mua hàng và thanh toán


### KhachHang

Khách đã đăng ký tài khoản. Khách vãng lai không có bản ghi này.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maKhachHang | long | Mã khách hàng |
| hoTen | String | Họ tên |
| soDienThoai | String | Số điện thoại |
| email | String | Địa chỉ email |
| ngayDangKy | LocalDateTime | Ngày đăng ký tài khoản |
| taiKhoan | TaiKhoan | Mã tài khoản |

Phương thức: `capNhatHoSo(hoTen : String, email : String)` → void; `diaChiMacDinh()` → DiaChiGiaoHang.

### DiaChiGiaoHang

Sổ địa chỉ của khách hàng đã đăng ký.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maDiaChi | long | Mã địa chỉ |
| khachHang | KhachHang | Mã khách hàng |
| hoTenNguoiNhan | String | Họ tên người nhận hàng |
| soDienThoai | String | Số điện thoại |
| diaChi | String | Địa chỉ |
| quanHuyen | String | Quận, huyện của địa chỉ |
| tinhThanh | String | Tỉnh, thành phố của địa chỉ |
| khuVuc | KhuVucGiao | Khu vực giao của địa chỉ, quyết định phí giao |
| noiThanh | boolean | Giao trong nội thành (cửa hàng tự giao) |
| macDinh | boolean | Địa chỉ mặc định |

Phương thức: `datMacDinh()` → void.

### KhuVucGiao

Khu vực giao hàng và phí giao, mức miễn phí của khu vực; quản lý sửa ở UC-DH-07, dùng khi đặt hàng (UC-MH-04).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maKhuVuc | String | Mã khu vực giao |
| tenKhuVuc | String | Tên khu vực giao |
| moTa | String | Các tỉnh, thành thuộc khu vực |
| noiThanh | boolean | Khu vực cửa hàng tự giao (nội thành) |
| phiGiao | long | Phí giao của khu vực |
| mienPhiTu | long | Giá trị đơn (sau giảm) từ mức này thì miễn phí giao; rỗng là không miễn |
| thuTu | int | Thứ tự hiển thị |

Phương thức: `tinhPhiGiao(giaTriDon : long)` → long.

### DonHang

Một lần mua của khách (kể cả khách vãng lai), mang trạng thái đơn và trạng thái thanh toán.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maDonHang | long | Mã đơn hàng |
| khachHang | KhachHang | Mã khách hàng |
| hoTenNguoiNhan | String | Họ tên người nhận hàng |
| soDienThoaiNhan | String | Số điện thoại người nhận, dùng tra đơn |
| email | String | Địa chỉ email |
| diaChiGiao | String | Địa chỉ giao hàng của đơn |
| noiThanh | boolean | Giao trong nội thành (cửa hàng tự giao) |
| canLapDat | boolean | Có cần lắp đặt tận nơi hay không |
| ngayDat | LocalDateTime | Thời điểm đặt hàng |
| ngayHoanThanh | LocalDateTime | Thời điểm đơn hoàn thành, mốc tính doanh thu |
| tienHang | long | Tổng tiền hàng |
| tienGiam | long | Tiền giảm do khuyến mãi |
| phiGiao | long | Phí giao hàng |
| phiLapDat | long | Phí lắp đặt |
| tongTien | long | Tổng tiền phải trả |
| tienCoc | long | Tiền cọc đã thu hoặc phải thu |
| phuongThucThanhToan | PhuongThucThanhToan | Cách khách chọn trả tiền |
| trangThaiThanhToan | TrangThaiThanhToan | Trạng thái thanh toán của đơn |
| trangThai | TrangThaiDonHang | Trạng thái |
| khuyenMai | KhuyenMai | Mã khuyến mãi |
| nhanVienDuyet | NhanVien | Nhân viên bán hàng xác nhận đơn |
| ghiChu | String | Ghi chú |
| lyDoHuy | String | Lý do huỷ đơn |
| soHoaDon | String | Số hoá đơn điện tử đã phát hành |
| dongYXuLyDuLieu | boolean | Khách đồng ý xử lý dữ liệu để giao hàng, bảo hành |
| dongYQuangCao | boolean | Khách đồng ý nhận quảng cáo (không tích sẵn) |
| chiTiet | List<ChiTietDonHang> | Danh sách ChiTietDonHang liên quan |

Phương thức: `tinhTongTien()` → long; `tinhTienCoc()` → long; `doiTrangThai(moi : TrangThaiDonHang, nhanVien : NhanVien)` → void; `huy(lyDo : String)` → void; `apKhuyenMai(km : KhuyenMai)` → void.

### ChiTietDonHang

Một dòng mẫu máy trong đơn, giữ đơn giá và tên lúc bán.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maChiTiet | long | Mã dòng chi tiết |
| donHang | DonHang | Mã đơn hàng |
| sanPham | SanPham | Mã mẫu máy |
| tenSanPhamLucBan | String | Tên mẫu máy lúc bán (giữ nguyên khi tên đổi) |
| soLuong | int | Số lượng |
| donGia | long | Đơn giá lúc đặt (không đổi khi giá bán đổi) |

Phương thức: `thanhTien()` → long.

### GiaoDichThanhToan

Một lần thu cọc, thu tiền hoặc hoàn tiền qua cổng thanh toán hoặc tại cửa hàng.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maGiaoDich | long | Mã giao dịch |
| donHang | DonHang | Mã đơn hàng |
| loai | LoaiGiaoDich | Loại |
| soTien | long | Số tiền |
| phuongThuc | String | Cách trả tiền của giao dịch |
| maGiaoDichCong | String | Mã giao dịch cổng thanh toán trả về, chống ghi trùng |
| trangThai | TrangThaiGiaoDich | Trạng thái |
| thoiDiem | LocalDateTime | Thời điểm ghi |

### YeuThich

Một mẫu máy trong danh sách yêu thích của khách hàng (UC-MH-10).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| khachHang | KhachHang | Thuộc khoá: KhachHang |
| sanPham | SanPham | Thuộc khoá: SanPham |
| ngayThem | LocalDateTime | Thời điểm khách thêm mẫu máy vào danh sách yêu thích |

### LanDongY

Một lần khách đồng ý điều khoản, điều kiện giao dịch, xử lý dữ liệu hoặc nhận tin (UC-MH-01, UC-MH-04).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maLanDongY | long | Mã lần đồng ý |
| mucDich | MucDichDongY | Mục đích khách đồng ý (điều khoản, điều kiện giao dịch, xử lý dữ liệu, nhận tin khuyến mãi) |
| khachHang | KhachHang | Khách hàng đồng ý (rỗng nếu là khách vãng lai) |
| donHang | DonHang | Đơn hàng kèm lần đồng ý (nếu đồng ý lúc đặt hàng) |
| thoiDiem | LocalDateTime | Thời điểm đồng ý |

## G4 · Đơn hàng, giao lắp, đổi trả


### LichSuTrangThaiDon

Mỗi lần đơn đổi trạng thái: từ, sang, ai, lúc nào.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maLichSu | long | Mã dòng lịch sử |
| donHang | DonHang | Mã đơn hàng |
| trangThaiCu | TrangThaiDonHang | Trạng thái trước khi đổi |
| trangThaiMoi | TrangThaiDonHang | Trạng thái sau khi đổi |
| thoiDiem | LocalDateTime | Thời điểm ghi |
| nhanVien | NhanVien | Mã nhân viên |
| ghiChu | String | Ghi chú |

### PhieuGiaoHang

Lịch giao, lắp hoặc khảo sát cho một đơn: người phụ trách hoặc đơn vị vận chuyển, ngày giờ hẹn, kết quả, tiền thu khi giao.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuGiao | long | Mã phiếu giao hàng |
| donHang | DonHang | Mã đơn hàng |
| loaiViec | LoaiViecGiao | Loại việc: giao, giao kèm lắp, khảo sát |
| nhanVienGiao | NhanVien | Nhân viên giao hàng – kỹ thuật |
| donViVanChuyen | String | Tên đơn vị vận chuyển (đơn đi tỉnh) |
| maVanDon | String | Mã vận đơn của đơn vị vận chuyển |
| ngayHen | LocalDate | Ngày hẹn giao, lắp |
| gioBatDau | LocalTime | Giờ bắt đầu khung hẹn |
| gioKetThuc | LocalTime | Giờ kết thúc khung hẹn |
| lyDoTrungLich | String | Lý do vẫn xếp khi trùng giờ |
| trangThai | TrangThaiPhieuGiao | Trạng thái |
| lyDoKhongThanhCong | String | Lý do giao không thành công |
| tienThuKhiGiao | long | Tiền nhân viên thu khi giao |
| keToanXacNhan | NhanVien | Kế toán xác nhận tiền thu |
| thoiDiemXacNhanTien | LocalDateTime | Thời điểm kế toán xác nhận đã nhận tiền |
| nguoiPhanCong | NhanVien | Quản lý phân công |
| nhanVienDiCung | NhanVien | Nhân viên đi cùng (lắp đặt cần hai người) |
| ketQuaKhaoSat | String | Kết quả khảo sát chỗ lắp đặt |
| sanSangLap | boolean | Chỗ lắp đặt đã sẵn sàng sau khảo sát |
| khoanLech | KhoanLechTienThu | Khoản lệch tiền thu gắn với lần xác nhận (nếu có) |

Phương thức: `trungLichVoi(khac : PhieuGiaoHang)` → boolean; `baoDaGiao(tienThu : long)` → void; `baoKhongThanhCong(lyDo : String)` → void; `xacNhanTienThu(keToan : NhanVien)` → void; `ghiKhaoSat(ketQua : String, sanSangLap : boolean)` → void; `doiLich(ngay : LocalDate, lyDo : String, nv : NhanVien)` → LichSuDoiLich.

### LichSuDoiLich

Mỗi lần đổi lịch một phiếu giao: lịch cũ, người phụ trách cũ, người đổi, lý do (UC-DH-02).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maLichSu | long | Mã dòng lịch sử |
| phieuGiao | PhieuGiaoHang | Mã phiếu giao hàng |
| thoiDiem | LocalDateTime | Thời điểm ghi |
| nguoiDoi | NhanVien | Nhân viên đổi lịch |
| ngayHenCu | LocalDate | Ngày hẹn trước khi đổi lịch |
| gioBatDauCu | LocalTime | Giờ bắt đầu trước khi đổi lịch |
| gioKetThucCu | LocalTime | Giờ kết thúc trước khi đổi lịch |
| nhanVienGiaoCu | NhanVien | Nhân viên phụ trách trước khi đổi lịch |
| nhanVienDiCungCu | NhanVien | Nhân viên đi cùng trước khi đổi lịch |
| donViVanChuyenCu | String | Đơn vị vận chuyển trước khi đổi lịch |
| lyDo | String | Lý do |

### KhoanLechTienThu

Khoản chênh giữa tiền phải thu và tiền kế toán nhận, chờ quản lý xem và xử lý (UC-DH-04).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maKhoanLech | long | Mã khoản lệch |
| thoiDiem | LocalDateTime | Thời điểm kế toán ghi nhận khoản lệch |
| keToan | NhanVien | Kế toán ghi nhận |
| tongPhaiThu | long | Tổng tiền phải thu theo các phiếu giao được xác nhận |
| soTienNhan | long | Số tiền kế toán thực nhận |
| soTienLech | long | Số tiền lệch (thực nhận trừ phải thu, khác 0) |
| ghiChu | String | Giải thích của kế toán |
| quanLyXem | NhanVien | Quản lý đã xem khoản lệch |
| thoiDiemXem | LocalDateTime | Thời điểm quản lý ghi đã xem, đã xử lý |
| ghiChuQuanLy | String | Cách quản lý đã xử lý khoản lệch |

Phương thức: `ghiDaXem(quanLy : NhanVien, ghiChu : String)` → void.

### PhieuLapDat

Biên bản lắp đặt: kết quả chạy thử, phát sinh, phí, chữ ký khách.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuLapDat | long | Mã biên bản lắp đặt |
| phieuGiao | PhieuGiaoHang | Mã phiếu giao hàng |
| ketQuaChayThu | String | Kết quả chạy thử sau khi lắp |
| tinhTrangCongTrinh | String | Tình trạng chỗ lắp đặt |
| phatSinh | String | Việc, vật tư phát sinh khi lắp |
| phiLapDat | long | Phí lắp đặt |
| phiVatTu | long | Phí vật tư phát sinh |
| khachDaKy | boolean | Khách đã ký biên bản |
| ngayLap | LocalDateTime | Thời điểm lập |
| phiPhatSinh | long | Phí vật tư, công việc phát sinh ngoài bảng giá |
| chiTiet | List<ChiTietLapDat> | Danh sách ChiTietLapDat liên quan |
| may | Set<SanPhamSerial> | Danh sách SanPhamSerial liên quan |

Phương thức: `tongPhi()` → long.

### ChiTietLapDat

Một dòng công lắp hoặc vật tư trong biên bản lắp đặt, giữ đơn giá lúc lập (UC-DH-05).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maChiTiet | long | Mã dòng chi tiết |
| phieuLapDat | PhieuLapDat | Mã biên bản lắp đặt |
| mucLapDat | BangGiaLapDat | Mục trong bảng giá lắp đặt |
| soLuong | int | Số lượng công hoặc vật tư đã dùng |
| donGia | long | Đơn giá của mục lúc lập biên bản |

Phương thức: `thanhTien()` → long.

### BangGiaLapDat

Bảng giá công lắp và vật tư do quản lý cửa hàng duy trì (UC-DH-08).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maMuc | long | Mã mục bảng giá |
| tenMuc | String | Tên mục công lắp hoặc vật tư, duy nhất |
| loai | LoaiMucLapDat | Loại mục: công lắp hay vật tư |
| donVi | String | Đơn vị tính |
| donGia | long | Đơn giá hiện hành của mục |
| dangDung | boolean | Mục còn được dùng khi lập biên bản lắp đặt |

Phương thức: `ngungDung()` → void.

### YeuCauDoiTra

Yêu cầu đổi máy hoặc trả hàng của khách, người duyệt, số tiền hoàn.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maYeuCau | long | Mã yêu cầu đổi trả |
| donHang | DonHang | Mã đơn hàng |
| ngayYeuCau | LocalDateTime | Thời điểm khách yêu cầu |
| loaiLyDo | LoaiLyDoDoiTra | Loại lý do đổi trả |
| lyDo | String | Lý do khách nêu |
| hinhThuc | HinhThucDoiTra | Hình thức xử lý: đổi máy hay trả hàng |
| tinhTrangMay | String | Tình trạng máy khi nhận lại |
| conSeal | boolean | Máy còn niêm phong của hãng khi khách yêu cầu đổi trả |
| phiKhauTru | long | Phí khấu trừ khi đổi trả |
| soTienHoan | long | Số tiền hoàn cho khách |
| laNgoaiLe | boolean | Yêu cầu ngoài quy định, phải xin ý kiến chủ |
| ghiChuYKienChu | String | Ý kiến của chủ cửa hàng với trường hợp ngoại lệ |
| trangThai | TrangThaiDoiTra | Trạng thái |
| nhanVienTiepNhan | NhanVien | Nhân viên bán hàng tiếp nhận |
| nguoiDuyet | NhanVien | Nhân viên duyệt |
| ngayDuyet | LocalDateTime | Thời điểm duyệt |
| lyDoTuChoi | String | Lý do từ chối yêu cầu |
| serial | Set<SanPhamSerial> | Danh sách SanPhamSerial liên quan |
| ngayNhanMay | LocalDateTime | Thời điểm cửa hàng nhận lại máy của khách |
| nhanVienNhanMay | NhanVien | Nhân viên bán hàng nhận lại máy |
| cachHoanTien | String | Cách hoàn tiền (tiền mặt, chuyển khoản, qua cổng) |
| ngayHoanTien | LocalDateTime | Thời điểm kế toán hoàn tiền |
| keToanHoan | NhanVien | Kế toán hoàn tiền |
| loiKhiChayThu | boolean | Yêu cầu đổi máy tự tạo do máy lỗi khi chạy thử lúc lắp |

Phương thức: `trongHanDoiTra(ngay : LocalDate)` → boolean; `duyet(quanLy : NhanVien)` → void; `tuChoi(quanLy : NhanVien, lyDo : String)` → void; `nhanMay(nhanVien : NhanVien)` → void; `hoanTien(soTien : long, cachHoan : String, keToan : NhanVien)` → void.

## G5 · Kho, nhà cung cấp, bảo hành


### NhaCungCap

Hãng hoặc nhà phân phối bán hàng cho cửa hàng.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maNhaCungCap | long | Mã nhà cung cấp |
| tenNhaCungCap | String | Tên nhà cung cấp |
| soDienThoai | String | Số điện thoại |
| email | String | Địa chỉ email |
| diaChi | String | Địa chỉ |
| dangHopTac | boolean | Cửa hàng còn hợp tác với nhà cung cấp |
| nguoiCapNhat | NhanVien | Người sửa thông tin nhà cung cấp gần nhất |
| ngayCapNhat | LocalDateTime | Thời điểm sửa thông tin nhà cung cấp gần nhất |
| sanPham | Set<SanPham> | Danh sách SanPham liên quan |

Phương thức: `ngungHopTac()` → void; `ganSanPham(sp : SanPham)` → void.

### DonDatHangNCC

Đề xuất và đơn đặt hàng gửi nhà cung cấp.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maDonDat | long | Mã đơn đặt hàng |
| nhaCungCap | NhaCungCap | Mã nhà cung cấp |
| ngayLap | LocalDateTime | Thời điểm lập |
| trangThai | TrangThaiDonDat | Trạng thái |
| nguoiLap | NhanVien | Thủ kho lập đề xuất |
| nguoiGui | NhanVien | Quản lý gửi đơn cho nhà cung cấp |
| ghiChu | String | Ghi chú |
| ngayGiaoDuKien | LocalDate | Ngày nhà cung cấp dự kiến giao (không trước ngày lập) |
| yKienChu | String | Ý kiến của chủ cửa hàng về đơn đặt |
| lyDoHuy | String | Lý do huỷ đơn đặt |
| donHangKhach | DonHang | Đơn của khách mà đơn đặt nhập hàng về để giao |
| chiTiet | List<ChiTietDonDatHangNCC> | Danh sách ChiTietDonDatHangNCC liên quan |

Phương thức: `guiNhaCungCap(quanLy : NhanVien)` → void; `huy()` → void.

### ChiTietDonDatHangNCC

Một dòng mẫu máy và số lượng trong đơn đặt hàng.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| donDat | DonDatHangNCC | Thuộc khoá: DonDatHangNCC |
| sanPham | SanPham | Thuộc khoá: SanPham |
| soLuong | int | Số lượng |

### PhieuNhap

Phiếu nhập kho theo mẫu 01-VT.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuNhap | long | Mã phiếu nhập |
| nhaCungCap | NhaCungCap | Mã nhà cung cấp |
| donDat | DonDatHangNCC | Mã đơn đặt hàng |
| soHoaDonNCC | String | Số hoá đơn của nhà cung cấp |
| ngayNhap | LocalDateTime | Thời điểm nhập kho |
| thuKho | NhanVien | Thủ kho lập phiếu |
| ghiChu | String | Ghi chú |
| nguoiGiao | String | Họ tên người giao hàng của nhà cung cấp (mẫu 01-VT) |
| ngayHoaDon | LocalDate | Ngày trên hoá đơn của nhà cung cấp |
| chiTiet | List<ChiTietPhieuNhap> | Danh sách ChiTietPhieuNhap liên quan |

Phương thức: `themDong(sp : SanPham, soCT : int, soThuc : int, gia : long)` → ChiTietPhieuNhap.

### ChiTietPhieuNhap

Một dòng mẫu máy trong phiếu nhập: số theo chứng từ, số thực nhập, đơn giá nhập.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maChiTietNhap | long | Dòng phiếu nhập đã nhập chiếc máy |
| phieuNhap | PhieuNhap | Mã phiếu nhập |
| sanPham | SanPham | Mã mẫu máy |
| soLuongChungTu | int | Số lượng theo chứng từ (mẫu 01-VT) |
| soLuongThucNhap | int | Số lượng thực nhập (mẫu 01-VT) |
| donGiaNhap | long | Đơn giá nhập của mẫu máy trên phiếu nhập |

Phương thức: `ghiSerial(dsSerial : List<String>)` → void.

### SanPhamSerial

Một chiếc máy cụ thể theo số serial; vòng đời từ nhập kho tới bán, bảo hành, trả về.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| soSerial | String | Số serial hãng in trên chiếc máy |
| sanPham | SanPham | Mã mẫu máy |
| chiTietNhap | ChiTietPhieuNhap | Dòng phiếu nhập đã nhập chiếc máy |
| ngayNhap | LocalDateTime | Thời điểm nhập kho |
| ngayBan | LocalDateTime | Ngày bán (giao xong), mốc tính bảo hành và đổi trả |
| donHangBan | DonHang | Đơn hàng đã bán chiếc máy |
| trangThai | TrangThaiSerial | Trạng thái |

Phương thức: `hanBaoHanh()` → LocalDate; `conBaoHanh(ngay : LocalDate)` → boolean; `doiTrangThai(moi : TrangThaiSerial)` → void.

### PhieuXuat

Phiếu xuất kho cho một đơn, ghi đúng những chiếc máy đã xuất.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuXuat | long | Mã phiếu xuất |
| donHang | DonHang | Mã đơn hàng |
| ngayXuat | LocalDateTime | Thời điểm xuất kho |
| lyDoXuat | String | Lý do xuất kho |
| thuKho | NhanVien | Thủ kho lập phiếu |
| serial | Set<SanPhamSerial> | Danh sách SanPhamSerial liên quan |
| dong | List<DongPhieuXuat> | Danh sách DongPhieuXuat liên quan |

Phương thức: `chonSerial(may : SanPhamSerial)` → void.

### DongPhieuXuat

Một dòng mẫu máy trên phiếu xuất: số lượng yêu cầu và thực xuất theo mẫu 02-VT.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| phieuXuat | PhieuXuat | Thuộc khoá: PhieuXuat |
| sanPham | SanPham | Thuộc khoá: SanPham |
| soLuongYeuCau | int | Số lượng phải xuất theo đơn (mẫu 02-VT) |
| soLuongThucXuat | int | Số lượng thực xuất (mẫu 02-VT) |

### PhieuBaoHanh

Phiếu tiếp nhận bảo hành một chiếc máy, theo dõi gửi hãng và trả khách.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieu | long | Mã phiếu tiếp nhận bảo hành |
| serial | SanPhamSerial | Số serial hãng in trên chiếc máy |
| hoTenKhach | String | Họ tên khách mang máy tới bảo hành |
| soDienThoaiKhach | String | Số điện thoại khách bảo hành |
| ngayNhan | LocalDateTime | Thời điểm tiếp nhận máy |
| moTaLoi | String | Mô tả lỗi khách báo |
| tinhTrangBenNgoai | String | Tình trạng bên ngoài của máy khi nhận |
| ngayHenTra | LocalDate | Ngày hẹn trả máy cho khách |
| lanThu | int | Lần bảo hành thứ mấy của chiếc máy |
| ngayGuiHang | LocalDateTime | Ngày gửi máy cho trung tâm bảo hành hãng |
| ngayNhanTuHang | LocalDateTime | Ngày nhận máy về từ hãng |
| ngayTraKhach | LocalDateTime | Ngày trả máy cho khách |
| ketQua | String | Kết quả sửa chữa của hãng |
| trangThai | TrangThaiBaoHanh | Trạng thái |
| nhanVien | NhanVien | Mã nhân viên |
| loaiXuLy | LoaiXuLyBaoHanh | Cách xử lý bảo hành: gửi hãng, lỗi do lắp đặt, bảo hành tại nhà |
| coPhi | boolean | Bảo hành có thu phí (hết hạn hoặc lỗi do người dùng) |
| hanBaoHanhMoi | LocalDate | Hạn bảo hành sau khi trả khách (hạn gốc cộng số ngày máy ở hãng) |

Phương thức: `guiHang(ngay : LocalDateTime)` → void; `nhanVe(ketQua : String)` → void; `traKhach()` → void.

### PhieuGuiMayLoi

Một lần gửi máy lỗi cho trung tâm bảo hành hãng hoặc đổi với nhà cung cấp và kết quả nhận về (UC-KB-08).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuGui | long | Mã phiếu gửi máy lỗi |
| serial | SanPhamSerial | Số serial hãng in trên chiếc máy |
| nhaCungCap | NhaCungCap | Nhà cung cấp nhận máy (khi đổi với nhà cung cấp) |
| noiNhan | String | Nơi nhận máy lỗi: trung tâm bảo hành hãng hoặc nhà cung cấp |
| ngayGui | LocalDateTime | Thời điểm gửi máy đi |
| nguoiGui | NhanVien | Thủ kho gửi máy |
| ngayNhanVe | LocalDateTime | Thời điểm nhận máy về |
| nguoiNhan | NhanVien | Thủ kho nhận máy về |
| ketQua | KetQuaGuiHang | Kết quả: sửa xong, đổi máy mới, không sửa được |
| serialMoi | SanPhamSerial | Serial máy mới hãng đổi cho |
| ghiChu | String | Ghi chú |
| trangThai | TrangThaiGuiHang | Trạng thái |

Phương thức: `nhanVe(kq : KetQuaGuiHang, moi : SanPhamSerial)` → void.

### PhienKiemKe

Một lần kiểm kê kho được lưu lại (UC-KB-05).

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhien | long | Mã phiên kiểm kê |
| thoiDiem | LocalDateTime | Thời điểm ghi |
| nguoiLap | NhanVien | Thủ kho hoặc quản lý lưu phiên |
| ghiChu | String | Ghi chú |
| chiTiet | List<ChiTietKiemKe> | Danh sách ChiTietKiemKe liên quan |

Phương thức: `themDong(sp : SanPham, soHeThong : int, soThucTe : int)` → ChiTietKiemKe.

### ChiTietKiemKe

Số hệ thống và số thực tế của một mẫu máy trong phiên kiểm kê.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| phien | PhienKiemKe | Thuộc khoá: PhienKiemKe |
| sanPham | SanPham | Thuộc khoá: SanPham |
| soHeThong | int | Số máy Trong kho theo hệ thống lúc kiểm |
| soThucTe | int | Số máy đếm được thực tế |

Phương thức: `chenhLech()` → int.

### PhieuDieuChinh

Phiếu điều chỉnh phiếu nhập (thêm, bỏ serial) hoặc biên bản hao hụt sau kiểm kê.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maPhieuDieuChinh | long | Mã phiếu điều chỉnh |
| loai | LoaiDieuChinh | Loại: điều chỉnh phiếu nhập hay biên bản hao hụt |
| phieuNhap | PhieuNhap | Phiếu nhập gốc được điều chỉnh |
| phien | PhienKiemKe | Phiên kiểm kê sinh ra biên bản hao hụt |
| lyDo | String | Lý do |
| ngayLap | LocalDateTime | Thời điểm lập |
| nguoiLap | NhanVien | Thủ kho lập phiếu |
| chiTiet | List<ChiTietDieuChinh> | Danh sách ChiTietDieuChinh liên quan |

Phương thức: `themDong(may : SanPhamSerial, thaoTac : ThaoTacDieuChinh)` → ChiTietDieuChinh.

### ChiTietDieuChinh

Một serial được thêm hoặc bỏ trong phiếu điều chỉnh.

| Thuộc tính | Kiểu | Ý nghĩa |
|---|---|---|
| maChiTietDieuChinh | long | Mã dòng điều chỉnh |
| phieuDieuChinh | PhieuDieuChinh | Mã phiếu điều chỉnh |
| serial | SanPhamSerial | Số serial hãng in trên chiếc máy |
| thaoTac | ThaoTacDieuChinh | Thêm hay bỏ serial |
