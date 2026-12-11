# Đặc tả use case hệ thống · G3 Mua hàng trực tuyến và thanh toán

Bản 0.2 (30/11/2026: thêm UC-MH-09 đến UC-MH-12, sửa UC-MH-01 đến UC-MH-08 cho khớp website sau đợt hoàn thiện; bản 0.1 ngày 14/10/2026) · G3 · việc t102, t103 · theo khuôn mục 2 của [`../chung/mau-dac-ta.md`](../chung/mau-dac-ta.md); mã, tên use case theo [`../chung/danh-muc-use-case.md`](../chung/danh-muc-use-case.md)

Quy tắc `QĐx` dẫn lại từ use case nghiệp vụ BUC-02 ở [`dac-ta-nghiep-vu.md`](dac-ta-nghiep-vu.md); mã `YC-…` ở [`../chung/hien-trang-va-yeu-cau.md`](../chung/hien-trang-va-yeu-cau.md) mục 3, 4.
Trạng thái đơn hàng dùng đúng tên ở [`../chung/lop-va-trang-thai-chung.md`](../chung/lop-va-trang-thai-chung.md) mục 4.

## Sơ đồ use case phân hệ G3

![Sơ đồ use case phân hệ G3](so-do/uc-phan-he-g3.png)

G3 chốt (14/10/2026): **khách vãng lai được đặt hàng** chỉ với họ tên, số điện thoại, địa chỉ (`YC-MH-01`; `TL-18`; 3/10 vai khách mô phỏng chỉ muốn nhập số điện thoại, `MK K11`).
Vì vậy Đặt hàng, Thanh toán trực tuyến, Theo dõi đơn hàng, Huỷ đơn hàng nối với **Khách vãng lai**; Khách hàng kế thừa Khách vãng lai nên dùng được tất cả, riêng Quản lý hồ sơ, sổ địa chỉ chỉ Khách hàng có.
Áp mã giảm giá chỉ chạy bên trong Đặt hàng khi khách nhập mã (`<<extend>>`), nên không nối riêng với tác nhân. Cổng thanh toán là tác nhân phụ của Thanh toán trực tuyến.

Đợt hoàn thiện 30/11/2026 thêm bốn use case. Nhắn tin tư vấn nối với **Khách vãng lai** (khách chưa đăng nhập cũng chat được); nhân viên bán hàng, quản lý cửa hàng trả lời ở UC-HT-08 của G1 nên là tác nhân phụ.
Danh sách yêu thích và Mua lại cần tài khoản nên chỉ **Khách hàng** dùng. Tự huỷ đơn quá hạn không do người bấm mà do hệ thống chạy định kỳ, nên tác nhân chính là **Thời gian** (tác nhân hệ thống mới, chỉ G3 dùng).

| Mã | Use case | Tác nhân | Quan hệ | Đặc tả |
|---|---|---|---|---|
| UC-MH-01 | Đăng ký tài khoản khách hàng | Khách vãng lai | | |
| UC-MH-02 | Quản lý hồ sơ, sổ địa chỉ | Khách hàng | | |
| UC-MH-03 | Quản lý giỏ hàng | Khách vãng lai | | |
| UC-MH-04 | Đặt hàng | Khách vãng lai | | ★ |
| UC-MH-05 | Thanh toán trực tuyến | Khách vãng lai; Cổng thanh toán (phụ) | | ★ |
| UC-MH-06 | Theo dõi đơn hàng | Khách vãng lai | | ✓ |
| UC-MH-07 | Huỷ đơn hàng | Khách vãng lai | | |
| UC-MH-08 | Áp mã giảm giá | (qua UC-MH-04) | `<<extend>>` UC-MH-04 | |
| UC-MH-09 | Nhắn tin tư vấn (có trả lời tự động) | Khách vãng lai; Nhân viên bán hàng, Quản lý cửa hàng (phụ, trả lời ở UC-HT-08) | | |
| UC-MH-10 | Quản lý danh sách yêu thích | Khách hàng | | |
| UC-MH-11 | Mua lại đơn đã hoàn thành | Khách hàng | | |
| UC-MH-12 | Tự huỷ đơn quá hạn thanh toán | Thời gian | | |

## UC-MH-01 Đăng ký tài khoản khách hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-01 Đăng ký tài khoản khách hàng |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai |
| Tác nhân phụ | Không có |
| Mô tả | Khách vãng lai tự tạo tài khoản bằng họ tên, số điện thoại, email, tên đăng nhập và mật khẩu để lần sau đặt hàng có sẵn địa chỉ và xem lại các đơn đã đặt |
| Điều kiện trước | Chưa đăng nhập. Số điện thoại chưa gắn với tài khoản khách hàng nào |
| Điều kiện sau | Có một `TaiKhoan` mới ở trạng thái Đang dùng, vai trò Khách hàng, mật khẩu đã băm, và một `KhachHang` (họ tên, số điện thoại, email, ngày đăng ký) gắn với tài khoản đó; một `LanDongY` ghi lần đồng ý Điều khoản sử dụng và Chính sách bảo mật (mục đích, thời điểm, khách hàng), khách xem lại được ở trang Tài khoản (UC-MH-02). Khách đăng nhập được ngay bằng UC-HT-01 |
| Màn hình | `giao-dien/khach/dang-ky.html` → `giao-dien/khach/dang-nhap.html` |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm "Đăng ký" ở đầu trang hoặc "Đăng ký ngay" ở trang đăng nhập | Hiện biểu mẫu: họ tên, số điện thoại, email, tên đăng nhập, mật khẩu, nhập lại mật khẩu, ô đồng ý Điều khoản sử dụng và Chính sách bảo mật (**không tích sẵn**) |
| 2 | Nhập các ô, tích ô đồng ý, bấm "Đăng ký" | Kiểm tra từng ô: họ tên 2–60 ký tự; số điện thoại 10 chữ số, bắt đầu bằng 0; email đúng dạng; tên đăng nhập 4–50 ký tự gồm chữ không dấu, số, dấu chấm, gạch dưới; mật khẩu ít nhất 6 ký tự; hai lần nhập mật khẩu khớp; ô đồng ý đã tích |
| 3 | | Kiểm tra tên đăng nhập chưa có người dùng, số điện thoại chưa đăng ký tài khoản |
| 4 | | Băm mật khẩu, tạo tài khoản vai trò Khách hàng (Đang dùng, không bắt đổi mật khẩu) và hồ sơ khách hàng; lưu lần đồng ý mục đích "Điều khoản sử dụng và Chính sách bảo mật" kèm thời điểm đăng ký |
| 5 | | Chuyển sang trang đăng nhập với thông báo "Đăng ký xong, mời bạn đăng nhập" |

**Luồng thay thế:**
- `1a.` Khách đã đăng nhập mà mở trang đăng ký: hệ thống chuyển về trang chủ.
- `2a.` Ô nào sai dạng hoặc để trống: báo đỏ ngay dưới ô đó, giữ dữ liệu đã nhập (trừ mật khẩu), khách sửa rồi bấm lại.
- `2b.` Chưa tích ô đồng ý: báo "Bạn cần đồng ý với Điều khoản sử dụng và Chính sách bảo mật", không tạo tài khoản.
- `3a.` Tên đăng nhập đã có người dùng: báo dưới ô tên đăng nhập, khách chọn tên khác (quay lại bước 2).
- `3b.` Số điện thoại đã đăng ký tài khoản: báo "Số điện thoại này đã đăng ký tài khoản", gợi ý đăng nhập (UC-HT-01).

**Ngoại lệ:** hai người cùng lúc đăng ký một tên đăng nhập thì người lưu sau nhận báo "Tên đăng nhập này đã có người dùng"; tài khoản, hồ sơ khách hàng và lần đồng ý ghi trong cùng một giao dịch nên lỗi giữa chừng không để lại tài khoản thiếu hồ sơ hoặc thiếu lần đồng ý.

**Quy tắc nghiệp vụ:** `YC-MH-02` (khách muốn thì tạo tài khoản để lưu địa chỉ, xem đơn cũ), `YC-MH-01` (không bắt buộc đăng ký mới đặt được hàng), `YC-PCN-02` (mật khẩu lưu dạng băm),
`YC-MH-04` (ô đồng ý không tích sẵn, lưu lần đồng ý); mỗi số điện thoại chỉ gắn một tài khoản khách hàng vì tra đơn và tra bảo hành theo số điện thoại.

![Sơ đồ hoạt động UC-MH-01](so-do/hd-uc-mh-01.png)

## UC-MH-02 Quản lý hồ sơ, sổ địa chỉ

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-02 Quản lý hồ sơ, sổ địa chỉ |
| Gói | G3 |
| Tác nhân chính | Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Khách hàng xem, sửa họ tên, số điện thoại, email và quản lý các địa chỉ nhận hàng (thêm, sửa, xoá, chọn địa chỉ mặc định) để lần đặt sau hệ thống điền sẵn |
| Điều kiện trước | Đã đăng nhập với vai trò Khách hàng (UC-HT-01) |
| Điều kiện sau | `KhachHang` được cập nhật; `DiaChiGiaoHang` (người nhận, số điện thoại, địa chỉ cụ thể, quận hoặc huyện, tỉnh hoặc thành phố, khu vực giao `KhuVucGiao`, cờ nội thành lấy theo khu vực) được thêm, sửa hoặc xoá; sổ không trống thì có đúng một địa chỉ mặc định. Đơn đã đặt không đổi vì địa chỉ giao đã chép riêng vào `DonHang` |
| Màn hình | Trang "Tài khoản" (`website/…/templates/khach/tai-khoan.html`); `giao-dien/khach/` chưa có trang mẫu |

**Luồng sự kiện chính** (bước 2 đến 6 làm theo thứ tự bất kỳ, mỗi lần một việc)

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở "Tài khoản" | Hiện hồ sơ (họ tên, số điện thoại, email) kèm nút Đổi mật khẩu, Sản phẩm yêu thích (UC-MH-10); danh sách các lần đồng ý của khách (mục đích, thời điểm, lúc đăng ký hay đơn nào); sổ địa chỉ (địa chỉ mặc định đứng đầu, mỗi dòng ghi khu vực giao và có nút Sửa, Xoá, Đặt mặc định); biểu mẫu thêm địa chỉ; danh sách đơn hàng của tôi (đơn Hoàn thành có nút Mua lại, UC-MH-11) |
| 2 | Sửa họ tên, số điện thoại, email, bấm "Lưu hồ sơ" | Kiểm tra họ tên 2–60 ký tự, số điện thoại 10 chữ số bắt đầu bằng 0, email đúng dạng nếu có nhập; số điện thoại không trùng tài khoản khác; lưu, báo "Đã lưu hồ sơ" |
| 3 | Nhập họ tên người nhận, số điện thoại, tỉnh hoặc thành phố, quận hoặc huyện, địa chỉ cụ thể (số nhà, đường, phường xã), chọn khu vực giao hàng ("Nội thành TP. Hồ Chí Minh"; "Các tỉnh miền Nam"; "Miền Trung, Tây Nguyên"; "Miền Bắc"), tích "Đặt làm mặc định" nếu muốn, bấm "Thêm địa chỉ" | Kiểm tra họ tên người nhận 2–60 ký tự, số điện thoại 10 chữ số bắt đầu bằng 0, địa chỉ cụ thể không trống và tối đa 160 ký tự, quận huyện và tỉnh thành không trống, tối đa 60 ký tự, khu vực có trong danh sách; lưu vào sổ, cờ nội thành theo khu vực đã chọn; địa chỉ đầu tiên hoặc có tích mặc định thì thành mặc định và địa chỉ mặc định cũ bỏ mặc định; báo "Đã thêm địa chỉ vào sổ" |
| 4 | Bấm "Sửa" ở một địa chỉ, đổi nội dung, bấm "Lưu địa chỉ" | Kiểm tra địa chỉ thuộc khách đang đăng nhập và các ô như bước 3; lưu, báo "Đã sửa địa chỉ" |
| 5 | Bấm "Đặt mặc định" ở một địa chỉ | Đặt địa chỉ đó làm mặc định, các địa chỉ khác bỏ mặc định |
| 6 | Bấm "Xoá" ở một địa chỉ | Hỏi "Xoá địa chỉ của … khỏi sổ địa chỉ?"; khách đồng ý thì xoá khỏi sổ; xoá địa chỉ mặc định thì địa chỉ còn lại đứng đầu thành mặc định; báo "Đã xoá địa chỉ" |

**Luồng thay thế:**
- `1a.` Chưa đăng nhập: chuyển sang trang đăng nhập (UC-HT-01), đăng nhập xong quay lại trang Tài khoản.
- `2a.` Ô sai dạng: báo lỗi, không lưu.
- `2b.` Số điện thoại đã dùng cho tài khoản khác: báo "Số điện thoại này đã dùng cho tài khoản khác", không lưu.
- `3a.` Ô sai hoặc trống, chưa chọn khu vực: báo lỗi (ví dụ "Bạn chọn khu vực giao hàng của địa chỉ."), không lưu; biểu mẫu thêm địa chỉ giữ lại các ô khách đã nhập để sửa.
- `4a.` Địa chỉ không thuộc khách đang đăng nhập (sửa tay đường dẫn): báo "Không tìm thấy địa chỉ", không đổi gì.
- `4b.` Ô sai khi sửa: báo lỗi, mở lại biểu mẫu sửa của địa chỉ đó.
- `6a.` Khách bấm "Huỷ" ở hộp hỏi xác nhận: không xoá.

**Ngoại lệ:** lỗi khi lưu thì dữ liệu giữ như cũ, báo khách thử lại; việc đặt mặc định và bỏ mặc định ở địa chỉ khác làm trong một giao dịch nên không có lúc hai địa chỉ cùng mặc định.

**Quy tắc nghiệp vụ:** `YC-MH-02` (tài khoản để lưu địa chỉ, xem đơn cũ); `YC-PCN-02` (khách chỉ thấy và sửa hồ sơ, địa chỉ của chính mình); `YC-MH-04` (khách xem lại các lần đồng ý đã ghi);
khu vực giao quyết định phí giao và có lắp đặt hay không ở UC-MH-04 (bảng `KhuVucGiao` do Quản lý cửa hàng sửa ở UC-DH-07); địa chỉ mới nhập ở UC-MH-04 vào sổ khi khách tích "Lưu địa chỉ này" (luồng `2b` của UC-MH-04);
đổi mật khẩu thuộc UC-HT-06, không làm ở đây.

**Ghi chú hiện thực:** khi sửa địa chỉ mà ô sai, biểu mẫu mở lại với dữ liệu đã lưu chứ không giữ nội dung vừa gõ (luồng `4b`); lỗi ở "Lưu hồ sơ" cũng hiện lại dữ liệu đã lưu. Hỏi xác nhận xoá dùng hộp thoại của trình duyệt.

![Sơ đồ hoạt động UC-MH-02](so-do/hd-uc-mh-02.png)

## UC-MH-03 Quản lý giỏ hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-03 Quản lý giỏ hàng |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai; Khách hàng (kế thừa Khách vãng lai) |
| Tác nhân phụ | Không có |
| Mô tả | Khách gom các mẫu máy muốn mua vào giỏ, sửa số lượng, chọn có lắp đặt hay không, bỏ mẫu máy và xem tạm tính trước khi đặt hàng |
| Điều kiện trước | Không bắt buộc đăng nhập. Mẫu máy đang bán và đã có giá (UC-SP-03) |
| Điều kiện sau | Giỏ hàng (giữ theo phiên làm việc của trình duyệt, không lưu CSDL) có các dòng: mẫu máy, số lượng, có lắp đặt hay không. Không dữ liệu nào trong CSDL đổi; giỏ không giữ hàng trong kho |
| Màn hình | `giao-dien/khach/chi-tiet.html` (nút "Thêm vào giỏ", "Mua ngay") → `giao-dien/khach/gio-hang.html` |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Ở trang chi tiết mẫu máy, chọn số lượng, tích "Cần lắp đặt" nếu mẫu máy cần lắp, bấm "Thêm vào giỏ" | Kiểm tra mẫu máy đang bán, đã có giá; số lượng cộng với số đã có trong giỏ không vượt tồn khả dụng và không quá 20 chiếc mỗi mẫu |
| 2 | | Thêm dòng vào giỏ (mẫu đã có thì cộng số lượng); **không chuyển trang**: khách ở lại trang chi tiết, số món trên biểu tượng giỏ ở đầu trang tăng lên, hiện thông báo nhỏ "Đã thêm vào giỏ hàng" kèm liên kết "Xem giỏ hàng" |
| 3 | Bấm biểu tượng giỏ hoặc "Xem giỏ hàng" | Hiện từng dòng: ảnh, tên, đơn giá sau khuyến mãi, số lượng, thành tiền, ô lắp đặt (mẫu cần lắp), cảnh báo "Đã ngừng bán", "Tạm hết hàng", "Chỉ còn n chiếc"; khung tạm tính: tiền hàng, giảm giá, phí lắp đặt dự kiến, tổng, ghi chú ngưỡng miễn phí lắp và ngưỡng đặt cọc |
| 4 | Bấm "+", "−" ở một dòng | Kiểm tra số lượng mới không vượt tồn khả dụng, không quá 20; cập nhật dòng và tạm tính |
| 5 | Bật hoặc tắt "Lắp đặt" ở một dòng | Ghi lựa chọn, tính lại phí lắp dự kiến |
| 6 | Bấm "Xoá" ở một dòng | Bỏ mẫu máy khỏi giỏ, báo "Đã bỏ sản phẩm khỏi giỏ hàng" |
| 7 | Bấm "Tiến hành đặt hàng" | Chuyển sang UC-MH-04 Đặt hàng |

**Luồng thay thế:**
- `1a.` Khách bấm "Mua ngay": thêm vào giỏ như bước 1, 2 rồi chuyển thẳng sang trang đặt hàng (UC-MH-04).
- `1b.` Mẫu máy ngừng bán hoặc chưa có giá: báo "Sản phẩm … hiện không bán", ở lại trang chi tiết.
- `1c.` Hết hàng hoặc số lượng vượt tồn khả dụng: báo "Sản phẩm … chỉ còn n chiếc, giỏ của bạn đã có m", không thêm.
- `1d.` Quá 20 chiếc một mẫu: báo "Mỗi mẫu máy đặt tối đa 20 chiếc trên một đơn".
- `1e.` Trình duyệt tắt JavaScript hoặc không gửi được yêu cầu nền: biểu mẫu gửi theo cách thường, thêm xong thì chuyển sang trang giỏ (bước 3), lỗi `1b`–`1d` hiện lại ở trang chi tiết.
- `1f.` Khách hàng bấm "Mua lại" ở một đơn Hoàn thành (UC-MH-11): các mẫu máy của đơn được cho vào giỏ, rồi làm tiếp từ bước 3.
- `3a.` Giỏ trống: hiện "Giỏ hàng đang trống" và nút tiếp tục mua sắm; không cho đặt hàng.
- `3b.` Có dòng ngừng bán, hết hàng hoặc vượt tồn (giá, tồn đổi sau khi thêm): đánh dấu dòng đó, ẩn nút "Tiến hành đặt hàng" tới khi khách sửa số lượng hoặc xoá dòng.
- `4a.` Giảm số lượng về 0: bỏ dòng khỏi giỏ.
- `4b.` Tăng quá tồn khả dụng: báo "Mẫu máy này chỉ còn n chiếc", giữ số lượng cũ.

**Ngoại lệ:** phiên làm việc hết hạn (bỏ trình duyệt lâu) thì giỏ mất; mẫu máy không còn trong CSDL thì tự bỏ khỏi giỏ khi tính lại.

**Quy tắc nghiệp vụ:** `YC-MH-11` (thêm nhiều mẫu máy, sửa số lượng, chọn lắp đặt, giữ giỏ khi chưa đăng nhập); QĐ1 (giá, khuyến mãi theo bảng giá đã duyệt), QĐ3 (giá đã gồm VAT, phí ghi riêng), QĐ5 (miễn phí lắp đơn trên 5 triệu đồng) của BUC-02.
Tồn khả dụng là số chiếc còn trong kho trừ số đang giữ cho đơn Chờ xác nhận, Đã xác nhận; giỏ không giữ hàng nên tồn được kiểm lại ở UC-MH-04.

**Ghi chú hiện thực:** giỏ lưu trong phiên (chốt ở chương 5), đăng nhập giữa chừng vẫn giữ giỏ nhưng giỏ không đi theo tài khoản sang thiết bị khác; tạm tính ở trang giỏ luôn tính như đơn nội thành (phí giao 0), phí giao và phí lắp thật tính lại ở UC-MH-04 khi khách chọn khu vực giao.
Thêm vào giỏ không chuyển trang chỉ có ở trang chi tiết mẫu máy (`static/js/gio-hang-bay.js` gửi `/gio-hang/them` kèm `X-Requested-With`, máy chủ trả JSON gồm thông báo và số món).

![Sơ đồ hoạt động UC-MH-03](so-do/hd-uc-mh-03.png)

## UC-MH-04 Đặt hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-04 Đặt hàng |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai; Khách hàng (kế thừa Khách vãng lai) dùng được và có sẵn địa chỉ trong sổ địa chỉ |
| Tác nhân phụ | Không có |
| Mô tả | Khách xác nhận các mẫu máy trong giỏ, nhập thông tin nhận hàng, chọn lắp đặt và cách thanh toán, xem lại đủ chi tiết đơn rồi đồng ý đặt, để cửa hàng có đơn hàng chờ gọi xác nhận |
| Điều kiện trước | Giỏ hàng có ít nhất một mẫu máy đang bán (UC-MH-03). Không bắt buộc đăng nhập |
| Điều kiện sau | Có một `DonHang` mới (mã đơn, ngày đặt, người nhận và số điện thoại, địa chỉ giao ghép từ địa chỉ cụ thể, quận huyện, tỉnh thành, cờ nội thành theo khu vực giao, có lắp đặt hay không, tiền hàng, tiền giảm, phí giao, phí lắp, tổng tiền, tiền cọc nếu có, cách thanh toán) với các `ChiTietDonHang` lưu tên và giá lúc đặt; đơn ở trạng thái **Chờ xác nhận**, `trangThaiThanhToan` là Chưa thanh toán; thêm một dòng `LichSuTrangThaiDon`; thêm hai hoặc ba `LanDongY` (Điều kiện giao dịch, Dùng dữ liệu để giao hàng, lắp đặt, bảo hành, và Nhận tin khuyến mãi nếu khách tích) gắn với đơn và với khách nếu đã đăng nhập; mã giảm giá đã dùng tăng một lượt; giỏ hàng trống. Đơn hiện đầu danh sách chờ xác nhận của UC-DH-01 |
| Màn hình | `giao-dien/khach/gio-hang.html` → `giao-dien/khach/dat-hang.html` → `giao-dien/khach/hoan-tat.html`; website có thêm bước `xac-nhan.html` (xem lại đơn, ba ô đồng ý) giữa trang đặt hàng và trang hoàn tất |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm "Tiến hành đặt hàng" ở trang giỏ hàng | Kiểm tra từng mẫu máy trong giỏ còn bán, còn hàng; hiện trang đặt hàng kèm tóm tắt giỏ. Khách đã đăng nhập thì điền sẵn họ tên, số điện thoại, email và địa chỉ mặc định trong sổ địa chỉ (cả khu vực giao của địa chỉ đó) |
| 2 | Nhập họ tên, số điện thoại, tỉnh hoặc thành phố, quận hoặc huyện, địa chỉ cụ thể; email và ghi chú nếu muốn | Kiểm tra họ tên 2–60 ký tự, số điện thoại 10 chữ số bắt đầu bằng 0, email đúng dạng nếu có, tỉnh thành và quận huyện không trống (tối đa 60 ký tự), địa chỉ cụ thể không trống (tối đa 160 ký tự), ghi chú tối đa 300 ký tự |
| 3 | Chọn khu vực giao hàng (mỗi khu vực ghi cách giao, phí giao và ngưỡng miễn phí giao); chọn có lắp đặt hay không với từng mẫu máy cần lắp | Tính phí giao theo khu vực: Nội thành TP. Hồ Chí Minh miễn phí; các khu vực tỉnh thu phí giao của khu vực (miền Nam 250 000 đ, miền Trung, Tây Nguyên 400 000 đ, miền Bắc 500 000 đ), miễn phí khi giá trị đơn sau giảm đạt ngưỡng của khu vực (20, 30, 40 triệu đồng); tính phí lắp (chỉ đơn nội thành có mẫu chọn lắp: miễn phí khi giá trị đơn sau giảm trên 5 triệu đồng, dưới đó 250 000 đ một đơn); hiện ngay trên tóm tắt đơn |
| 4 | Chọn cách thanh toán: tiền mặt khi nhận hàng hoặc thanh toán trực tuyến qua cổng | Nếu tổng tiền trên 10 triệu đồng thì hiện số tiền cọc phải trả trực tuyến (10 % tổng tiền) |
| 5 | Bấm "Xem lại đơn" | Kiểm tra lại các ô và khu vực giao; hiện màn hình xác nhận: mẫu máy, số lượng, đơn giá, khuyến mãi, khu vực giao (cửa hàng tự giao hay gửi đơn vị vận chuyển), tiền hàng, tiền giảm, phí giao, phí lắp, tiền cọc, tổng tiền, cách thanh toán; ô đồng ý điều kiện giao dịch, ô đồng ý dùng dữ liệu để giao hàng, lắp đặt, bảo hành, ô đồng ý nhận tin khuyến mãi, cả ba ô **không tích sẵn** |
| 6 | Tích ô đồng ý điều kiện giao dịch và ô đồng ý dùng dữ liệu để giao hàng, bảo hành; bấm "Đặt hàng" | Kiểm tra hai ô bắt buộc đã tích; **khoá các dòng mẫu máy trong giỏ** (theo mã tăng dần) và khoá dòng mã giảm giá nếu mã có giới hạn lượt, để hai khách đặt cùng lúc không bán quá số còn trong kho hoặc quá số lượt của mã; tính lại giá, tồn khả dụng, mã giảm giá, phí giao và so tổng tiền với tổng khách đã xem |
| 7 | | Tạo đơn hàng với mã đơn mới, lưu giá lúc đặt, trạng thái Chờ xác nhận; ghi lịch sử trạng thái; tăng lượt dùng mã giảm giá; lưu các lần đồng ý (mục đích, thời điểm, đơn, khách); lưu địa chỉ vào sổ nếu khách chọn; làm trống giỏ |
| 8 | | Hiện trang "Đặt hàng thành công": mã đơn, tóm tắt đơn, lời nhắn nhân viên sẽ gọi xác nhận trong giờ làm việc, hướng dẫn tra đơn bằng số điện thoại và mã đơn. Đơn có tiền cọc hoặc chọn trả trực tuyến thì hiện thêm nút "Thanh toán ngay" dẫn sang UC-MH-05; đơn chọn trả trực tuyến còn ghi hạn thanh toán, quá hạn thì hệ thống tự huỷ (UC-MH-12) |

**Luồng thay thế:**
- `1a.` Có mẫu máy đã ngừng bán hoặc hết hàng: báo tên mẫu máy đó, cho khách bỏ khỏi đơn hoặc quay lại giỏ hàng.
- `2a.` Để trống ô bắt buộc hoặc ô sai dạng: báo ngay dưới ô đó, giữ dữ liệu đã nhập, không cho đi tiếp.
- `2b.` Khách hàng đã đăng nhập chọn địa chỉ khác trong sổ địa chỉ (người nhận, địa chỉ và khu vực lấy theo địa chỉ đó) hoặc nhập địa chỉ mới; địa chỉ mới chỉ lưu vào sổ khi khách tích "Lưu địa chỉ này".
- `3a.` Chưa chọn khu vực hoặc khu vực không có trong danh sách: báo "Bạn chưa chọn khu vực giao hàng.", không cho đi tiếp.
- `3b.` Khu vực ngoài nội thành: báo đơn gửi đơn vị vận chuyển và cửa hàng không lắp đặt; các lựa chọn lắp đặt không được tính (QĐ4); ghi chú đơn thêm "Khu vực giao: …".
- `4a.` Khách nhập mã giảm giá: thực hiện UC-MH-08 Áp mã giảm giá, tính lại tổng tiền rồi quay lại bước 4. Mỗi đơn chỉ nhận một khuyến mãi giảm giá (mã hoặc khuyến mãi theo mẫu máy, hệ thống chọn mức có lợi hơn), mã mới thay mã cũ (QĐ2).
- `5a.` Khách bấm "Sửa": quay lại bước 2 (thông tin nhận hàng) hoặc trang giỏ hàng (số lượng), giữ nguyên dữ liệu đã nhập.
- `6a.` Chưa tích ô đồng ý điều kiện giao dịch hoặc ô đồng ý dùng dữ liệu để giao hàng: báo cần đồng ý mới đặt được. Ô nhận tin khuyến mãi không bắt buộc.
- `6b.` Giá, khuyến mãi hoặc phí đã đổi từ lúc khách xem lại: báo "Giá hoặc khuyến mãi vừa thay đổi, tổng tiền mới là …", quay lại bước 5 để khách xem lại.
- `6c.` Tồn khả dụng không còn đủ (khách khác vừa đặt hết): báo "Có mẫu máy không đặt được: …", khách bỏ khỏi đơn hoặc sửa số lượng ở giỏ hàng.
- `6d.` Mã giảm giá vừa hết hạn hoặc hết lượt: báo lý do, không tạo đơn (luồng `7c` của UC-MH-08).
- `8a.` Khách không trả cọc trực tuyến: đơn vẫn ở trạng thái Chờ xác nhận, ghi "chưa cọc"; nhân viên bán hàng xử lý khi gọi xác nhận (UC-DH-01).

**Ngoại lệ:** mất kết nối hoặc lỗi lưu khi bấm "Đặt hàng" thì không tạo đơn dở dang, giỏ hàng giữ nguyên, báo "Chưa đặt được đơn, vui lòng thử lại"; khách bấm "Đặt hàng" hai lần liên tiếp thì chỉ tạo một đơn (mã lượt đặt dùng một lần);
hai khách cùng đặt mẫu máy chỉ còn một chiếc thì người khoá được dòng mẫu máy trước đặt được, người sau đợi khoá rồi thấy tồn đã hết (luồng `6c`).

**Quy tắc nghiệp vụ:** QĐ2 (một khuyến mãi giảm giá và một quà tặng), QĐ3 (giá đã gồm VAT, phí ghi riêng), QĐ4, QĐ5 (giao và lắp nội thành, đơn tỉnh gửi đơn vị vận chuyển), QĐ7 (cọc 10–20% đơn có tiền hàng trên 10 triệu đồng; trên website mức đơn và tỷ lệ cọc do chủ cửa hàng đặt) của BUC-02;
`YC-MH-01` (đặt không cần tài khoản), `YC-MH-03` (màn hình xác nhận đủ thông tin, khách sửa được rồi đồng ý điều kiện giao dịch), `YC-MH-04` (ô đồng ý không tích sẵn, tách mục đích, lưu lần đồng ý), `YC-MH-06` (cọc cho đơn giá trị cao và đơn giao tỉnh), `YC-DH-03` (phí giao theo khu vực và ngưỡng giá trị đơn, hiện trước khi đặt; bảng phí do Quản lý cửa hàng sửa ở UC-DH-07), `YC-SP-08` (đổi giá không làm đổi giá trên đơn đã đặt).

**Ghi chú hiện thực:** phí giao tính theo khu vực khách chọn (4 khu vực trong bảng `KhuVucGiao`), chưa theo khoảng cách như `YC-DH-03`; tiền cọc chỉ theo ngưỡng tổng tiền trên 10 triệu đồng với tỷ lệ cố định 10 %, **chưa có cọc riêng cho đơn giao tỉnh** (`YC-MH-06`); cách thanh toán chỉ có tiền mặt khi nhận và cổng thanh toán (chuyển khoản, QR, thẻ chọn ở UC-MH-05), chưa có trả góp.

![Sơ đồ hoạt động UC-MH-04](so-do/hd-uc-mh-04.png)

## UC-MH-05 Thanh toán trực tuyến

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-05 Thanh toán trực tuyến |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai; Khách hàng (kế thừa Khách vãng lai) |
| Tác nhân phụ | Cổng thanh toán (hệ thống bên ngoài nhận tiền và báo kết quả) |
| Mô tả | Khách trả tiền cọc hoặc toàn bộ tiền đơn qua cổng thanh toán (chuyển khoản hoặc QR, thẻ) để giữ đơn, hệ thống ghi số tiền đã trả vào đơn theo kết quả cổng gửi về |
| Điều kiện trước | Đơn đã tạo ở UC-MH-04, đang ở trạng thái Chờ xác nhận hoặc Đã xác nhận và còn số tiền phải trả trực tuyến (tiền cọc chưa trả hoặc khách chọn trả trước); khách mở từ trang Đặt hàng thành công hoặc từ kết quả tra đơn (UC-MH-06) |
| Điều kiện sau | Thành công: có một giao dịch thanh toán gắn với đơn (mã giao dịch của cổng, số tiền, loại tiền cọc hay trả đủ, thời điểm); số tiền đã trả của đơn tăng; trả đủ thì `trangThaiThanhToan` là Đã thanh toán, mới trả cọc thì đơn ghi tiền cọc đã nhận. Không thành công: đơn và trạng thái thanh toán giữ nguyên |
| Màn hình | Chưa có, thiết kế ở tuần 14 (trang chọn cách trả và trang kết quả; trang quét QR, nhập thẻ do cổng thanh toán cung cấp) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm "Thanh toán ngay" | Hiện mã đơn, số tiền phải trả (tiền cọc hoặc phần còn lại), hai cách trả: chuyển khoản hoặc QR, thẻ |
| 2 | Chọn cách trả, bấm "Thanh toán" | Tạo yêu cầu thanh toán (mã đơn, số tiền, hạn hiệu lực), gửi sang Cổng thanh toán và chuyển khách sang trang của cổng |
| 3 | Quét QR hoặc nhập thẻ trên trang của Cổng thanh toán, xác nhận trả tiền | Chờ kết quả từ Cổng thanh toán |
| 4 | Cổng thanh toán gửi kết quả giao dịch về hệ thống | Kiểm tra kết quả đúng do cổng gửi, đúng mã đơn và số tiền; **khoá dòng đơn hàng** rồi kiểm lại đơn vẫn cần thanh toán (chưa bị huỷ, chưa trả đủ); ghi giao dịch, cộng số tiền đã trả vào đơn, cập nhật trạng thái thanh toán |
| 5 | | Hiện trang kết quả: mã giao dịch, số tiền đã trả, số tiền còn phải trả khi nhận hàng; gửi email xác nhận nếu đơn có email |

**Luồng thay thế:**
- `1a.` Đơn đã ở trạng thái Đã huỷ hoặc đã trả đủ: báo "Đơn không cần thanh toán", không cho đi tiếp.
- `1b.` Đơn phải cọc nhưng khách muốn trả hết: khách chọn "Trả toàn bộ", số tiền phải trả đổi thành phần còn lại của đơn.
- `3a.` Khách bấm huỷ trên trang cổng hoặc giao dịch bị từ chối: cổng báo không thành công, hệ thống giữ nguyên đơn, báo khách và cho thử lại từ bước 1; đơn không thuộc diện phải cọc thì khách được đổi sang trả tiền khi nhận hàng.
- `3b.` Hết hạn hiệu lực của yêu cầu mà chưa có kết quả: hệ thống huỷ yêu cầu, đơn giữ nguyên; khách thanh toán lại từ trang tra đơn (UC-MH-06).
- `4a.` Kết quả có số tiền khác số tiền yêu cầu hoặc không xác minh được do cổng gửi: không cộng vào đơn, lưu lại để kế toán đối chiếu.
- `4b.` Trong lúc khách đang trả thì đơn vừa bị huỷ (khách huỷ ở UC-MH-07, nhân viên huỷ, hoặc hệ thống tự huỷ do quá hạn ở UC-MH-12): sau khi khoá đơn hệ thống thấy đơn không còn cần thanh toán, báo "Đơn không cần thanh toán", không ghi giao dịch.

**Ngoại lệ:** khách mất kết nối sau khi đã trả trên trang cổng thì kết quả cổng gửi về vẫn được ghi, khách xem lại ở UC-MH-06; cổng gửi lại cùng một kết quả nhiều lần thì chỉ ghi một lần theo mã giao dịch;
ghi kết quả thanh toán, huỷ đơn và tự huỷ đơn cùng khoá dòng đơn hàng nên không có đơn vừa Đã huỷ vừa ghi nhận tiền trả.

**Quy tắc nghiệp vụ:** QĐ6 (các cách trả tiền), QĐ7 (cọc), QĐ8, QĐ9 (hoàn cọc khi huỷ, hoàn theo cách khách đã trả) của BUC-02; `YC-MH-05` (tiền mặt khi nhận, chuyển khoản hoặc QR, thẻ, trả góp qua công ty tài chính),
`YC-MH-06` (cọc trực tuyến, mức cọc do chủ đặt, ghi số tiền cọc trên đơn), `YC-PCN-06` (phí cổng thanh toán tính riêng theo giao dịch). Website không lưu số thẻ của khách, chỉ lưu mã giao dịch do cổng trả về (nhóm đặt, cùng hướng `YC-PCN-02`).

![Sơ đồ hoạt động UC-MH-05](so-do/hd-uc-mh-05.png)

## UC-MH-06 Theo dõi đơn hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-06 Theo dõi đơn hàng |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai (tra bằng số điện thoại kèm mã đơn); Khách hàng (kế thừa Khách vãng lai, xem thêm danh sách đơn của tài khoản) |
| Tác nhân phụ | Không có |
| Mô tả | Khách nhập số điện thoại đã dùng khi đặt và mã đơn để biết đơn đang ở trạng thái nào, ngày giờ hẹn giao lắp, tiền đã trả và còn phải trả, chứng từ của đơn, không phải nhắn hỏi nhân viên |
| Điều kiện trước | Đơn đã được tạo (UC-MH-04). Không bắt buộc đăng nhập |
| Điều kiện sau | Không dữ liệu đơn nào bị sửa; hệ thống chỉ đếm số lần tra sai để chống dò mã đơn |
| Màn hình | Chưa có, thiết kế ở tuần 14 (trang tra cứu đơn đặt link ở chân trang và trang chi tiết đơn) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở "Tra cứu đơn hàng" ở chân trang hoặc từ trang Đặt hàng thành công | Hiện ô số điện thoại và ô mã đơn |
| 2 | Nhập số điện thoại, mã đơn, bấm "Tra cứu" | Kiểm tra hai ô không để trống, đúng dạng |
| 3 | | Tìm đơn có mã đơn trùng và số điện thoại người đặt trùng |
| 4 | | Hiện chi tiết đơn: mã đơn, ngày đặt, mẫu máy, số lượng, tổng tiền, tiền đã trả, tiền còn phải trả, cách thanh toán; trạng thái đơn (Chờ xác nhận, Đã xác nhận, Đang giao, Hoàn thành, Giao không thành công, Đã huỷ, Đã trả hàng, nhãn màu theo phần chung) kèm các mốc đổi trạng thái; ngày và khung giờ hẹn giao lắp nếu đã hẹn; đơn vị vận chuyển và mã vận đơn với đơn đi tỉnh; số điện thoại cửa hàng. Địa chỉ và số điện thoại người nhận hiện che bớt một phần |
| 5 | Bấm "Xem hoá đơn" | Hiện số, ký hiệu hoá đơn và đường dẫn tra cứu hoá đơn điện tử; cho tải, in |

**Luồng thay thế:**
- `1a.` Khách hàng đã đăng nhập mở "Đơn hàng của tôi": hệ thống liệt kê các đơn gắn tài khoản, mới nhất trước; khách chọn một đơn rồi đi tiếp bước 4, không cần nhập số điện thoại và mã đơn.
- `2a.` Để trống hoặc sai dạng: báo ngay dưới ô đó.
- `3a.` Không có đơn khớp: báo chung "Không tìm thấy đơn với số điện thoại và mã đơn này", không nói rõ sai ô nào.
- `3b.` Tra sai 5 lần liên tiếp: tạm khoá tra cứu 15 phút (cùng mức của UC-HT-01).
- `4a.` Đơn còn tiền cọc hoặc tiền trả trước chưa trả: hiện nút "Thanh toán ngay" (UC-MH-05).
- `4b.` Đơn đang Chờ xác nhận: hiện nút "Huỷ đơn" (UC-MH-07). Đơn Đã xác nhận: hiện số điện thoại cửa hàng để khách gọi huỷ, nhân viên bán hàng huỷ ở UC-DH-01 nếu máy chưa xuất kho.
- `4c.` Đơn Đã huỷ hoặc Giao không thành công: hiện lý do và số tiền đã hoàn (trạng thái thanh toán Đã hoàn tiền).
- `5a.` Đơn chưa có hoá đơn: không hiện nút, ghi "Hoá đơn lập khi giao hàng" (QĐ11).

**Ngoại lệ:** lỗi truy vấn hoặc mất kết nối thì báo "Chưa tra được, vui lòng thử lại", không hiện dữ liệu dở dang.

**Quy tắc nghiệp vụ:** `YC-MH-08` (tra bằng số điện thoại kèm mã đơn, thấy trạng thái và ngày giờ hẹn giao lắp), `YC-MH-09` (huỷ khi chưa xuất kho), `YC-MH-10` (xem, tải, in hoá đơn và chứng từ),
`YC-PCN-02` (chỉ vai được giao mới xem đủ số điện thoại, địa chỉ khách, nên trang tra cứu che bớt), `YC-PCN-04` (hoá đơn lấy từ phần mềm hoá đơn điện tử, website chỉ lưu số, ký hiệu, đường dẫn tra cứu); QĐ11 của BUC-02.

![Sơ đồ hoạt động UC-MH-06](so-do/hd-uc-mh-06.png)

## UC-MH-07 Huỷ đơn hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-07 Huỷ đơn hàng |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai; Khách hàng (kế thừa Khách vãng lai) |
| Tác nhân phụ | Không có |
| Mô tả | Khách tự huỷ đơn còn Chờ xác nhận và nêu lý do, để cửa hàng không phải gọi xác nhận đơn khách không mua nữa và khách được hoàn số tiền đã trả |
| Điều kiện trước | Khách đã mở được chi tiết đơn qua UC-MH-06 (tra đúng số điện thoại và mã đơn, hoặc đơn của tài khoản đang đăng nhập); đơn đang ở trạng thái Chờ xác nhận |
| Điều kiện sau | Đơn ở trạng thái **Đã huỷ**, có lý do huỷ; thêm một dòng `LichSuTrangThaiDon` (Chờ xác nhận → Đã huỷ, ghi "Khách huỷ"); đơn đã trả cọc hoặc trả trước thì thêm `GiaoDichThanhToan` loại Hoàn tiền theo đúng cách khách đã trả và `trangThaiThanhToan` là Đã hoàn tiền; mã giảm giá đơn đã dùng được trả lại một lượt; số máy đang giữ cho đơn trở lại tồn khả dụng |
| Màn hình | Trang chi tiết đơn, khung "Huỷ đơn" (`website/…/templates/khach/chi-tiet-don.html`); `giao-dien/khach/` chưa có trang mẫu |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Ở trang chi tiết đơn (UC-MH-06), xem khung "Huỷ đơn" | Hiện lời nhắn đơn đang chờ xác nhận nên khách tự huỷ được, tiền cọc đã trả được hoàn đủ theo cách đã trả; ô lý do huỷ |
| 2 | Nhập lý do, bấm "Huỷ đơn" | Kiểm tra lý do không để trống, không quá 200 ký tự; hỏi "Bạn chắc chắn huỷ đơn DH…?" |
| 3 | Bấm "Đồng ý" | Kiểm tra khách được xem đơn này; **khoá dòng đơn hàng** rồi kiểm lại đơn vẫn Chờ xác nhận |
| 4 | | Đổi đơn sang Đã huỷ, ghi lý do, ghi lịch sử trạng thái |
| 5 | | Ghi khoản hoàn số tiền đã trả theo đúng cách khách đã trả, đổi trạng thái thanh toán sang Đã hoàn tiền; trả lại lượt dùng mã giảm giá của đơn |
| 6 | | Hiện lại chi tiết đơn với thông báo "Đã huỷ đơn DH…", nhãn Đã huỷ, lý do huỷ và số tiền đã hoàn |

**Luồng thay thế:**
- `1a.` Đơn Đã xác nhận: không có khung huỷ, hiện số điện thoại cửa hàng để khách gọi; nhân viên bán hàng huỷ ở UC-DH-01 nếu máy chưa xuất kho (`YC-MH-09`).
- `1b.` Đơn Đang giao trở đi: không huỷ trên website; khách từ chối nhận thì đơn thành Giao không thành công (UC-DH-03), đã nhận thì đổi trả (UC-DH-06).
- `2a.` Lý do trống hoặc quá 200 ký tự: báo ngay ở ô lý do, không huỷ.
- `3a.` Khách bấm "Không": giữ nguyên đơn, quay lại chi tiết đơn.
- `3b.` Đơn vừa được nhân viên xác nhận trong lúc khách đang mở trang: báo "Đơn đã được cửa hàng xác nhận, bạn gọi 0339 999 999 để được hỗ trợ huỷ", không đổi gì.
- `3c.` Phiên không có quyền xem đơn (mở thẳng đường dẫn): chuyển về trang tra cứu đơn (UC-MH-06).
- `5a.` Đơn chưa trả đồng nào: không tạo khoản hoàn tiền, trạng thái thanh toán giữ Chưa thanh toán.

**Ngoại lệ:** lỗi khi ghi thì không đổi gì; đổi trạng thái, ghi hoàn tiền và trả lượt mã giảm giá chạy trong một giao dịch nên không có đơn đã huỷ mà chưa ghi hoàn tiền;
đơn bị khoá trong lúc huỷ nên kết quả thanh toán (UC-MH-05), nhân viên xác nhận (UC-DH-01) hay hệ thống tự huỷ (UC-MH-12) đến cùng lúc phải chờ, xong mới kiểm lại trạng thái; đơn đã bị hệ thống tự huỷ thì khách không còn thấy khung huỷ.

**Quy tắc nghiệp vụ:** QĐ8 (huỷ trước khi xuất kho được hoàn đủ tiền cọc), QĐ9 (tiền hoàn trả theo đúng cách khách đã trả) của BUC-02; `YC-MH-09` (khách tự huỷ đơn còn Chờ xác nhận);
bảng chuyển trạng thái ở `lop-va-trang-thai-chung.md` mục 4 (Chờ xác nhận → Đã huỷ do khách, UC-MH-07); `YC-PCN-01` (không xoá đơn, chỉ đổi trạng thái).

**Ghi chú hiện thực:** website không hỏi lại "Bạn chắc chắn…" (ô lý do bắt buộc thay cho bước xác nhận, bước 3 gộp vào bước 2); khoản hoàn tiền được ghi ngay ở trạng thái Thành công với mã `HOAN-<mã đơn>-<thời điểm>`, chưa có bước kế toán chuyển trả tiền thật qua cổng hoặc chuyển khoản.

![Sơ đồ hoạt động UC-MH-07](so-do/hd-uc-mh-07.png)

## UC-MH-08 Áp mã giảm giá

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-08 Áp mã giảm giá |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai (chạy bên trong UC-MH-04, `<<extend>>` tại bước 4) |
| Tác nhân phụ | Không có |
| Mô tả | Khi đặt hàng, khách nhập một mã giảm giá cửa hàng đã phát hành (UC-SP-04); hệ thống kiểm mã còn dùng được và trừ tiền giảm vào đơn |
| Điều kiện trước | Khách đang ở bước 4 của UC-MH-04 (trang đặt hàng), giỏ không trống; mã do Quản lý cửa hàng tạo ở UC-SP-04 |
| Điều kiện sau | Bản nháp đơn gắn mã và tổng tiền mới đã trừ tiền giảm (nếu mã lợi hơn khuyến mãi theo mẫu máy), hoặc giữ khuyến mãi theo mẫu máy kèm lời giải thích (nếu mã kém lợi hơn); lượt dùng của mã chỉ tăng khi đơn đặt thành công (bước 7 của UC-MH-04), khách không đặt thì mã không đổi |
| Màn hình | `website/…/templates/khach/dat-hang.html`: ô "Mã giảm giá", nút "Áp dụng mã" |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Nhập mã, bấm "Áp dụng mã" | Giữ lại các thông tin khách đã nhập trên trang đặt hàng |
| 2 | | Tìm khuyến mãi loại mã giảm giá có mã trùng mã đã nhập (không phân biệt chữ hoa, chữ thường) |
| 3 | | Kiểm tra mã: đang chạy, đã tới ngày bắt đầu, chưa qua ngày kết thúc, còn lượt dùng, giá trị đơn (sau khuyến mãi theo mẫu máy) đạt mức đơn tối thiểu |
| 4 | | Xét phạm vi của mã: mã có thể giới hạn theo một thương hiệu và/hoặc một danh sách mẫu máy (UC-SP-04); cộng thành tiền của các dòng giỏ thuộc phạm vi làm nền tính giảm (mã không giới hạn thì nền là cả đơn) |
| 5 | | Tính tiền giảm của mã trên nền đó: theo phần trăm (không quá mức giảm tối đa của mã) hoặc số tiền cố định, không vượt nền |
| 6 | | So tiền giảm của mã với tổng khuyến mãi theo mẫu máy đang có trong đơn; **mỗi đơn chỉ nhận một khuyến mãi giảm giá**: mã giảm nhiều hơn thì đơn dùng mã và bỏ khuyến mãi theo mẫu máy, ngược lại đơn giữ khuyến mãi theo mẫu máy và không dùng mã |
| 7 | | Hiện lại trang đặt hàng: tiền giảm, tổng tiền, phí giao, phí lắp, tiền cọc tính lại; thông báo "Đã áp mã …. Mỗi đơn chỉ dùng một mã, mã mới sẽ thay mã cũ" hoặc lời giải thích bên nào lợi hơn (ví dụ "Mã … giảm …, lợi hơn khuyến mãi theo mẫu máy (…) nên đơn dùng mã và bỏ khuyến mãi theo mẫu máy"); quay lại bước 4 của UC-MH-04 |

**Luồng thay thế:**
- `2a.` Không có mã: báo "Mã giảm giá không tồn tại" dưới ô mã, đơn tính như không có mã.
- `3a.` Mã đang tạm dừng: báo "Mã giảm giá đang tạm dừng".
- `3b.` Chưa tới ngày áp dụng hoặc đã hết hạn: báo "Mã giảm giá chưa tới ngày áp dụng" hoặc "Mã giảm giá đã hết hạn".
- `3c.` Hết lượt dùng: báo "Mã giảm giá đã hết lượt dùng".
- `3d.` Chưa đủ đơn tối thiểu: báo "Mã này áp cho đơn từ … trở lên".
- `4a.` Giỏ không có mẫu máy nào thuộc phạm vi mã: báo "Mã … chỉ áp cho …, giỏ của bạn chưa có mẫu máy nào thuộc phạm vi này", đơn tính như không có mã.
- `6a.` Khuyến mãi theo mẫu máy giảm bằng hoặc nhiều hơn mã: đơn giữ khuyến mãi theo mẫu máy, hiện lời giải thích "Khuyến mãi theo mẫu máy đang giảm …, lợi hơn mã … nên đơn giữ khuyến mãi theo mẫu máy và không dùng mã"; lượt dùng của mã không tăng khi đặt.
- `7a.` Đơn đã có mã, khách nhập mã khác: mã mới thay mã cũ, không cộng hai mã (QĐ2).
- `7b.` Khách xoá ô mã rồi bấm "Áp dụng mã": bỏ tiền giảm của mã, đơn quay về khuyến mãi theo mẫu máy (nếu có).
- `7c.` Tới lúc bấm "Đặt hàng" (bước 6 của UC-MH-04) mã vừa hết hạn hoặc hết lượt: báo lý do, không tạo đơn, khách xem lại đơn. Mã có giới hạn lượt thì dòng mã bị khoá khi đặt nên hai đơn đặt cùng lúc không vượt số lượt.

**Ngoại lệ:** lỗi truy vấn khi kiểm mã thì báo "Chưa áp được mã, vui lòng thử lại", đơn giữ nguyên.

**Quy tắc nghiệp vụ:** QĐ2 (mỗi đơn tối đa một khuyến mãi giảm giá và một quà tặng, không cộng hai mã giảm giá, không cộng mã với khuyến mãi theo mẫu máy) của BUC-02; `YC-MH-07` (áp một mã còn hạn, không cộng hai mã);
UC-SP-04 (mã không trùng, có hạn dùng, có số lượt, có phạm vi thương hiệu, mẫu máy); huỷ đơn hoặc hệ thống tự huỷ đơn thì trả lại lượt dùng (UC-MH-07, UC-MH-12).

![Sơ đồ hoạt động UC-MH-08](so-do/hd-uc-mh-08.png)

## UC-MH-09 Nhắn tin tư vấn (có trả lời tự động)

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-09 Nhắn tin tư vấn (có trả lời tự động) |
| Gói | G3 |
| Tác nhân chính | Khách vãng lai; Khách hàng (kế thừa Khách vãng lai) |
| Tác nhân phụ | Nhân viên bán hàng, Quản lý cửa hàng (nhận và trả lời tin ở UC-HT-08 của G1) |
| Mô tả | Khách mở khung nhắn tin ở mọi trang khách để hỏi; trợ lý tự động trả lời ngay câu hỏi thường gặp (giao lắp, bảo hành, đổi trả, thanh toán, liên hệ) và tra đơn theo mã đơn kèm số điện thoại; khách muốn thì chuyển sang nhân viên trả lời trực tiếp, thay cho việc nhắn hỏi qua Facebook, Zalo |
| Điều kiện trước | Không bắt buộc đăng nhập; đã đăng nhập thì phải là tài khoản Khách hàng đang dùng (tài khoản nhân viên trả lời ở UC-HT-08) |
| Điều kiện sau | Có một `PhienTuVan` của khách (khách vãng lai gắn với mã ngẫu nhiên lưu ở cookie `ma-tu-van` của trình duyệt, khách hàng gắn với tài khoản) ở trạng thái Trợ lý tự động, Chờ nhân viên hoặc Đang tư vấn; mỗi tin là một `TinNhanTuVan` (người gửi: Khách, Trợ lý tự động, Nhân viên, Hệ thống; nội dung; thời điểm); số tin chưa đọc của nhân viên tăng khi phiên cần nhân viên |
| Màn hình | Nút "Nhắn tin tư vấn" và khung chat nổi ở góc mọi trang khách (`website/…/templates/layout/tu-van.html`); `giao-dien/khach/` chưa có trang mẫu |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm "Nhắn tin tư vấn" ở góc trang | Mở khung; tìm cuộc trò chuyện của khách (theo tài khoản, hoặc theo mã trong cookie); chưa có thì tạo cuộc mới ở trạng thái Trợ lý tự động kèm lời chào (gọi tên nếu đã đăng nhập) và gợi ý cách hỏi; hiện tối đa 100 tin gần nhất; mở kết nối thời gian thực tới máy chủ |
| 2 | Gõ câu hỏi, bấm "Gửi" hoặc Enter | Kiểm tra tin không trống, tối đa 1000 ký tự, không quá 15 tin mỗi phút; lưu tin của khách |
| 3 | | Phiên đang ở Trợ lý tự động: nhận diện chủ đề theo từ khoá (bỏ dấu) và trả lời: giao lắp (giao, lắp nội thành, miễn phí lắp đơn trên 5 triệu đồng), bảo hành, đổi trả (7 ngày còn seal, 30 ngày lỗi nhà sản xuất, trang `/bao-hanh`), thanh toán (tiền mặt, cổng thanh toán, cọc đơn trên 10 triệu đồng), liên hệ (địa chỉ, hotline, giờ mở cửa); hỏi về đơn thì khách hàng được liệt kê 3 đơn gần nhất, khách vãng lai được hướng dẫn gửi mã đơn kèm số điện thoại; câu chưa hiểu thì gợi ý cách hỏi |
| 4 | | Gửi tin trả lời tới khung của khách ngay (mọi thẻ trình duyệt khách đang mở cùng nhận), cập nhật trạng thái phiên, đánh dấu khách đã xem |
| 5 | Nhắn "gặp nhân viên" (hoặc "tư vấn viên", "người thật", …) | Chuyển phiên sang **Chờ nhân viên**, báo đã chuyển tới nhân viên bán hàng và nhân viên sẽ trả lời ngay tại khung này; trang Tin nhắn tư vấn của nhân viên (UC-HT-08) hiện phiên kèm số tin chưa đọc |
| 6 | Nhân viên trả lời (UC-HT-08) | Phiên sang **Đang tư vấn**, hiện "Nhân viên … đã tham gia cuộc trò chuyện." rồi tin của nhân viên; từ đây tin của khách chuyển thẳng cho nhân viên, trợ lý không trả lời |
| 7 | Nhân viên kết thúc phiên (UC-HT-08) | Hiện lời cảm ơn, phiên quay về Trợ lý tự động; khách nhắn "gặp nhân viên" để gặp lại |

**Luồng thay thế:**
- `1a.` Đang đăng nhập bằng tài khoản nhân viên: không hiện khung; gọi thẳng đường dẫn thì máy chủ từ chối, báo "Nhân viên dùng trang Tin nhắn tư vấn trong quản trị."
- `1b.` Khách vãng lai đã nhắn trên trình duyệt này (cookie còn hạn 30 ngày): mở lại đúng cuộc trò chuyện cũ. Khách hàng đăng nhập ở thiết bị khác vẫn thấy cuộc trò chuyện của tài khoản.
- `2a.` Tin trống, dài quá 1000 ký tự hoặc dữ liệu gửi sai dạng: báo "Tin nhắn không được để trống.", "Tin nhắn tối đa 1000 ký tự." hoặc "Dữ liệu gửi lên không hợp lệ.", không lưu.
- `2b.` Gửi quá 15 tin trong một phút hoặc hai tin cách nhau dưới nửa giây: báo "Bạn gửi quá nhanh, chờ một chút rồi gửi tiếp nhé.", không lưu.
- `3a.` Tin có mã đơn (dạng `DH000012`) kèm số điện thoại: tra đơn có mã đó và số điện thoại khớp (hoặc đơn của chính tài khoản đang đăng nhập), trả lời trạng thái, ngày đặt, tổng tiền và dẫn tới `/tra-cuu-don`; thiếu số điện thoại thì xin thêm; không khớp thì báo "Không tìm thấy đơn khớp với mã đơn và số điện thoại bạn gửi."
- `3b.` Tra đơn sai 5 lần trong một cuộc trò chuyện: trợ lý ngừng tra, hướng dẫn tra ở trang `/tra-cuu-don` (UC-MH-06) hoặc nhắn "gặp nhân viên".
- `4a.` Mất kết nối: khung hiện "Mất kết nối, đang kết nối lại…" và tự nối lại; tin đã gửi vẫn lưu ở máy chủ.
- `5a.` Ngoài giờ làm việc (8:00 tới 21:00) hoặc không có nhân viên nào đang mở trang Tin nhắn tư vấn: báo "Hiện chưa có nhân viên trực tuyến…", phiên vẫn sang Chờ nhân viên để nhân viên trả lời khi trực tuyến; trong lúc chờ, trợ lý vẫn tra đơn nếu khách gửi mã đơn.
- `5b.` Phiên đang Chờ nhân viên và có nhân viên trực tuyến: trợ lý không trả lời thêm, mỗi tin của khách tăng số chưa đọc cho nhân viên.

**Ngoại lệ:** máy chủ tự xác định cuộc trò chuyện của khách lúc mở kết nối (theo tài khoản hoặc cookie), không lấy mã cuộc trò chuyện từ dữ liệu khách gửi, nên khách không đọc hay ghi được cuộc trò chuyện của người khác;
tạo cuộc trò chuyện bằng yêu cầu POST có mã chống giả mạo (CSRF); lỗi khi lưu thì báo trong khung, tin cũ không mất.

**Quy tắc nghiệp vụ:** `YC-PCN-02` (khách chỉ thấy cuộc trò chuyện của mình; tra đơn phải khớp số điện thoại), `YC-MH-08` (tra đơn bằng mã đơn kèm số điện thoại, chặn dò sau 5 lần sai như UC-MH-06);
nội dung trả lời lấy theo QĐ5, QĐ7 của BUC-02 và quy định đổi trả của cửa hàng; khách hiện chốt đơn và hỏi qua tin nhắn Facebook, Zalo (`MP2 C2`). Chức năng nhóm bổ sung khi hoàn thiện website, `hien-trang-va-yeu-cau.md` chưa có mã yêu cầu riêng.

**Ghi chú hiện thực:** trợ lý trả lời theo bảng từ khoá cố định (`TraLoiTuDong`), không dùng mô hình ngôn ngữ; câu trả lời viết sẵn trong mã nên đổi quy định (phí lắp, cọc, đổi trả) phải sửa mã, và câu về giao hàng mới nói giao lắp nội thành, chưa nêu phí giao theo khu vực của UC-MH-04;
bộ đếm tra đơn sai giữ trong bộ nhớ máy chủ (khởi động lại thì đếm lại); "có nhân viên trực tuyến" nghĩa là ít nhất một nhân viên đang mở trang Tin nhắn tư vấn.

![Sơ đồ hoạt động UC-MH-09](so-do/hd-uc-mh-09.png)

## UC-MH-10 Quản lý danh sách yêu thích

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-10 Quản lý danh sách yêu thích |
| Gói | G3 |
| Tác nhân chính | Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Khách hàng lưu các mẫu máy đang quan tâm vào danh sách yêu thích để xem lại, so giá sau, và bỏ khỏi danh sách khi không cần |
| Điều kiện trước | Đã đăng nhập với vai trò Khách hàng (UC-HT-01); mẫu máy đã mở bán (Đang bán hoặc Ngừng bán) |
| Điều kiện sau | Một `YeuThich` (khách hàng, mẫu máy, ngày thêm) được thêm hoặc xoá; mỗi cặp khách, mẫu máy có nhiều nhất một dòng; mỗi khách tối đa 100 mẫu máy |
| Màn hình | Nút trái tim trên thẻ sản phẩm (trang chủ, danh sách, kết quả tìm) và ở trang chi tiết; trang "Sản phẩm yêu thích" `/yeu-thich` (`website/…/templates/khach/yeu-thich.html`) mở từ trang Tài khoản |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm trái tim trên thẻ hoặc ở trang chi tiết một mẫu máy | Kiểm tra đã đăng nhập tài khoản Khách hàng; mẫu máy có và đã mở bán |
| 2 | | Mẫu máy chưa có trong danh sách: kiểm tra danh sách chưa đủ 100, thêm kèm ngày giờ; báo "Đã thêm sản phẩm vào danh sách yêu thích."; quay lại đúng trang khách đang xem, trái tim tô đậm |
| 3 | Bấm "Sản phẩm yêu thích" ở trang Tài khoản | Hiện thẻ các mẫu máy đã lưu, mới thêm đứng trước: ảnh, tên, giá sau khuyến mãi, giá gạch ngang, sao trung bình, "Tạm hết hàng"; số mẫu máy |
| 4 | Bấm trái tim đã tô ở một thẻ | Bỏ mẫu máy khỏi danh sách, báo "Đã bỏ sản phẩm khỏi danh sách yêu thích." |
| 5 | Bấm một thẻ | Mở trang chi tiết mẫu máy (UC-SP-06) để đặt mua |

**Luồng thay thế:**
- `1a.` Chưa đăng nhập: chuyển sang trang đăng nhập kèm lời nhắn "Mời bạn đăng nhập tài khoản khách hàng để lưu sản phẩm yêu thích. Chưa có tài khoản? Đăng ký"; đăng nhập xong quay lại trang đang xem, khách bấm trái tim lại để lưu.
- `1b.` Đăng nhập bằng tài khoản nhân viên: không hiện nút trái tim; gọi thẳng đường dẫn thì báo "Danh sách yêu thích dành cho tài khoản khách hàng."
- `1c.` Mẫu máy không có hoặc Chưa mở bán: báo "Không tìm thấy sản phẩm."
- `2a.` Mẫu máy đã có trong danh sách: lần bấm này bỏ mẫu máy ra (bước 4).
- `2b.` Danh sách đã đủ 100 mẫu máy: báo "Danh sách yêu thích đã đủ 100 sản phẩm, bạn bỏ bớt rồi thêm lại.", không thêm.
- `3a.` Danh sách trống: hiện "Bạn chưa lưu sản phẩm nào…" và nút "Xem sản phẩm".

**Ngoại lệ:** bấm hai lần gần như cùng lúc thì khoá chính (khách hàng, mẫu máy) chặn bản trùng, lần sau được báo "Sản phẩm đã có trong danh sách yêu thích."

**Quy tắc nghiệp vụ:** `YC-PCN-02` (khách chỉ thấy, sửa danh sách của chính mình); `YC-MH-02` (tài khoản để lưu thông tin dùng lại); giá, khuyến mãi, tồn trên thẻ tính như UC-SP-05 (giá hiện hành, không lưu giá lúc thêm);
mẫu máy đã ngừng bán vẫn giữ trong danh sách cho khách xem lại. Chức năng nhóm bổ sung khi hoàn thiện website, `hien-trang-va-yeu-cau.md` chưa có mã yêu cầu riêng.

![Sơ đồ hoạt động UC-MH-10](so-do/hd-uc-mh-10.png)

## UC-MH-11 Mua lại đơn đã hoàn thành

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-11 Mua lại đơn đã hoàn thành |
| Gói | G3 |
| Tác nhân chính | Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Từ một đơn đã Hoàn thành, khách hàng bấm "Mua lại" để cho lại các mẫu máy của đơn đó vào giỏ, không phải tìm lại từng mẫu (mua thêm máy cùng loại, thay máy cũ) |
| Điều kiện trước | Đã đăng nhập với vai trò Khách hàng; đơn thuộc tài khoản đang đăng nhập và ở trạng thái **Hoàn thành** (UC-DH-03, UC-DH-05 của G4) |
| Điều kiện sau | Giỏ hàng (theo phiên) có thêm các mẫu máy của đơn còn bán, số lượng như đơn cũ nhưng không vượt tồn khả dụng và 20 chiếc mỗi mẫu (tính cả số đã có trong giỏ), mẫu cần lắp được chọn lắp đặt. CSDL không đổi; đơn cũ giữ nguyên; giá trong giỏ là giá hiện hành, không lấy giá đơn cũ |
| Màn hình | Nút "Mua lại" ở dòng đơn Hoàn thành trong "Đơn hàng của tôi" (`website/…/templates/khach/tai-khoan.html`) → trang giỏ hàng |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Ở trang Tài khoản, bấm "Mua lại" ở một đơn Hoàn thành | Kiểm tra đơn thuộc tài khoản đang đăng nhập và đang Hoàn thành |
| 2 | | Gom các dòng của đơn theo mẫu máy (cộng số lượng nếu một mẫu có nhiều dòng); lấy thông tin hiện tại và tồn khả dụng của từng mẫu |
| 3 | | Với từng mẫu máy còn bán, đã có giá, còn hàng: thêm vào giỏ số lượng như đơn cũ, tối đa bằng phần còn thêm được (tồn khả dụng hoặc 20 chiếc, trừ số đã có trong giỏ); mẫu cần lắp thì chọn lắp đặt |
| 4 | | Chuyển sang trang giỏ hàng, báo "Đã thêm vào giỏ từ đơn DH…: tên × số; …", kèm "Không thêm được: …" nếu có mẫu bị bỏ qua; khách làm tiếp UC-MH-03 rồi UC-MH-04 |

**Luồng thay thế:**
- `1a.` Đơn không thuộc tài khoản (sửa tay đường dẫn): báo "Đơn này không thuộc tài khoản của bạn.", không thêm gì.
- `1b.` Đơn chưa Hoàn thành: báo "Chỉ mua lại được từ đơn đã hoàn thành." (nút "Mua lại" chỉ hiện ở đơn Hoàn thành).
- `3a.` Mẫu máy đã ngừng bán, chưa có giá hoặc không còn trong CSDL: bỏ qua, ghi "(ngừng bán)" (dùng tên lúc bán nếu mẫu không còn).
- `3b.` Mẫu máy tạm hết hàng: bỏ qua, ghi "(tạm hết hàng)".
- `3c.` Giỏ đã có đủ số còn bán của mẫu đó: bỏ qua, ghi "(giỏ đã có đủ số còn bán)".
- `3d.` Chỉ thêm được một phần số lượng: thêm phần được, ghi "(chỉ thêm được a trên b chiếc)".
- `4a.` Không thêm được mẫu máy nào: ở lại trang Tài khoản, báo "Chưa thêm được mẫu máy nào của đơn DH… vào giỏ: …".

**Ngoại lệ:** Mua lại chỉ cho vào giỏ, không giữ hàng; tồn kho và giá được kiểm lại khi đặt (bước 6 của UC-MH-04).

**Quy tắc nghiệp vụ:** `YC-MH-11` (giỏ hàng thêm nhiều mẫu máy, sửa số lượng, chọn lắp đặt), giới hạn 20 chiếc mỗi mẫu và tồn khả dụng như UC-MH-03; QĐ1 của BUC-02 (giá theo bảng giá đang áp dụng); `YC-SP-08` (đơn cũ giữ giá lúc đặt, không đổi);
`YC-PCN-02` (chỉ mua lại đơn của chính mình). Chức năng nhóm bổ sung khi hoàn thiện website, `hien-trang-va-yeu-cau.md` chưa có mã yêu cầu riêng.

**Ghi chú hiện thực:** lắp đặt được chọn cho mọi mẫu máy cần lắp, không theo lựa chọn ở đơn cũ (đơn chỉ lưu một cờ lắp đặt cho cả đơn); khách đổi ở trang giỏ nếu không cần lắp.

![Sơ đồ hoạt động UC-MH-11](so-do/hd-uc-mh-11.png)

## UC-MH-12 Tự huỷ đơn quá hạn thanh toán

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-MH-12 Tự huỷ đơn quá hạn thanh toán |
| Gói | G3 |
| Tác nhân chính | Thời gian (tác nhân hệ thống: bộ hẹn giờ của website chạy định kỳ) |
| Tác nhân phụ | Không có |
| Mô tả | Đơn khách chọn thanh toán trực tuyến mà quá hạn (mặc định 24 giờ sau khi đặt) vẫn chưa trả đồng nào thì hệ thống tự huỷ, để số máy đang giữ cho đơn trở lại tồn khả dụng và mã giảm giá được trả lượt, không phải chờ nhân viên gọi |
| Điều kiện trước | Đơn ở trạng thái Chờ xác nhận, cách thanh toán là Thanh toán trực tuyến, trạng thái thanh toán Chưa thanh toán, ngày đặt trước mốc (thời điểm chạy trừ số giờ hạn) |
| Điều kiện sau | Đơn ở trạng thái **Đã huỷ**, lý do huỷ "Quá 24 giờ chưa thanh toán trực tuyến, hệ thống tự huỷ"; thêm một dòng `LichSuTrangThaiDon` (Chờ xác nhận → Đã huỷ, ghi chú "Hệ thống tự huỷ: …", không có nhân viên làm); mã giảm giá của đơn được trả một lượt; số máy đang giữ cho đơn trở lại tồn khả dụng; không tạo giao dịch hoàn tiền vì đơn chưa trả |
| Màn hình | Không có màn hình riêng; hạn thanh toán hiện ở trang Đặt hàng thành công và trang chi tiết đơn: "Đơn chọn thanh toán trực tuyến: nếu chưa thanh toán trước … (24 giờ sau khi đặt), hệ thống tự huỷ đơn." |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Tới lượt chạy (1 phút sau khi website khởi động, sau đó cứ 10 phút sau lần chạy trước) | Tính mốc = thời điểm hiện tại trừ số giờ hạn (cấu hình `cuahang.tu-huy.sau-gio`, mặc định 24, tối thiểu 1) |
| 2 | | Lấy danh sách đơn Chờ xác nhận, Thanh toán trực tuyến, Chưa thanh toán, đặt trước mốc |
| 3 | | Với từng đơn: khoá dòng đơn hàng, kiểm lại đơn vẫn đủ điều kiện ở trên và chưa có giao dịch trả tiền thành công nào |
| 4 | | Đổi đơn sang Đã huỷ, ghi lý do, ghi lịch sử trạng thái; trả lại lượt dùng mã giảm giá (nếu đơn dùng mã) |
| 5 | | Ghi nhật ký: số đơn quá hạn, số đơn đã huỷ; chờ lượt chạy sau |

**Luồng thay thế:**
- `2a.` Không có đơn quá hạn: kết thúc lượt chạy, không ghi gì.
- `3a.` Đơn vừa đổi trong lúc chờ khoá (khách vừa trả tiền ở UC-MH-05, khách đổi sang trả tiền mặt khi nhận, khách tự huỷ ở UC-MH-07, nhân viên xác nhận hoặc huỷ ở UC-DH-01): bỏ qua đơn đó.
- `3b.` Đơn đã có giao dịch trả tiền thành công: bỏ qua.
- `3c.` Lỗi khi huỷ một đơn: ghi nhật ký cảnh báo "Bỏ qua đơn … khi tự huỷ", làm tiếp các đơn còn lại.
- `4a.` Sau khi tự huỷ, khách hoặc nhân viên mở đơn: thấy trạng thái Đã huỷ cùng lý do và mốc trong lịch sử trạng thái (UC-MH-06, UC-DH-01).

**Ngoại lệ:** mỗi đơn huỷ trong một giao dịch riêng nên lỗi ở một đơn không làm hỏng các đơn đã huỷ trước đó; khoá dòng đơn hàng giúp không huỷ nhầm đơn đúng lúc kết quả thanh toán về (luồng `4b` của UC-MH-05).

**Quy tắc nghiệp vụ:** bảng chuyển trạng thái ở `lop-va-trang-thai-chung.md` mục 4 (Chờ xác nhận → Đã huỷ); `YC-PCN-01` (không xoá đơn, chỉ đổi trạng thái); tồn khả dụng trừ số máy giữ cho đơn Chờ xác nhận (UC-MH-03) nên đơn bỏ ngỏ sẽ giữ hàng mãi nếu không huỷ;
đơn trả tiền mặt khi nhận không tự huỷ, nhân viên bán hàng gọi xác nhận hoặc huỷ ở UC-DH-01. Chức năng nhóm bổ sung khi hoàn thiện website, `hien-trang-va-yeu-cau.md` chưa có mã yêu cầu riêng.

**Ghi chú hiện thực:** số giờ hạn và chu kỳ chạy đặt trong tệp cấu hình của website (`cuahang.tu-huy.sau-gio`, `cuahang.tu-huy.chu-ky-ms`), chưa có màn hình cho chủ cửa hàng đổi; đơn đã trả cọc một phần (Đã đặt cọc) và đơn chọn tiền mặt khi nhận mà còn nợ cọc không bị tự huỷ.

![Sơ đồ hoạt động UC-MH-12](so-do/hd-uc-mh-12.png)

## Điểm cần cập nhật ở phần chung

| Tệp chung | Đề xuất của G3 | Lý do |
|---|---|---|
| `danh-muc-use-case.md` mục 2 | UC-MH-04, 05, 06, 07 đổi tác nhân thành **Khách vãng lai** (Khách hàng kế thừa); UC-MH-08 không nối tác nhân riêng | Quyết định 14/10 cho khách vãng lai đặt hàng; đặt được thì phải trả cọc, tra đơn, huỷ đơn được |
| `lop-va-trang-thai-chung.md` mục 2 | `DonHang` thêm `hoTenNguoiDat`, `soDienThoaiNguoiDat` (bắt buộc khi đơn không gắn `KhachHang`), `tienCoc`, `/soTienDaTra`; `trangThaiThanhToan` thêm giá trị **Đã đặt cọc** | UC-MH-06 tra theo số điện thoại người đặt; UC-MH-05 ghi tiền cọc (`YC-MH-06`) |
| `lop-va-trang-thai-chung.md` mục 2 | Lớp mới `GiaoDichThanhToan` (maGiaoDich, maGiaoDichCong, soTien, loai: Tiền cọc, Trả đủ, Hoàn tiền, phuongThuc, thoiDiem, ketQua), `DonHang` 1 – * `GiaoDichThanhToan` | Một đơn có thể trả cọc rồi trả nốt, hoặc hoàn tiền; chống ghi trùng theo mã giao dịch của cổng |
| `lop-va-trang-thai-chung.md` mục 2 | Lớp `LanDongY` (mucDich, dongY, thoiDiem) gắn với `DonHang` hoặc `KhachHang` | `YC-MH-04`: lưu lần đồng ý theo từng mục đích |
| `lop-va-trang-thai-chung.md` (`HoaDon`) | Không tách lớp `HoaDon`; `DonHang` thêm `soHoaDon`, `kyHieuHoaDon`, `duongDanTraCuuHoaDon` | `YC-PCN-04`: website không tự phát hành hoá đơn, chỉ lưu số, ký hiệu và đường dẫn |
| `danh-muc-use-case.md`, `tac-nhan-va-thuc-the.md` (đợt 30/11) | Thêm UC-MH-09 đến UC-MH-12; tác nhân hệ thống mới **Thời gian** cho UC-MH-12 | Bốn chức năng website bổ sung khi hoàn thiện; tự huỷ đơn chạy theo lịch, không do người bấm |
| `lop-va-trang-thai-chung.md` mục 2 (đợt 30/11) | Lớp `KhuVucGiao` (maKhuVuc, tenKhuVuc, noiThanh, phiGiao, mienPhiTu); `DiaChiGiaoHang` thêm `quanHuyen`, `tinhThanh`, khu vực; lớp `YeuThich` (khách hàng, mẫu máy, ngayThem); lớp `PhienTuVan`, `TinNhanTuVan` | UC-MH-02, UC-MH-04 (phí giao theo khu vực), UC-MH-10, UC-MH-09 |
