# Chương 5. Mô hình hoá cấu trúc

Bản 1.1 (30/11/2026) · nhóm 4 · đối tượng là **cửa hàng giả định** (`khao-sat/tinh-huong-gia-dinh.md`)

## 5.1 Xác định lớp

Làm theo cách tìm cụm danh từ trong đặc tả use case (mục 5.2.1 giáo trình): gạch chân danh từ trong đặc tả nghiệp vụ và đặc tả use case hệ thống của 5 gói,
bỏ danh từ trùng nghĩa, danh từ chỉ là thuộc tính hoặc vai trò người dùng, giữ lại danh từ có dữ liệu riêng cần lưu và có vòng đời.

| Danh từ trong đặc tả | Quyết định | Lý do |
|---|---|---|
| Khách hàng, khách vãng lai | Lớp `KhachHang` (chỉ khách đã đăng ký); khách vãng lai không thành lớp | Khách vãng lai chỉ để lại họ tên, số điện thoại trên đơn |
| Nhân viên bán hàng, thủ kho, kế toán, quản lý cửa hàng… | Một lớp `NhanVien` + lớp `VaiTro` | Thừa tác viên là vai trò, không phải chức vụ (C3-45); một người kiêm nhiều vai |
| Tài khoản, mật khẩu | Lớp `TaiKhoan`; mật khẩu là thuộc tính | |
| Sản phẩm, mẫu máy | Lớp `SanPham` | |
| Chiếc máy, số serial | Lớp `SanPhamSerial` | Bảo hành, đổi trả, xuất kho tính theo từng chiếc |
| Thông số kỹ thuật, kích thước khoét đá | Lớp `ThongSoKyThuat` | Số lượng thông số mỗi mẫu khác nhau, cần lọc và so sánh |
| Giá bán, giá niêm yết | Thuộc tính của `SanPham`; lớp `LichSuGia` cho các lần đổi | YC-SP-09, YC-HT-05 bắt lưu vết |
| Danh mục, thương hiệu | Lớp `DanhMuc`, `ThuongHieu` | |
| Khuyến mãi, mã giảm giá, quà tặng | Một lớp `KhuyenMai` có thuộc tính `loai`; quà tặng là thuộc tính | Hai loại dùng chung hạn, mức giảm, người duyệt |
| Đơn hàng, chi tiết đơn | Lớp `DonHang`, lớp kết hợp `ChiTietDonHang` | Đơn giá lúc bán phải giữ riêng |
| Tiền cọc, thanh toán, hoàn tiền | Lớp `GiaoDichThanhToan` | Một đơn có nhiều lần thu, hoàn; chống ghi trùng theo mã giao dịch cổng |
| Hoá đơn bán hàng | Thuộc tính `soHoaDon` của `DonHang` | Hoá đơn phát hành ở phần mềm hoá đơn điện tử (YC-PCN-04) |
| Lịch giao lắp, phiếu giao hàng | Lớp `PhieuGiaoHang` | Có người phụ trách, ngày giờ hẹn, kết quả, tiền thu khi giao |
| Biên bản lắp đặt | Lớp `PhieuLapDat` | |
| Sổ nộp tiền | Không thành lớp: thay bằng `tienThuKhiGiao`, `keToanXacNhan` trên `PhieuGiaoHang` | |
| Phiếu đổi trả | Lớp `YeuCauDoiTra` | |
| Nhà cung cấp, đơn đặt hàng | Lớp `NhaCungCap`, `DonDatHangNCC`, `ChiTietDonDatHangNCC` | |
| Phiếu nhập, phiếu xuất | Lớp `PhieuNhap`, `ChiTietPhieuNhap`, `PhieuXuat` | Mẫu 01-VT, 02-VT |
| Phiếu tiếp nhận bảo hành | Lớp `PhieuBaoHanh` | Phiếu bảo hành lúc bán không thành lớp: tính từ `ngayBan` và `thoiHanBaoHanh` |
| Báo cáo kinh doanh | Không thành lớp | Là kết quả truy vấn |
| Đánh giá | Lớp `DanhGia` | |
| Lịch sử trạng thái đơn | Lớp `LichSuTrangThaiDon` | Ai đổi, lúc nào (YC-HT-05) |
| Giỏ hàng | Không lưu CSDL | Giỏ giữ trong phiên làm việc của trình duyệt, đặt hàng xong thì thành đơn |
| Lịch sử trạng thái chiếc máy | Lớp `LichSuSerial` | Báo cáo nhập – xuất – tồn theo kỳ phải biết máy vào, ra kho lúc nào (UC-HT-05) |
| Tin nhắn tư vấn, cuộc trò chuyện | Lớp `PhienTuVan`, `TinNhanTuVan` | Nhân viên trả lời sau, đọc lại lịch sử; đếm tin chưa đọc (UC-MH-09, UC-HT-08) |
| Khu vực giao, phí giao | Lớp `KhuVucGiao` | Phí giao và mức miễn phí khác nhau theo khu vực, quản lý sửa được (UC-DH-07) |
| Danh sách yêu thích | Lớp `YeuThich` | Lưu theo tài khoản, xem lại ở lần sau (UC-MH-10) |
| Lần đồng ý điều khoản | Lớp `LanDongY` | Phải chứng minh khách đã đồng ý gì, lúc nào (YC-MH-04) |
| Lịch sử đổi lịch hẹn | Lớp `LichSuDoiLich` | Đổi lịch phải ghi lý do và lịch cũ (UC-DH-02) |
| Khoản lệch tiền thu | Lớp `KhoanLechTienThu` | Quản lý phải xem và ghi cách xử lý (UC-DH-04) |
| Bảng giá lắp đặt, công, vật tư | Lớp `BangGiaLapDat`, lớp kết hợp `ChiTietLapDat` | Phí lắp tính theo bảng giá, giữ đơn giá lúc lập biên bản (UC-DH-05, UC-DH-08) |
| Dòng phiếu xuất | Lớp kết hợp `DongPhieuXuat` | Mẫu 02-VT có cột số lượng yêu cầu và thực xuất |
| Phiếu gửi máy lỗi | Lớp `PhieuGuiMayLoi` | Theo dõi máy lỗi gửi hãng hoặc trả nhà cung cấp và kết quả (UC-KB-08) |
| Phiên kiểm kê | Lớp `PhienKiemKe`, lớp kết hợp `ChiTietKiemKe` | Lưu lại để in, xuất CSV và lập biên bản hao hụt (UC-KB-05) |
| Phiếu điều chỉnh, biên bản hao hụt | Lớp `PhieuDieuChinh`, `ChiTietDieuChinh` | Sửa phiếu nhập sai serial, loại máy mất khỏi kho (UC-KB-03, UC-KB-05) |

Kết quả: **43 lớp**, chia theo gói sở hữu. Ý nghĩa, thuộc tính, phương thức từng lớp ở [`mo-ta-lop.md`](mo-ta-lop.md).

## 5.2 Sơ đồ lớp mức phân tích theo phân hệ

Mỗi sơ đồ vẽ đủ lớp của gói, lớp của gói khác chỉ ghi tên kèm nhãn gói. Bản số hai đầu lấy từ ràng buộc dữ liệu: khoá ngoại cho phép rỗng thì đầu kia là `0..1`.
Quan hệ thành phần (hình thoi đặc) dùng cho chi tiết đơn, chi tiết phiếu nhập, chi tiết đơn đặt, thông số kỹ thuật, lịch sử trạng thái, chi tiết lắp đặt,
chi tiết kiểm kê: xoá cái chứa thì xoá phần. Gói G3, G4, G5 nhiều lớp nên chia thành vài sơ đồ theo nhóm nghiệp vụ.

![Sơ đồ lớp phân tích G1](so-do/lop-pt-g1.png)

![Sơ đồ lớp phân tích G2](so-do/lop-pt-g2.png)

![Sơ đồ lớp phân tích G3 – khách hàng, địa chỉ, yêu thích](so-do/lop-pt-g3a.png)

![Sơ đồ lớp phân tích G3 – đơn hàng, thanh toán](so-do/lop-pt-g3b.png)

![Sơ đồ lớp phân tích G4 – giao hàng, lắp đặt, tiền thu](so-do/lop-pt-g4a.png)

![Sơ đồ lớp phân tích G4 – trạng thái đơn, đổi trả](so-do/lop-pt-g4b.png)

![Sơ đồ lớp phân tích G5 – nhà cung cấp, nhập kho](so-do/lop-pt-g5a.png)

![Sơ đồ lớp phân tích G5 – xuất kho](so-do/lop-pt-g5b.png)

![Sơ đồ lớp phân tích G5 – bảo hành, gửi hãng](so-do/lop-pt-g5c.png)

![Sơ đồ lớp phân tích G5 – kiểm kê, điều chỉnh](so-do/lop-pt-g5d.png)

## 5.3 Sơ đồ lớp tổng hợp

Nối 5 phân hệ qua lớp dùng chung (`SanPham`, `DonHang`, `SanPhamSerial`, `KhachHang`, `TaiKhoan`). Vẽ từ trái sang phải để vừa trang ngang. Các lớp nghiệp vụ đều có mối kết hợp tới `NhanVien` để ghi người thực hiện;
những đường đó đã có ở sơ đồ từng phân hệ nên không vẽ lại ở đây cho đỡ rối.

![Sơ đồ lớp tổng hợp](so-do/lop-tong-hop.png)

## 5.4 Sơ đồ trạng thái

Vẽ cho các lớp có vòng đời rõ (C1.2-20, C1.2-21). Mỗi mũi tên ghi sự kiện gây chuyển và use case làm việc đó; bảng chuyển trạng thái ở `phan-tich/chung/lop-va-trang-thai-chung.md`.
Website kiểm đúng các bảng này trong `DonHangBUS` và `SerialBUS`: chuyển sai trạng thái thì báo lỗi, không lưu; mỗi lần chiếc máy đổi trạng thái ghi một dòng `LichSuSerial`.
Yêu cầu đổi trả, phiếu giao hàng, phiếu bảo hành do lớp nghiệp vụ của từng phân hệ kiểm (`DoiTraBUS`, `GiaoHangBUS`, `BaoHanhBUS`).

![Trạng thái đơn hàng](so-do/trang-thai-don-hang.png)

![Trạng thái chiếc máy](so-do/trang-thai-chiec-may.png)

![Trạng thái yêu cầu đổi trả](so-do/trang-thai-doi-tra.png)

![Trạng thái phiếu tiếp nhận bảo hành](so-do/trang-thai-bao-hanh.png)

![Trạng thái phiếu giao hàng](so-do/trang-thai-phieu-giao.png)
