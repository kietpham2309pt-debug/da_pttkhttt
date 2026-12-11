# Lớp dùng chung và trạng thái dùng chung

Bản 1.1 (30/11/2026, cập nhật theo website sau đợt hoàn thiện) · G1 giữ · bản nháp 0.2 là việc t112, chốt ở buổi họp tuần 12 (04/11)

## 1. Sơ đồ lớp khung

Tách làm ba sơ đồ để chữ in ra không nhỏ hơn 9 pt: tài khoản, bán hàng, theo dõi chiếc máy. Lớp xuất hiện ở hai sơ đồ (như `DonHang`, `SanPham`) chỉ ghi đủ thuộc tính ở một nơi.

![Lớp dùng chung: tài khoản](so-do/lop-chung-tai-khoan.png)

![Lớp dùng chung: bán hàng](so-do/lop-chung-ban-hang.png)

![Lớp dùng chung: theo dõi chiếc máy](so-do/lop-chung-chiec-may.png)

Chỉ có các lớp **mà từ hai gói trở lên cùng dùng**, nhóm theo gói sở hữu. Lớp chỉ một gói dùng (ví dụ `ThongSoKyThuat` của G2, `PhieuLapDat` của G4) mỗi gói tự thêm vào sơ đồ lớp của mình và nối vào khung này.
Gói sở hữu là gói **đặt tên và quyết thuộc tính**; gói khác chỉ dùng lại, muốn thêm thuộc tính thì báo gói sở hữu.

Thuộc tính có dấu `/` là **thuộc tính dẫn xuất** (tính ra từ dữ liệu khác, không nhập tay).

## 2. Từng lớp

Thuộc tính ghi ở mức phân tích; cột **Kiểu gợi ý** để dùng lại khi tinh chế ở chương 6.

### G1 sở hữu: `TaiKhoan`, `VaiTro`, `NhanVien`, `LichSuSerial`
| Lớp | Thuộc tính | Ghi chú |
|---|---|---|
| `LichSuSerial` | serial, trangThaiCu, trangThaiMoi, thoiDiem | Ghi tự động mỗi lần chiếc máy đổi trạng thái (mục 5); G4, G5 làm đổi trạng thái, G1 đọc để lập báo cáo nhập – xuất – tồn (UC-HT-05) |
| `TaiKhoan` | tenDangNhap, matKhau (đã băm), trangThai (Đang dùng, Đã khoá), ngayTao, soLanSaiLienTiep, khoaDenLuc, phaiDoiMatKhau | Ba thuộc tính cuối phục vụ quy tắc của UC-HT-01 (khoá 15 phút sau 5 lần sai, đổi mật khẩu lần đầu) |
| `VaiTro` | maVaiTro, tenVaiTro | Khách hàng, Nhân viên bán hàng, Thủ kho, Nhân viên giao hàng – kỹ thuật, Quản lý cửa hàng, Kế toán, Quản trị hệ thống. Một tài khoản có **nhiều vai** vì cửa hàng nhỏ một người kiêm nhiều việc |
| `NhanVien` | maNhanVien, hoTen, soDienThoai | |

### G2 sở hữu: `DanhMuc`, `ThuongHieu`, `SanPham`, `KhuyenMai`
| Lớp | Thuộc tính | Ghi chú |
|---|---|---|
| `DanhMuc` | maDanhMuc, tenDanhMuc | |
| `ThuongHieu` | maThuongHieu, tenThuongHieu, xuatXu | |
| `SanPham` | maSanPham, tenSanPham, model, giaBan, thoiHanBaoHanh (tháng), canLapDat, trangThai (Đang bán, Ngừng bán) | Một **mẫu máy**. `canLapDat` để G4 biết đơn có việc lắp |
| `KhuyenMai` | maKhuyenMai, tenKhuyenMai, mucGiam, ngayBatDau, ngayKetThuc | G3 áp vào đơn qua UC-MH-08 |

### G3 sở hữu: `KhachHang`, `DonHang`, `ChiTietDonHang`, `KhuVucGiao`
| Lớp | Thuộc tính | Ghi chú |
|---|---|---|
| `KhuVucGiao` | maKhuVuc, tenKhuVuc, noiThanh, phiGiao, mienPhiTu | G3 dùng khi đặt hàng (UC-MH-04) để tính phí giao; G4 sửa phí ở UC-DH-07 |
| `KhachHang` | maKhachHang, hoTen, soDienThoai, email, ngayDangKy | Chỉ người **đã đăng ký** mới có |
| `DonHang` | maDonHang, ngayDat, ngayHoanThanh, hoTenNguoiNhan, soDienThoaiNhan, diaChiGiao, /canLapDat, phuongThucThanhToan, trangThaiThanhToan, /tongTien, trangThai, ghiChu | `trangThaiThanhToan`: Chưa thanh toán, Đã thanh toán, Đã hoàn tiền. `ngayHoanThanh` dùng tính doanh thu (QĐ2 của QT-01) |
| `ChiTietDonHang` | soLuong, donGia, /thanhTien | `donGia` là giá **lúc đặt**, không đổi khi `SanPham.giaBan` đổi |

### G4 sở hữu: `YeuCauDoiTra`, `LichSuTrangThaiDon`
| Lớp | Thuộc tính | Ghi chú |
|---|---|---|
| `YeuCauDoiTra` | maYeuCau, ngayYeuCau, lyDo, hinhThuc (Đổi máy, Trả hàng), trangThai (Chờ duyệt, Đã duyệt, Từ chối, Hoàn tất), ngayNhanMay, loiKhiChayThu | Quản lý cửa hàng duyệt; yêu cầu đổi máy đã duyệt vào danh sách chờ xuất của thủ kho (G5) |
| `LichSuTrangThaiDon` | trangThai, thoiDiem | Mỗi lần đơn đổi trạng thái thêm một dòng: ai đổi, lúc nào (quy tắc 3 ở mục 4) |

### G5 sở hữu: `SanPhamSerial`, `PhieuNhap`, `PhieuXuat`, `PhieuBaoHanh`
| Lớp | Thuộc tính | Ghi chú |
|---|---|---|
| `SanPhamSerial` | soSerial, ngayNhap, ngayBan, trangThai | Một **chiếc máy cụ thể**. Hạn bảo hành = `ngayBan` + `SanPham.thoiHanBaoHanh` |
| `PhieuNhap` | maPhieuNhap, ngayNhap | G1 đọc để báo cáo. Chi tiết theo nhà cung cấp G5 tự thêm |
| `PhieuXuat` | maPhieuXuat, ngayXuat | Ghi **chính xác những chiếc máy** giao cho đơn |
| `PhieuBaoHanh` | maPhieu, ngayNhan, moTaLoi, ngayHenTra, trangThai | Phiếu tiếp nhận bảo hành; G5 quyết có tách phiếu bảo hành lúc bán hay không |

`HoaDon` (hoá đơn bán hàng): G3 quyết khi vẽ sơ đồ lớp (t113) có tách khỏi `DonHang` hay không.

## 3. Mối kết hợp

| Lớp A | Bản số A | Lớp B | Bản số B | Ý nghĩa |
|---|---|---|---|---|
| NhanVien | 0..1 | TaiKhoan | 1 | Mỗi nhân viên có đúng một tài khoản |
| KhachHang | 0..1 | TaiKhoan | 1 | Mỗi khách đã đăng ký có đúng một tài khoản. Ràng buộc `{xor}`: một tài khoản thuộc **hoặc** một nhân viên **hoặc** một khách hàng |
| TaiKhoan | * | VaiTro | 1..* | Một tài khoản có thể kiêm nhiều vai |
| DanhMuc | 1 | SanPham | * | |
| ThuongHieu | 1 | SanPham | * | |
| SanPham | 1 | SanPhamSerial | * | Một mẫu máy có nhiều chiếc |
| PhieuNhap | 1 | SanPhamSerial | 1..* | Mỗi chiếc máy được nhập vào kho theo đúng một phiếu nhập |
| KhachHang | 0..1 | DonHang | * | Đơn của khách vãng lai không gắn khách hàng |
| DonHang | 1 | ChiTietDonHang | 1..* | Quan hệ thành phần: xoá đơn thì xoá chi tiết |
| SanPham | 1 | ChiTietDonHang | * | |
| KhuyenMai | 0..1 | DonHang | * | **Đề xuất:** một đơn áp tối đa một khuyến mãi (G2, G3 chốt) |
| NhanVien | 0..1 | DonHang | * | Nhân viên bán hàng duyệt đơn |
| DonHang | 1 | LichSuTrangThaiDon | 1..* | Quan hệ thành phần |
| NhanVien | 0..1 | LichSuTrangThaiDon | * | Người đổi trạng thái (khách tự đặt, tự huỷ thì để trống) |
| DonHang | 1 | PhieuXuat | * | Đơn chưa xuất thì chưa có phiếu; đổi máy thì có thêm phiếu |
| PhieuXuat | * | SanPhamSerial | 1..* | Một chiếc máy có thể nằm trên nhiều phiếu xuất (xuất lại sau khi quay về kho) |
| NhanVien | 1 | PhieuXuat | * | Thủ kho lập phiếu |
| DonHang | 1 | YeuCauDoiTra | * | |
| YeuCauDoiTra | * | SanPhamSerial | 1..* | Những chiếc máy khách đổi hoặc trả |
| SanPhamSerial | 1 | PhieuBaoHanh | * | Một chiếc máy có thể bảo hành nhiều lần |
| SanPhamSerial | 1 | LichSuSerial | * | Mỗi lần đổi trạng thái một dòng |
| KhuVucGiao | 0..1 | DiaChiGiaoHang | * | Địa chỉ thuộc một khu vực giao, quyết định phí giao |

## 4. Trạng thái đơn hàng (G3 tạo, G4 đổi)

Màu nhãn khớp với bộ giao diện chung: vàng là đang chờ người xử lý, xanh là xong, đỏ là huỷ hoặc lỗi, xám là đang chạy.
Bảng chuyển hợp lệ cài trong `DonHangBUS.DUOC_DOI`; mọi lần đổi trạng thái đi qua `DonHangBUS.doiTrangThai()`: khoá dòng đơn, đọc lại trạng thái trong CSDL
để hai người không ghi đè nhau, chuyển sai thì báo lỗi, không lưu.

| Từ | Sang | Ai | Use case | Khi nào | Nhãn |
|---|---|---|---|---|---|
| (mới) | Chờ xác nhận | Khách | UC-MH-04 | Vừa đặt xong | vàng |
| Chờ xác nhận | Đã huỷ | Khách | UC-MH-07 | Khách tự huỷ | đỏ |
| Chờ xác nhận | Đã huỷ | Thời gian (tác vụ định kỳ) | UC-MH-12 | Đơn chọn thanh toán trực tuyến, quá hạn (mặc định 24 giờ sau lúc đặt) chưa có giao dịch thành công; ghi lý do, trả lượt mã giảm giá | đỏ |
| Chờ xác nhận | Đã xác nhận | Nhân viên bán hàng | UC-DH-01 | Gọi được khách, còn hàng | xám |
| Chờ xác nhận | Đã huỷ | Nhân viên bán hàng | UC-DH-01 | Không liên lạc được, hết hàng | đỏ |
| Đã xác nhận | Đã huỷ | Nhân viên bán hàng | UC-DH-01 | Khách gọi huỷ **trước khi xuất kho**; phiếu giao đang chờ chuyển Không thành công | đỏ |
| Đã xác nhận | Đang giao | Thủ kho | UC-KB-04 | Lập phiếu xuất, giao cho người đi giao hoặc đơn vị vận chuyển | xám |
| Đang giao | Hoàn thành | Nhân viên giao hàng – kỹ thuật (đơn tự giao) hoặc Nhân viên bán hàng (đơn gửi đơn vị vận chuyển) | UC-DH-03; đơn có lắp thì ở UC-DH-05 | Khách đã nhận; đơn có lắp thì đã lắp xong, khách ký biên bản | xanh |
| Đang giao | Giao không thành công | Nhân viên giao hàng – kỹ thuật hoặc Nhân viên bán hàng | UC-DH-03 | Khách từ chối nhận, không hẹn giao lại | đỏ |
| Hoàn thành | Đã trả hàng | Kế toán | UC-DH-06 | Khách trả **toàn bộ** đơn: quản lý đã duyệt, nhân viên đã nhận lại máy, kế toán ghi hoàn tiền | đỏ |

Quy tắc chung:
1. Không quay ngược trạng thái (Hoàn thành không về Đang giao). Sai thì xử lý bằng đổi trả.
2. Đơn **Giao không thành công**: các chiếc máy đã xuất được Thủ kho nhận lại về kho (UC-KB-08). Khách chỉ hẹn giao lại, hoặc máy lỗi khi chạy thử phải hẹn lắp lại,
   thì phiếu giao ghi Không thành công nhưng đơn vẫn **Đang giao** và quay về danh sách chờ phân công (nhãn "Giao lại").
3. Mỗi lần đổi trạng thái thêm một dòng `LichSuTrangThaiDon` (ai đổi, lúc nào; khách tự huỷ và hệ thống tự huỷ thì để trống người đổi, ghi chú nói rõ).
4. Đổi máy hoặc trả một phần: đơn giữ **Hoàn thành**, việc đổi trả ghi trên `YeuCauDoiTra`.
5. Huỷ đơn (khách, nhân viên hay hệ thống tự huỷ) đều trả lại lượt dùng mã giảm giá.

## 5. Trạng thái chiếc máy theo serial (G5 giữ, G4 đổi một phần)

Bảng chuyển hợp lệ cài trong `SerialBUS.DUOC_DOI`; mỗi lần đổi qua `SerialBUS.doiTrangThai()` thêm một dòng `LichSuSerial`.

| Từ | Sang | Ai | Use case | Ghi chú |
|---|---|---|---|---|
| (mới) | Trong kho | Thủ kho | UC-KB-03, UC-KB-08 | Nhập từ nhà cung cấp; phiếu điều chỉnh thêm serial đúng; máy mới hãng đổi về |
| Trong kho | Đã xuất | Thủ kho | UC-KB-04 | Xuất theo đơn (kể cả xuất máy đổi) |
| Trong kho | Đã loại khỏi kho | Thủ kho | UC-KB-05, UC-KB-03 | Biên bản hao hụt sau kiểm kê (máy mất), hoặc phiếu điều chỉnh bỏ serial nhập sai |
| Đã xuất | Đã bán | Nhân viên giao hàng – kỹ thuật hoặc Nhân viên bán hàng | UC-DH-03, UC-DH-05, UC-DH-06 | Đơn Hoàn thành, hoặc giao máy đổi; **ghi `ngayBan`**, bắt đầu tính bảo hành |
| Đã xuất | Trong kho | Thủ kho | UC-KB-08 | Đơn giao không thành công, máy quay về |
| Đã xuất | Trả về kho | Nhân viên giao hàng – kỹ thuật | UC-DH-05 | Máy lỗi khi chạy thử lúc lắp: tự tạo yêu cầu đổi máy (đã duyệt) cho thủ kho xuất máy cùng mẫu |
| Đã bán | Đang bảo hành | Nhân viên bán hàng | UC-KB-06 | Nhận máy hư của khách; **giữ nguyên `ngayBan`** |
| Đang bảo hành | Đã bán | Nhân viên bán hàng | UC-KB-06 | Trả máy cho khách; lưu hạn mới = hạn gốc + số ngày máy ở hãng |
| Đã bán | Trả về kho | Nhân viên bán hàng | UC-DH-06 | Yêu cầu đổi trả đã duyệt và nhân viên bấm **"Đã nhận máy"** (duyệt xong máy vẫn Đã bán) |
| Trả về kho | Trong kho | Thủ kho | UC-KB-08 | Kiểm tra máy còn tốt, bán lại được |
| Trả về kho | Lỗi chờ gửi hãng | Thủ kho | UC-KB-08 | Máy lỗi |
| Lỗi chờ gửi hãng | Đang gửi hãng | Thủ kho | UC-KB-08 | Ghi phiếu gửi máy lỗi tới trung tâm bảo hành hãng hoặc nhà cung cấp của mẫu (`PhieuGuiMayLoi`) |
| Đang gửi hãng | Trong kho | Thủ kho | UC-KB-08 | Hãng sửa xong |
| Đang gửi hãng | Đã trả nhà cung cấp | Thủ kho | UC-KB-08 | Hãng hoặc nhà cung cấp đổi máy mới: máy cũ ra khỏi kho, serial mới vào Trong kho |
| Đang gửi hãng | Lỗi chờ gửi hãng | Thủ kho | UC-KB-08 | Không sửa được, chờ gửi lại hoặc đổi với nhà cung cấp |
| Lỗi chờ gửi hãng | Đã trả nhà cung cấp | (chưa có màn hình) | UC-KB-08 | Có trong bảng chuyển của `SerialBUS` nhưng website luôn đi qua Đang gửi hãng |

Đã trả nhà cung cấp và Đã loại khỏi kho là trạng thái kết thúc. UC-KB-07 Tra cứu bảo hành tìm theo số serial hoặc số điện thoại người mua.

## 6. Trạng thái yêu cầu đổi trả (G4)

| Từ | Sang | Ai | Use case | Ghi chú |
|---|---|---|---|---|
| (mới) | Chờ duyệt | Nhân viên bán hàng | UC-DH-06 | Tiếp nhận yêu cầu của khách |
| (mới) | Đã duyệt | Nhân viên giao hàng – kỹ thuật | UC-DH-05 | Máy lỗi khi chạy thử: hệ thống tự tạo yêu cầu đổi máy đã duyệt, coi như đã nhận máy, không chờ quản lý |
| Chờ duyệt | Đã duyệt | Quản lý cửa hàng | UC-DH-06 | Trong hạn, hoặc ngoại lệ có ý kiến chủ; máy vẫn Đã bán |
| Chờ duyệt | Từ chối | Quản lý cửa hàng | UC-DH-06 | Ghi lý do; hàng không đúng mô tả thì không được từ chối |
| Đã duyệt | Đã duyệt (đã nhận máy) | Nhân viên bán hàng | UC-DH-06 | Bước **"Đã nhận máy"**: ghi `ngayNhanMay` và người nhận, máy sang Trả về kho. Đây là một bước, không phải trạng thái mới |
| Đã duyệt (đã nhận máy) | Hoàn tất | Kế toán | UC-DH-06 | Trả hàng: hoàn tiền theo cách khách đã trả (lưu cách hoàn, ngày, người hoàn); trả toàn bộ đơn thì đơn sang Đã trả hàng |
| Đã duyệt | Hoàn tất | Nhân viên bán hàng; Nhân viên giao hàng – kỹ thuật | UC-DH-06, UC-DH-05 | Đổi máy: thủ kho đã xuất máy cùng mẫu (UC-KB-04), giao máy đổi thì máy mới Đã bán. Yêu cầu do lỗi khi chạy thử hoàn tất khi báo Đã giao ở lần lắp lại |

## 7. Trạng thái phiếu giao hàng (G4)

| Từ | Sang | Ai | Use case | Ghi chú |
|---|---|---|---|---|
| (mới) | Đã phân công | Quản lý cửa hàng | UC-DH-02 | Chỉ đơn Đã xác nhận, hoặc đơn Đang giao có lần trước không thành công; đổi lịch giữ Đã phân công, bắt buộc lý do, ghi `LichSuDoiLich` |
| Đã phân công | Đã giao | Nhân viên giao hàng – kỹ thuật, Nhân viên bán hàng | UC-DH-03, UC-DH-05 | Phiếu giao hoặc giao kèm lắp; đơn sang Hoàn thành |
| Đã phân công | Đã khảo sát | Nhân viên giao hàng – kỹ thuật | UC-DH-03 | Phiếu khảo sát ghi bằng nút "Ghi kết quả khảo sát" (kết quả, chỗ lắp sẵn sàng hay chưa); nút Đã giao bị chặn |
| Đã phân công | Không thành công | Nhân viên giao hàng – kỹ thuật, Nhân viên bán hàng; hệ thống khi huỷ đơn | UC-DH-03, UC-DH-05, UC-DH-01 | Khách từ chối, hẹn giao lại, máy lỗi khi chạy thử, hoặc đơn bị huỷ khi phiếu đang chờ |

## 8. Trạng thái phiếu tiếp nhận bảo hành (G5)

| Từ | Sang | Ai | Use case | Ghi chú |
|---|---|---|---|---|
| (mới) | Đã tiếp nhận | Nhân viên bán hàng | UC-KB-06 | Chọn cách xử lý: gửi hãng, lỗi do lắp đặt, bảo hành tại nhà; máy sang Đang bảo hành |
| Đã tiếp nhận | Đã gửi hãng | Thủ kho | UC-KB-06 | Chỉ phiếu gửi hãng |
| Đã gửi hãng | Đã nhận về | Thủ kho | UC-KB-06 | Ghi kết quả của hãng |
| Đã tiếp nhận | Đã trả khách | Nhân viên bán hàng | UC-KB-06 | Lỗi do lắp đặt hoặc bảo hành tại nhà: xử lý tại chỗ, bắt buộc ghi kết quả |
| Đã nhận về | Đã trả khách | Nhân viên bán hàng | UC-KB-06 | Máy về Đã bán, lưu `hanBaoHanhMoi` |
