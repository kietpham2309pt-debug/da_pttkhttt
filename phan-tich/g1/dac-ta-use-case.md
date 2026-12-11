# G1 · Đặc tả use case hệ thống

Bản 1.1 (30/11/2026, cập nhật theo website sau đợt hoàn thiện: thêm UC-HT-07, UC-HT-08; bản 1.0 ngày 14/10/2026) · Phạm Tuấn Kiệt · khuôn theo mục 2 của [`../chung/mau-dac-ta.md`](../chung/mau-dac-ta.md)

## UC-HT-01 Đăng nhập

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-01 Đăng nhập |
| Gói | G1 |
| Tác nhân chính | Nhân viên, Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Người dùng nhập tên đăng nhập và mật khẩu để dùng các chức năng theo vai trò của mình |
| Điều kiện trước | Người dùng đã có tài khoản ở trạng thái Đang dùng |
| Điều kiện sau | Người dùng ở trong phiên làm việc; hệ thống biết vai trò để hiện đúng menu; nếu chọn ghi nhớ thì trình duyệt giữ đăng nhập 14 ngày |
| Màn hình | `giao-dien/khach/dang-nhap.html`; trang trên website: `dang-nhap.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang đăng nhập | Hiện ô tên đăng nhập, ô mật khẩu, ô "Ghi nhớ đăng nhập (14 ngày)", liên kết "Quên mật khẩu?" |
| 2 | Nhập tên đăng nhập, mật khẩu, có thể đánh dấu ghi nhớ, bấm Đăng nhập | Kiểm tra hai ô không để trống |
| 3 | | Tìm tài khoản theo tên đăng nhập, so mật khẩu đã băm |
| 4 | | Mở phiên làm việc, đặt lại số lần sai; có đánh dấu ghi nhớ thì cấp cookie ghi nhớ 14 ngày; khách hàng về trang chủ (hoặc trang đang xem dở), nhân viên về trang Tổng quan quản trị |

Luồng thay thế:
- `1a.` Quên mật khẩu: khách hàng bấm "Quên mật khẩu?", thực hiện UC-HT-07.
- `2a.` Để trống ô nào: báo ngay dưới ô đó, không gửi đi.
- `3a.` Sai tên đăng nhập hoặc mật khẩu: báo chung "Tên đăng nhập hoặc mật khẩu không đúng" (không nói rõ sai ô nào), cho nhập lại.
- `3b.` Sai 5 lần liên tiếp: tạm khoá đăng nhập 15 phút, trong thời gian đó nhập đúng cũng không vào được.
- `3c.` Tài khoản ở trạng thái Đã khoá: báo "Tài khoản đã bị khoá, liên hệ cửa hàng".
- `4a.` Nhân viên đăng nhập lần đầu (hoặc sau khi được đặt lại mật khẩu) bằng mật khẩu tạm: chuyển sang trang đổi mật khẩu (UC-HT-06) trước khi vào trang quản trị.
- `4b.` Phiên đang mở bị kết thúc từ nơi khác (đổi, đặt lại mật khẩu, tài khoản bị khoá): ở thao tác kế tiếp hệ thống đưa về trang đăng nhập kèm lời báo hết phiên hoặc đã khoá.

Ngoại lệ: mất kết nối cơ sở dữ liệu thì báo "Hệ thống đang bận, thử lại sau", không mở phiên.

Quy tắc nghiệp vụ: mật khẩu chỉ lưu dạng đã băm (YC-PCN-02); nhân viên đăng nhập lần đầu phải đổi mật khẩu được cấp; mỗi vai chỉ thấy chức năng của vai mình, một tài khoản kiêm được nhiều vai (YC-HT-01).
Đổi mật khẩu thì cookie ghi nhớ cũ hết hiệu lực vì cookie được ký kèm mật khẩu đã băm.

Ghi chú hiện thực: luồng 2a do trình duyệt chặn bằng thuộc tính `required` của hai ô.

![Sơ đồ hoạt động UC-HT-01](so-do/hd-uc-ht-01.png)

## UC-HT-02 Quản lý tài khoản nhân viên

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-02 Quản lý tài khoản nhân viên |
| Gói | G1 |
| Tác nhân chính | Quản trị hệ thống |
| Tác nhân phụ | Không có |
| Mô tả | Quản trị hệ thống thêm, sửa, khoá, mở khoá tài khoản nhân viên, đặt lại mật khẩu và gán một hoặc nhiều vai cho mỗi tài khoản |
| Điều kiện trước | Đã đăng nhập với vai Quản trị hệ thống |
| Điều kiện sau | Tài khoản được tạo hoặc cập nhật; vai được gán; tài khoản bị khoá không đăng nhập được nữa và mọi phiên đang mở của nó bị kết thúc ngay |
| Màn hình | `giao-dien/quan-tri/tai-khoan.html`; trang trên website: `quan-tri/g1/tai-khoan.html`, `tai-khoan-form.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang Quản lý tài khoản | Hiện danh sách nhân viên có ô tìm theo tên, số điện thoại, tên đăng nhập, phân trang: họ tên, số điện thoại, tên đăng nhập, các vai, trạng thái |
| 2 | Bấm Thêm nhân viên | Hiện biểu mẫu trống |
| 3 | Nhập họ tên, số điện thoại, tên đăng nhập; chọn một hoặc nhiều vai (Nhân viên bán hàng, Thủ kho, Nhân viên giao hàng – kỹ thuật, Quản lý cửa hàng, Kế toán, Quản trị hệ thống); bấm Lưu | Kiểm tra các ô bắt buộc, số điện thoại 10 số bắt đầu bằng 0, tên đăng nhập 3–50 ký tự không dấu và chưa có ai dùng |
| 4 | | Tạo nhân viên và tài khoản ở trạng thái Đang dùng, sinh mật khẩu tạm 10 ký tự, đánh dấu phải đổi mật khẩu lần đầu |
| 5 | | Hiện mật khẩu tạm đúng một lần để quản trị hệ thống báo cho nhân viên; danh sách có thêm dòng mới |

Luồng thay thế:
- `2a.` Sửa: chọn một nhân viên, đổi họ tên, số điện thoại hoặc các vai rồi Lưu; hệ thống kiểm tra như bước 3 và cập nhật; vai mới có hiệu lực ngay (như UC-HT-03).
- `2b.` Khoá: chọn nhân viên, bấm Khoá, xác nhận; hệ thống đổi trạng thái tài khoản thành Đã khoá và kết thúc ngay mọi phiên đang mở của tài khoản đó.
- `2c.` Mở khoá: chọn tài khoản Đã khoá, bấm Mở khoá; hệ thống đổi lại Đang dùng, xoá số lần sai và tạm khoá.
- `2d.` Đặt lại mật khẩu: hệ thống sinh mật khẩu tạm mới, đánh dấu phải đổi mật khẩu, xoá tạm khoá, kết thúc mọi phiên đang mở của tài khoản, hiện mật khẩu tạm một lần.
- `2e.` Phân quyền: bấm Phân quyền ở một dòng, thực hiện UC-HT-03.
- `3a.` Tên đăng nhập đã có người dùng: báo "Tên đăng nhập đã tồn tại", giữ nguyên các ô đã nhập.
- `3b.` Chưa chọn vai nào: báo "Chọn ít nhất một vai".

Ngoại lệ: không cho quản trị hệ thống tự khoá tài khoản đang dùng của chính mình; luôn phải còn ít nhất một tài khoản Quản trị hệ thống ở trạng thái Đang dùng.

Quy tắc nghiệp vụ: một tài khoản kiêm được nhiều vai vì cửa hàng có người kiêm việc (YC-HT-01, `lop-va-trang-thai-chung.md` lớp `VaiTro`); không xoá tài khoản nhân viên đã có thao tác, chỉ khoá, để giữ lưu vết (YC-HT-05); mật khẩu lưu dạng băm (YC-PCN-02).

![Sơ đồ hoạt động UC-HT-02](so-do/hd-uc-ht-02.png)

## UC-HT-03 Phân quyền theo vai trò

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-03 Phân quyền theo vai trò |
| Gói | G1 |
| Tác nhân chính | Quản trị hệ thống |
| Tác nhân phụ | Không có |
| Mô tả | Quản trị hệ thống xem bảng vai × chức năng đang áp dụng và gán hoặc bỏ vai cho tài khoản nhân viên; hệ thống chỉ mở cho nhân viên các chức năng thuộc những vai đã gán |
| Điều kiện trước | Đã đăng nhập với vai Quản trị hệ thống; nhân viên đã có tài khoản (UC-HT-02) |
| Điều kiện sau | Tập vai của tài khoản được cập nhật; menu và quyền mở chức năng của nhân viên đó theo đúng các vai mới ngay ở thao tác kế tiếp |
| Màn hình | Trang trên website: `quan-tri/g1/phan-quyen.html` (bảng phân quyền), `phan-quyen-nhan-vien.html` (gán vai) |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở Bảng phân quyền | Hiện bảng chức năng (theo nhóm) × vai, mỗi ô đánh dấu vai đó mở được chức năng hay không; bảng hỏi trực tiếp cấu hình phân quyền đang chạy nên luôn đúng thực tế |
| 2 | Chọn một nhân viên trong danh sách, bấm Phân quyền | Hiện các vai nhân viên, đánh dấu sẵn các vai đang gán, dưới mỗi vai liệt kê các chức năng vai đó được dùng |
| 3 | Đánh dấu thêm hoặc bỏ vai, bấm Lưu | Kiểm tra còn ít nhất một vai được chọn và vai hợp lệ |
| 4 | | Kiểm tra việc bỏ vai không làm hệ thống mất tài khoản Quản trị hệ thống cuối cùng đang dùng |
| 5 | | Lưu tập vai mới của tài khoản, báo "Đã cập nhật quyền" |
| 6 | | Ở mỗi yêu cầu sau đó của nhân viên, so vai trong cơ sở dữ liệu với vai trong phiên; khác thì nạp lại quyền. Menu chỉ hiện chức năng thuộc các vai đã gán; mở thẳng địa chỉ của chức năng ngoài vai thì báo "Không có quyền" |

Luồng thay thế:
- `3a.` Bỏ hết các vai: báo "Chọn ít nhất một vai", giữ nguyên các ô đã chọn.
- `4a.` Bỏ vai Quản trị hệ thống của tài khoản quản trị cuối cùng đang dùng: báo "Phải còn ít nhất một tài khoản Quản trị hệ thống đang dùng", không lưu.
- `6a.` Nhân viên đang trong phiên làm việc khi bị bỏ vai: chức năng của vai bị bỏ không mở được nữa ở lần thao tác kế tiếp, không cần đăng nhập lại.

Ngoại lệ: mất kết nối cơ sở dữ liệu thì báo "Hệ thống đang bận, thử lại sau", tập vai cũ giữ nguyên.

Quy tắc nghiệp vụ: mỗi vai chỉ thấy chức năng của vai mình, một tài khoản kiêm được nhiều vai vì cửa hàng nhỏ có người kiêm việc (YC-HT-01, `lop-va-trang-thai-chung.md` lớp `VaiTro`, quan hệ `TaiKhoan` * – 1..* `VaiTro`); luôn còn ít nhất một tài khoản Quản trị hệ thống đang dùng (như ngoại lệ của UC-HT-02); vai Khách hàng không gán cho tài khoản nhân viên.

Ghi chú hiện thực: quyền của từng vai trên từng đường dẫn cố định trong mã (`BaoMat.chuoiLoc()`), quản trị hệ thống chỉ xem bảng, không sửa được quyền của một vai trên giao diện; danh sách chức năng trong bảng (`PhanQuyenBUS.CHUC_NANG`) chưa có các trang mới thêm như phí giao, bảng giá lắp đặt, khoản lệch tiền thu.

![Sơ đồ hoạt động UC-HT-03](so-do/hd-uc-ht-03.png)

## UC-HT-04 Xem báo cáo doanh thu

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-04 Xem báo cáo doanh thu |
| Gói | G1 |
| Tác nhân chính | Quản lý cửa hàng, Kế toán |
| Tác nhân phụ | Không có |
| Mô tả | Quản lý cửa hàng hoặc kế toán xem doanh thu theo ngày, tháng, nhóm hàng để lập báo cáo kinh doanh tháng và tự kê khai thuế |
| Điều kiện trước | Đã đăng nhập với vai Quản lý cửa hàng hoặc Kế toán |
| Điều kiện sau | Không đổi dữ liệu; nếu tác nhân chọn xuất tệp thì có tệp bảng tính của báo cáo đang xem |
| Màn hình | `giao-dien/quan-tri/tong-quan.html` (khung trang tổng quan); trang báo cáo chi tiết thiết kế ở tuần 14 |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Chọn mục Báo cáo doanh thu | Hiện báo cáo mặc định của tháng hiện tại, nhóm theo ngày |
| 2 | Chọn khoảng ngày và cách nhóm (theo ngày, theo tháng, theo nhóm hàng), bấm Xem | Kiểm tra khoảng ngày hợp lệ |
| 3 | | Lấy các đơn **Hoàn thành** có ngày hoàn thành trong khoảng; trừ các đơn **Đã trả hàng** và các khoản đã hoàn tiền; tính doanh thu theo đơn giá lúc đặt |
| 4 | | Hiện bảng: số đơn, doanh thu, tiền giảm giá, tiền đã thu; dòng tổng; biểu đồ cột theo cách nhóm đã chọn |
| 5 | Bấm Xuất tệp | Tạo tệp bảng tính đúng các cột đang hiện, kèm khoảng ngày và thời điểm xuất |

Luồng thay thế:
- `2a.` Ngày bắt đầu sau ngày kết thúc: báo "Khoảng ngày không hợp lệ", giữ nguyên báo cáo cũ.
- `3a.` Không có đơn nào trong khoảng: hiện "Không có doanh thu trong khoảng đã chọn", không vẽ biểu đồ.
- `4a.` Có đơn đã giao nhưng tiền thu khi giao chưa được kế toán xác nhận: đánh dấu riêng số tiền này ở dòng tổng và liệt kê các đơn đó để kế toán xử lý (UC-DH-04).

Ngoại lệ: khoảng ngày quá 12 tháng thì chỉ cho nhóm theo tháng để trang không tải quá lâu.

Quy tắc nghiệp vụ: QĐ2 của BUC-07 (doanh thu tính theo ngày giao xong, không theo ngày đặt); giá lấy theo `ChiTietDonHang.donGia` lúc đặt (YC-SP-08); QĐ1 của BUC-07 (báo cáo tháng chốt trước ngày 5 tháng sau); YC-HT-03.

![Sơ đồ hoạt động UC-HT-04](so-do/hd-uc-ht-04.png)

## UC-HT-05 Xem báo cáo tồn kho và bảo hành

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-05 Xem báo cáo tồn kho và bảo hành |
| Gói | G1 |
| Tác nhân chính | Quản lý cửa hàng |
| Tác nhân phụ | Không có |
| Mô tả | Quản lý cửa hàng xem số máy nhập – xuất – tồn theo từng mẫu máy trong một kỳ và các máy đang bảo hành để quyết định nhập hàng, theo dõi bảo hành trong báo cáo kinh doanh tháng |
| Điều kiện trước | Đã đăng nhập với vai Quản lý cửa hàng |
| Điều kiện sau | Không đổi dữ liệu; nếu tác nhân chọn xuất tệp thì có tệp CSV của báo cáo đang xem |
| Màn hình | Trang trên website: `quan-tri/g1/ton-kho.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Chọn mục Báo cáo tồn kho và bảo hành | Hiện báo cáo từ đầu tháng hiện tại tới hôm nay, mọi danh mục |
| 2 | Chọn từ ngày, đến ngày và danh mục, bấm Xem | Kiểm tra kỳ báo cáo hợp lệ |
| 3 | | Đếm chiếc máy theo số serial cho từng mẫu máy từ phiếu nhập và lịch sử trạng thái chiếc máy (`LichSuSerial`): tồn đầu kỳ, nhập mới trong kỳ, nhập lại trong kỳ (máy quay về Trong kho), xuất trong kỳ (máy rời Trong kho), tồn cuối kỳ |
| 4 | | Hiện bảng nhập – xuất – tồn theo mẫu máy và dòng tổng, đánh dấu các mẫu còn bán có tồn cuối kỳ không quá mức tồn tối thiểu riêng của mẫu (0 là không theo dõi); kèm danh sách mẫu đang sắp hết |
| 5 | | Liệt kê các phiếu bảo hành đang mở thuộc danh mục đã chọn: số phiếu, số serial, mẫu máy, khách, ngày nhận, ngày hẹn trả, ngày gửi hãng, trạng thái |
| 6 | Bấm Xuất CSV | Tạo tệp CSV đúng các cột đang hiện, kèm kỳ báo cáo, danh mục và thời điểm xuất |

Luồng thay thế:
- `2a.` Ngày bắt đầu sau ngày kết thúc hoặc sau hôm nay: báo "Kỳ báo cáo không hợp lệ", hiện báo cáo của tháng hiện tại.
- `2b.` Ngày kết thúc sau hôm nay: tính tới hết hôm nay và ghi chú dưới tiêu đề.
- `3a.` Danh mục đã chọn không có mẫu máy nào: hiện "Không có dữ liệu", không hiện bảng.
- `5a.` Không có phiếu bảo hành nào đang mở: hiện "Không có phiếu bảo hành nào đang mở".

Ngoại lệ: mất kết nối cơ sở dữ liệu thì báo "Hệ thống đang bận, thử lại sau".

Quy tắc nghiệp vụ: báo cáo nhập – xuất – tồn theo mẫu máy dạng sổ S2d-HKD và báo cáo máy đang bảo hành (YC-HT-04, TL-30); số tồn đếm theo từng chiếc máy có số serial, không theo số nhập tay; cảnh báo mẫu máy dưới mức tồn tối thiểu, mức do quản lý, thủ kho đặt cho từng mẫu ở UC-KB-05 (YC-KB-05); QĐ3 của BUC-07 (kiểm kê kho mỗi tháng một lần, báo cáo dùng để đối chiếu). Kế toán không xem báo cáo này.

Ghi chú hiện thực: lịch sử trạng thái chiếc máy chỉ có từ khi website ghi `LichSuSerial`; số liệu kỳ trước đó dựa vào dữ liệu mẫu đã nạp sẵn.

![Sơ đồ hoạt động UC-HT-05](so-do/hd-uc-ht-05.png)

## UC-HT-06 Đổi mật khẩu

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-06 Đổi mật khẩu |
| Gói | G1 |
| Tác nhân chính | Nhân viên, Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Người dùng đã đăng nhập tự đổi mật khẩu của mình; nhân viên mới bắt buộc đổi mật khẩu được cấp ở lần đăng nhập đầu |
| Điều kiện trước | Người dùng đã đăng nhập (UC-HT-01) |
| Điều kiện sau | Mật khẩu mới được lưu dạng băm; bỏ đánh dấu phải đổi mật khẩu; mọi phiên đăng nhập của tài khoản (kể cả phiên đang dùng và cookie ghi nhớ) hết hiệu lực |
| Màn hình | Chưa có bản trong `giao-dien/`; trang trên website: `doi-mat-khau.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Chọn Đổi mật khẩu (menu tài khoản hoặc menu quản trị) | Hiện ô mật khẩu hiện tại, mật khẩu mới, nhập lại mật khẩu mới |
| 2 | Nhập ba ô, bấm Đổi mật khẩu | Kiểm tra mật khẩu hiện tại đúng |
| 3 | | Kiểm tra mật khẩu mới dài 6–64 ký tự, hai lần nhập giống nhau, khác mật khẩu hiện tại |
| 4 | | Lưu mật khẩu mới dạng băm, bỏ đánh dấu phải đổi mật khẩu, kết thúc các phiên khác của tài khoản trên máy khác, đăng xuất phiên đang dùng và xoá cookie ghi nhớ |
| 5 | | Báo "Đã đổi mật khẩu", cho biết số phiên khác đã bị kết thúc, mời đăng nhập lại |

Luồng thay thế:
- `1a.` Nhân viên đăng nhập lần đầu bằng mật khẩu được cấp (UC-HT-01, 4a): hệ thống tự chuyển tới trang này, báo "Đây là lần đăng nhập đầu tiên, bạn cần đổi mật khẩu được cấp"; chưa đổi xong thì mở trang quản trị nào cũng bị chuyển lại đây.
- `2a.` Sai mật khẩu hiện tại: báo "Mật khẩu hiện tại không đúng", cho nhập lại.
- `3a.` Mật khẩu mới dưới 6 ký tự hoặc quá 64 ký tự: báo "Mật khẩu mới phải có ít nhất 6 ký tự" hoặc "Mật khẩu mới tối đa 64 ký tự".
- `3b.` Hai lần nhập không giống nhau: báo "Hai lần nhập mật khẩu mới không giống nhau".
- `3c.` Mật khẩu mới trùng mật khẩu hiện tại: báo "Mật khẩu mới phải khác mật khẩu hiện tại".

Ngoại lệ: phiên đã hết hạn khi bấm Đổi mật khẩu thì chuyển về trang đăng nhập, không đổi gì.

Quy tắc nghiệp vụ: nhân viên và khách tự đổi mật khẩu, đổi xong các phiên đăng nhập cũ hết hiệu lực (YC-HT-09); mật khẩu chỉ lưu dạng băm (YC-PCN-02); nhân viên đăng nhập lần đầu phải đổi mật khẩu được cấp (UC-HT-01).

![Sơ đồ hoạt động UC-HT-06](so-do/hd-uc-ht-06.png)

## UC-HT-07 Quên mật khẩu

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-07 Quên mật khẩu |
| Gói | G1 |
| Tác nhân chính | Khách hàng |
| Tác nhân phụ | Không có |
| Mô tả | Khách hàng quên mật khẩu tự đặt mật khẩu mới sau khi xác minh tên đăng nhập kèm số điện thoại hoặc email đã đăng ký |
| Điều kiện trước | Khách hàng đã có tài khoản; chưa đăng nhập |
| Điều kiện sau | Mật khẩu mới được lưu dạng băm; tạm khoá đăng nhập (nếu có) được gỡ; mọi phiên đang mở của tài khoản bị kết thúc |
| Màn hình | Trang trên website: `quen-mat-khau.html`, `dat-lai-mat-khau.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Bấm "Quên mật khẩu?" ở trang đăng nhập | Hiện ô tên đăng nhập và ô số điện thoại hoặc email đã đăng ký |
| 2 | Nhập hai ô, bấm Xác minh | Kiểm tra hai ô không trống; tài khoản chưa bị chặn xác minh |
| 3 | | Tìm tài khoản khách hàng theo tên đăng nhập, so số điện thoại (bỏ dấu cách, chấm, gạch; +84 coi như 0) hoặc email (không phân biệt hoa thường) với hồ sơ |
| 4 | | Khớp: tạo phiếu đặt lại gắn với phiên trình duyệt, hiệu lực 10 phút, dùng một lần; chuyển sang trang đặt mật khẩu mới |
| 5 | Nhập mật khẩu mới hai lần, bấm Đặt lại | Kiểm tra phiếu còn hạn; mật khẩu mới 6–64 ký tự, hai lần nhập giống nhau |
| 6 | | Lưu mật khẩu mới dạng băm, gỡ tạm khoá và số lần sai, kết thúc mọi phiên đang mở của tài khoản, huỷ phiếu |
| 7 | | Chuyển về trang đăng nhập, báo "Đã đặt lại mật khẩu, mời đăng nhập" |

Luồng thay thế:
- `2a.` Để trống ô nào: báo "Nhập tên đăng nhập và số điện thoại hoặc email đã đăng ký".
- `3a.` Không khớp (sai tên đăng nhập hoặc sai liên hệ): báo chung "Tên đăng nhập hoặc số điện thoại, email không khớp với tài khoản đã đăng ký", không nói rõ sai ô nào.
- `3b.` Sai 5 lần trong cùng phiên trình duyệt: không cho xác minh tiếp, báo gọi hotline của cửa hàng để được hỗ trợ.
- `3c.` Một tên đăng nhập bị xác minh sai 5 lần (từ bất kỳ đâu): chặn xác minh tài khoản đó 15 phút.
- `3d.` Tài khoản là tài khoản nhân viên (khớp số điện thoại nhân viên): báo "Tài khoản nhân viên không tự đặt lại mật khẩu được. Liên hệ quản trị hệ thống để được cấp mật khẩu tạm" (quản trị đặt lại ở UC-HT-02, 2d).
- `3e.` Tài khoản ở trạng thái Đã khoá: báo "Tài khoản đã bị khoá, liên hệ cửa hàng", không tạo phiếu.
- `5a.` Phiếu hết hạn hoặc chưa xác minh (mở thẳng trang đặt lại): báo "Phiếu đặt lại mật khẩu đã hết hạn hoặc chưa xác minh, mời xác minh lại", quay về bước 1.
- `5b.` Mật khẩu mới không hợp lệ: báo lỗi như UC-HT-06 luồng 3a, 3b, giữ phiếu để nhập lại.

Ngoại lệ: mất kết nối cơ sở dữ liệu thì báo "Hệ thống đang bận, thử lại sau", mật khẩu cũ giữ nguyên.

Quy tắc nghiệp vụ: mật khẩu chỉ lưu dạng băm (YC-PCN-02); đặt lại xong các phiên cũ hết hiệu lực như đổi mật khẩu (YC-HT-09); chỉ khách hàng tự đặt lại, nhân viên phải qua quản trị hệ thống để giữ lưu vết người cấp mật khẩu tạm.

Ghi chú hiện thực: cửa hàng giả định chưa có dịch vụ gửi thư hoặc tin nhắn, nên xác minh bằng thông tin đã đăng ký thay cho gửi mã một lần; bộ đếm chặn theo tài khoản giữ trong bộ nhớ máy chủ, khởi động lại thì mất.

![Sơ đồ hoạt động UC-HT-07](so-do/hd-uc-ht-07.png)

## UC-HT-08 Trả lời tin nhắn tư vấn

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-HT-08 Trả lời tin nhắn tư vấn |
| Gói | G1 |
| Tác nhân chính | Nhân viên bán hàng, Quản lý cửa hàng |
| Tác nhân phụ | Không có |
| Mô tả | Nhân viên xem các cuộc trò chuyện khách gửi từ khung tư vấn (UC-MH-09), nhận phiên khách đang chờ, trả lời trực tiếp và kết thúc phiên tư vấn |
| Điều kiện trước | Đã đăng nhập với vai Nhân viên bán hàng hoặc Quản lý cửa hàng, đã đổi mật khẩu lần đầu |
| Điều kiện sau | Tin trả lời được lưu và hiện ngay ở khung chat của khách; phiên ghi nhân viên phụ trách; số tin chưa đọc được cập nhật |
| Màn hình | Trang trên website: `quan-tri/g1/tin-nhan.html` |

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Thấy số tin chưa đọc trên menu Tin nhắn tư vấn, mở trang | Mở kết nối thời gian thực (WebSocket) cho nhân viên sau khi kiểm vai; hiện danh sách tối đa 100 cuộc trò chuyện mới nhất: tên khách (khách vãng lai ghi kèm "vãng lai"), số điện thoại, trạng thái (Trợ lý tự động, Chờ nhân viên, Đang tư vấn), tin cuối, số chưa đọc, khách có đang trực tuyến không |
| 2 | Chọn một cuộc trò chuyện | Hiện 100 tin gần nhất (của khách, trợ lý tự động, nhân viên, thông báo hệ thống); đặt số chưa đọc của phiên về 0, cập nhật tổng chưa đọc cho mọi nhân viên đang mở trang |
| 3 | Gõ nội dung, bấm Gửi | Kiểm tra lại vai ở từng tin; nội dung không rỗng, tối đa 1000 ký tự |
| 4 | | Phiên chưa có người phụ trách hoặc do người khác phụ trách: chuyển phiên sang Đang tư vấn, ghi nhân viên này phụ trách, thêm thông báo "Nhân viên … đã tham gia cuộc trò chuyện" |
| 5 | | Lưu tin, tăng số chưa đọc phía khách, đẩy tin tới khung chat của khách và tới các nhân viên đang mở trang |
| 6 | Bấm Kết thúc tư vấn | Chuyển phiên về Trợ lý tự động, bỏ người phụ trách, gửi thông báo cảm ơn và hướng dẫn nhắn "gặp nhân viên" nếu cần thêm |

Luồng thay thế:
- `1a.` Khách mới bấm "gặp nhân viên" hoặc gửi tin trong phiên đang tư vấn: danh sách và số chưa đọc tự cập nhật, không cần tải lại trang.
- `2a.` Mở trang kèm mã phiên (từ đường dẫn có `?phien=`): tự chọn phiên đó.
- `3a.` Tin rỗng, quá 1000 ký tự hoặc dữ liệu gửi lên sai định dạng: báo lỗi ngay ở khung, không lưu.
- `3b.` Tài khoản vừa bị khoá hoặc bị bỏ vai trong lúc đang mở trang: báo "Tài khoản không còn quyền trả lời tin nhắn tư vấn", đóng kết nối.
- `6a.` Phiên đang ở Trợ lý tự động: báo "Cuộc trò chuyện này đang do trợ lý tự động trả lời, không có phiên tư vấn để kết thúc".

Ngoại lệ: mất kết nối thời gian thực thì trang báo mất kết nối và tự kết nối lại (giãn dần tới 15 giây một lần); tin đã lưu không mất.

Quy tắc nghiệp vụ: chỉ vai Nhân viên bán hàng và Quản lý cửa hàng trả lời tư vấn; giờ làm việc 8:00–21:00 (ngoài giờ hoặc không có nhân viên trực tuyến thì trợ lý tự động báo khách ở UC-MH-09); nhân viên chỉ thấy họ tên, số điện thoại của khách hàng đã đăng ký hoặc của khách vãng lai tự để lại, không thấy thông tin đăng nhập.

![Sơ đồ hoạt động UC-HT-08](so-do/hd-uc-ht-08.png)

## Sơ đồ use case phân hệ G1

![Sơ đồ use case phân hệ Quản trị hệ thống và báo cáo](so-do/uc-phan-he-g1.png)
