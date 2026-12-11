# Đặc tả use case hệ thống · G5 Kho, nhà cung cấp, bảo hành

Bản 0.3 (30/11/2026, cập nhật cả 8 đặc tả và sơ đồ hoạt động theo website sau đợt hoàn thiện) · G5 · làm theo khuôn mục 2 của [`../chung/mau-dac-ta.md`](../chung/mau-dac-ta.md)

Tên, mã use case theo [`../chung/danh-muc-use-case.md`](../chung/danh-muc-use-case.md); trạng thái đơn và trạng thái chiếc máy theo mục 4, 5 của [`../chung/lop-va-trang-thai-chung.md`](../chung/lop-va-trang-thai-chung.md).
Quy tắc `QĐx` dẫn lại từ [`dac-ta-nghiep-vu.md`](dac-ta-nghiep-vu.md); mã `YC-…` từ mục 3 của [`../chung/hien-trang-va-yeu-cau.md`](../chung/hien-trang-va-yeu-cau.md).

| Mã | Use case | Tác nhân | Đặc tả |
|---|---|---|---|
| UC-KB-01 | Quản lý nhà cung cấp | Thủ kho | ✓ dưới đây |
| UC-KB-02 | Lập đơn đặt hàng nhà cung cấp | Thủ kho | ✓ dưới đây |
| UC-KB-03 | Lập phiếu nhập kho, ghi số serial | Thủ kho | ★ dưới đây |
| UC-KB-04 | Lập phiếu xuất kho theo đơn | Thủ kho | ✓ dưới đây |
| UC-KB-05 | Kiểm kê, cảnh báo tồn thấp | Thủ kho | ✓ dưới đây |
| UC-KB-06 | Tiếp nhận bảo hành («include» UC-KB-07) | Nhân viên bán hàng | ★ dưới đây |
| UC-KB-07 | Tra cứu bảo hành (theo số serial hoặc số điện thoại) | Khách vãng lai | ✓ dưới đây |
| UC-KB-08 | Nhận lại máy về kho (giao không thành công, đổi trả) | Thủ kho | ✓ dưới đây |

## UC-KB-01 Quản lý nhà cung cấp

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-01 Quản lý nhà cung cấp |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Không có |
| Mô tả | Thủ kho thêm, sửa thông tin liên hệ của nhà cung cấp quen (hãng hoặc nhà phân phối chính thức) và gắn những mẫu máy nhà cung cấp đó cung cấp (mỗi mẫu một đến hai nhà cung cấp), chuyển nhà cung cấp sang ngừng hợp tác hoặc hợp tác lại, và xoá nhà cung cấp nhập nhầm chưa có chứng từ nào, để khi lập đơn đặt hàng chỉ đặt được mẫu máy với nhà cung cấp đang hợp tác đã gắn với mẫu đó |
| Điều kiện trước | Đã đăng nhập với vai Thủ kho; các mẫu máy đã có trong danh mục sản phẩm |
| Điều kiện sau | Thêm: có một `NhaCungCap` mới ở trạng thái Đang hợp tác cùng các dòng `NhaCungCapSanPham` của những mẫu máy đã chọn. Sửa: tên, số điện thoại, email, địa chỉ và danh sách mẫu máy cung cấp đã cập nhật. Mọi lần thêm, sửa, ngừng, hợp tác lại đều ghi người cập nhật và thời điểm cập nhật. Ngừng hợp tác: nhà cung cấp không còn trong danh sách chọn khi lập đơn đặt hàng (UC-KB-02), đơn và phiếu nhập cũ giữ nguyên. Xoá: nhà cung cấp chưa có đơn đặt hàng, phiếu nhập nào bị xoá khỏi danh mục cùng các dòng gắn mẫu máy |
| Màn hình | Trang `quan-tri/g5/nha-cung-cap.html` (danh sách, phân trang) và `quan-tri/g5/nha-cung-cap-form.html` (thêm, sửa) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Nhà cung cấp" | Hiện danh sách nhà cung cấp (mã, tên, điện thoại, email, địa chỉ, các mẫu máy cung cấp, người và thời điểm cập nhật lần cuối, trạng thái); nhà cung cấp đang hợp tác ở đầu, xếp theo tên |
| 2 | Bấm "Thêm nhà cung cấp" | Hiện biểu mẫu trống: tên nhà cung cấp, số điện thoại, email, địa chỉ; danh sách mọi mẫu máy để đánh dấu, mỗi mẫu ghi kèm những nhà cung cấp đã gắn |
| 3 | Nhập thông tin, đánh dấu các mẫu máy nhà cung cấp này cung cấp, bấm Lưu | Chuẩn hoá (bỏ khoảng trắng thừa, dấu chấm trong số điện thoại); kiểm tra tên không trống, không quá 150 ký tự; số điện thoại bắt đầu bằng 0 và có 9–14 chữ số; email (nếu có) đúng định dạng; địa chỉ không quá 255 ký tự |
| 4 | | Kiểm tra chưa có nhà cung cấp cùng tên (không phân biệt hoa thường); các mẫu đã chọn còn trong danh mục; không mẫu nào đã có đủ 2 nhà cung cấp khác |
| 5 | | Lưu `NhaCungCap` ở trạng thái Đang hợp tác cùng các mẫu máy đã chọn, ghi người cập nhật, thời điểm; quay về danh sách, báo "Đã thêm nhà cung cấp …" |

**Luồng thay thế**
- `2a.` Sửa: thủ kho bấm "Sửa" ở một dòng; hệ thống hiện biểu mẫu đã điền sẵn và đánh dấu sẵn các mẫu đang gắn, ghi người cập nhật lần cuối; thủ kho sửa thông tin, đánh dấu thêm hoặc bỏ mẫu rồi bấm Lưu; hệ thống làm như bước 3–4 (kiểm tra trùng tên với nhà cung cấp khác), kiểm thêm `4c`, lưu và báo "Đã cập nhật nhà cung cấp …".
- `2b.` Ngừng hợp tác: thủ kho bấm "Ngừng hợp tác"; hệ thống chuyển nhà cung cấp sang Ngừng hợp tác, ghi người cập nhật, báo "không lập đơn đặt hàng mới với nhà cung cấp này"; đơn đặt hàng đang mở và phiếu nhập cũ giữ nguyên.
- `2c.` Hợp tác lại: với nhà cung cấp đang ngừng, thủ kho bấm "Hợp tác lại"; hệ thống chuyển về Đang hợp tác, ghi người cập nhật.
- `2d.` Xoá: thủ kho bấm "Xoá" và xác nhận; hệ thống đếm đơn đặt hàng và phiếu nhập của nhà cung cấp; chưa có chứng từ nào thì bỏ các dòng gắn mẫu máy rồi xoá, báo "Đã xoá nhà cung cấp".
- `2e.` Xoá nhà cung cấp đã có đơn đặt hàng hoặc phiếu nhập: hệ thống báo "… đã có đơn đặt hàng hoặc phiếu nhập nên không xoá được; hãy chọn Ngừng hợp tác", không xoá.
- `3a.` Để trống tên, số điện thoại sai, email sai định dạng hoặc ô dài quá giới hạn: hệ thống giữ nguyên biểu mẫu với dữ liệu và các mẫu đã đánh dấu, báo lỗi của ô đó, không lưu.
- `4a.` Trùng tên với nhà cung cấp đã có: báo "Đã có nhà cung cấp tên …", giữ biểu mẫu, không lưu.
- `4b.` Có mẫu đã đủ 2 nhà cung cấp khác: báo "Mỗi mẫu máy chỉ đặt từ 1–2 nhà cung cấp (QĐ2); mẫu đã đủ 2 nhà cung cấp: … (tên hai nhà cung cấp)", giữ biểu mẫu, không lưu.
- `4c.` Khi sửa, bỏ gắn một mẫu mà mẫu đó không còn nhà cung cấp nào khác: báo "Bỏ gắn thì mẫu … không còn nhà cung cấp nào; mỗi mẫu cần ít nhất 1 nhà cung cấp (QĐ2). Gắn mẫu đó cho nhà cung cấp khác trước", không lưu.
- `4d.` Mẫu đã chọn bị xoá khỏi danh mục trong lúc nhập: báo "Có mẫu máy không còn trong danh mục, tải lại trang rồi chọn lại".

**Ngoại lệ**
- Nhà cung cấp đã bị người khác xoá khi đang sửa: báo "Không tìm thấy nhà cung cấp #…", quay về danh sách.
- Mất kết nối khi lưu: không lưu gì, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ2 của BUC-05 (mỗi mẫu máy đặt từ một hoặc hai nhà cung cấp là hãng hoặc nhà phân phối chính thức: hệ thống chặn mẫu thứ ba và chặn bỏ gắn khiến mẫu không còn nhà cung cấp); nhà cung cấp đã có chứng từ thì chỉ ngừng hợp tác, không xoá, để phiếu nhập cũ vẫn tra được (nhóm đặt); YC-KB-01; YC-HT-05 (lưu vết người sửa).

**Ghi chú hiện thực:** trang `/quan-tri/kho/nha-cung-cap` mở cho cả Thủ kho và Quản lý cửa hàng (quản lý cũng thêm, sửa được); mẫu máy mới thêm ở UC-SP-02 chưa có nhà cung cấp cho tới khi thủ kho gắn ở đây, hệ thống không chặn việc tạo mẫu như vậy.

![Sơ đồ hoạt động UC-KB-01](so-do/hd-uc-kb-01.png)

## UC-KB-02 Lập đơn đặt hàng nhà cung cấp

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-02 Lập đơn đặt hàng nhà cung cấp |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Quản lý cửa hàng (chỉnh số lượng, chọn nhà cung cấp, ghi ý kiến chủ cửa hàng và gửi nhà cung cấp) |
| Mô tả | Thủ kho lập đơn đặt hàng nhà cung cấp dạng đề xuất cho mẫu máy sắp hết hoặc mẫu khách cần; quản lý cửa hàng xin ý kiến chủ cửa hàng, chỉnh đơn rồi gửi nhà cung cấp; đơn đã gửi là căn cứ để nhận hàng ở UC-KB-03 |
| Điều kiện trước | Người làm từng bước đã đăng nhập với vai tương ứng; có ít nhất một nhà cung cấp Đang hợp tác đã gắn với mẫu máy cần đặt (UC-KB-01); mẫu máy đã có trong danh mục sản phẩm |
| Điều kiện sau | Có một `DonDatHangNCC` ghi nhà cung cấp, ngày lập, người lập, ghi chú, đơn của khách được đặt riêng (nếu có), từng mẫu máy và số lượng đặt, trạng thái Đề xuất. Khi gửi: đơn chuyển Đề xuất sang Đã gửi, ghi người gửi, ý kiến chủ cửa hàng và ngày giao dự kiến vào các cột riêng; đơn hiện trong danh sách chờ nhập của UC-KB-03. Khi nhận đủ hàng: đơn chuyển sang Đã nhận. Khi huỷ: đơn chuyển sang Đã huỷ, ghi lý do huỷ |
| Màn hình | Trang `quan-tri/g5/don-dat.html` (danh sách lọc theo trạng thái), `don-dat-lap.html` (lập đề xuất), `don-dat-chi-tiet.html` (duyệt, gửi, huỷ) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Thủ kho: mở trang "Đơn đặt hàng nhà cung cấp", bấm "Lập đề xuất đặt hàng" | Hiện mọi mẫu máy với số đang trong kho, mức tồn tối thiểu, các nhà cung cấp đã gắn; mẫu dưới mức tồn tối thiểu ở đầu và có sẵn số lượng gợi ý = max(1, 2 × mức tồn tối thiểu − số trong kho); hiện danh sách nhà cung cấp đang hợp tác |
| 2 | Chọn nhà cung cấp, nhập số lượng đặt cho từng mẫu máy, ghi chú lý do đặt; nếu đặt riêng cho đơn của khách thì nhập mã đơn đó; bấm "Lưu đề xuất" | Kiểm tra đã chọn nhà cung cấp và nhà cung cấp đang hợp tác; số lượng là số nguyên 0–999; có ít nhất một mẫu số lượng lớn hơn 0; ghi chú không quá 255 ký tự; nhà cung cấp đã gắn với mọi mẫu có trong đơn (QĐ2) |
| 3 | | Lưu `DonDatHangNCC` trạng thái Đề xuất cùng các dòng chi tiết, ghi người lập, ngày lập, đơn của khách (nếu có); hiện trang chi tiết đơn, báo "chờ quản lý cửa hàng xin ý kiến chủ và gửi nhà cung cấp" |
| 4 | Quản lý cửa hàng: mở đơn Đề xuất | Hiện từng mẫu máy: nhà cung cấp của mẫu, số trong kho hiện tại, số lượng đặt; ô chọn nhà cung cấp, ô ý kiến chủ cửa hàng, ô ngày giao dự kiến (không chọn được ngày trước hôm nay) |
| 5 | Đối chiếu số tồn và hàng bán chạy, chỉnh số lượng (để 0 thì bỏ mẫu đó), đổi nhà cung cấp nếu cần; xin ý kiến chủ cửa hàng (ngoài hệ thống), ghi ý kiến chủ và ngày giao dự kiến nhà cung cấp hẹn; bấm "Gửi nhà cung cấp" | Khoá đơn rồi kiểm tra đơn vẫn ở Đề xuất; ý kiến chủ cửa hàng không trống, không quá 255 ký tự; ngày giao dự kiến đã chọn và không trước hôm nay; nhà cung cấp đang hợp tác và đã gắn với mọi mẫu còn lại; đơn còn ít nhất một mẫu máy |
| 6 | | Lưu số lượng đã chỉnh, chuyển đơn sang Đã gửi, ghi người gửi, ý kiến chủ, ngày giao dự kiến; đơn hiện trong danh sách chờ nhập của thủ kho (UC-KB-03) |
| 7 | Quản lý cửa hàng: gửi đơn cho nhà cung cấp qua email, điện thoại hoặc cổng đặt hàng của hãng (ngoài hệ thống) | |

**Luồng thay thế**
- `1a.` Thủ kho đi từ trang Tồn kho (UC-KB-05), bấm "Lập đơn đặt cho mẫu sắp hết": hệ thống mở biểu mẫu như bước 1, đã điền sẵn số lượng gợi ý cho các mẫu dưới mức tồn tối thiểu.
- `2a.` Chưa chọn nhà cung cấp, nhà cung cấp đã ngừng hợp tác, số lượng không phải số nguyên hoặc ngoài 0–999, hoặc không mẫu nào có số lượng: báo lỗi, giữ nguyên số đã nhập, không lưu.
- `2b.` Hàng đặt riêng cho đơn của khách: thủ kho nhập mã đơn (dạng `DH000007`) vào ô "Đặt riêng cho đơn của khách"; hệ thống kiểm đơn có thật, đang Chờ xác nhận hoặc Đã xác nhận và có ít nhất một mẫu máy trong đơn đặt hàng này, rồi lưu đơn đặt gắn với đơn của khách; sai thì báo lỗi, không lưu. Quản lý báo khách thời gian chờ khoảng 2–4 tuần (QĐ3 của BUC-05). Khi hàng về, UC-KB-03 điền sẵn mã đơn này vào ô "Giữ cho đơn khách" để gắn serial cho đơn đó.
- `2c.` Nhà cung cấp đã chọn chưa gắn với một mẫu trong đơn: báo "Nhà cung cấp … không cung cấp mẫu …; chọn nhà cung cấp khác hoặc gắn mẫu ở trang Nhà cung cấp", không lưu.
- `5a.` Chủ cửa hàng chưa đồng ý (số lượng, nhà cung cấp hoặc giá nhập): quản lý cửa hàng không bấm gửi, chỉnh đơn theo ý chủ rồi xin ý kiến lại; đơn giữ trạng thái Đề xuất.
- `5b.` Chưa ghi ý kiến chủ cửa hàng: báo "Phải ghi ý kiến của chủ cửa hàng trước khi gửi nhà cung cấp", không gửi.
- `5c.` Đơn không còn ở Đề xuất (đã gửi hoặc đã huỷ trong lúc xem): báo "Đơn đặt hàng #… đang ở trạng thái …, không gửi được".
- `5d.` Huỷ đơn: thủ kho hoặc quản lý bấm "Huỷ đơn", ghi lý do (bắt buộc, không quá 255 ký tự); hệ thống khoá đơn, chỉ cho huỷ đơn Đề xuất hoặc đơn Đã gửi chưa có phiếu nhập nào, chuyển đơn sang Đã huỷ và lưu lý do huỷ; đơn đã có phiếu nhập thì báo không huỷ được.
- `5e.` Chưa chọn ngày giao dự kiến hoặc chọn ngày trước hôm nay: báo "Chọn ngày giao dự kiến nhà cung cấp hẹn" (hoặc "không được trước hôm nay"), không gửi.
- `5f.` Đổi sang nhà cung cấp không gắn với một mẫu còn lại trong đơn: báo như `2c`, không gửi.
- `6a.` Nhận hàng: mỗi lần lưu phiếu nhập (UC-KB-03) hệ thống cộng số đã nhập theo mẫu; khi mọi mẫu đã nhận đủ số đặt, đơn chuyển Đã gửi sang Đã nhận.

**Ngoại lệ**
- Hai người cùng xử lý một đơn (một người gửi, một người huỷ): đơn bị khoá khi ghi, người lưu sau nhận báo trạng thái hiện tại của đơn, không ghi đè.
- Mất kết nối khi lưu: đơn và các dòng chi tiết lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ1 (đơn phải được chủ cửa hàng duyệt trước khi gửi), QĐ2 (đặt từ nhà cung cấp quen, đang hợp tác, đã gắn với mẫu máy), QĐ3 (hàng đặt riêng theo đơn khách, chờ 2–4 tuần) của BUC-05; YC-KB-01, YC-KB-05 (gợi ý số lượng cho mẫu dưới mức tồn tối thiểu).
Trạng thái đơn đặt hàng nhà cung cấp: Đề xuất → Đã gửi → Đã nhận; Đề xuất hoặc Đã gửi (chưa nhập) → Đã huỷ (nhóm đặt).

![Sơ đồ hoạt động UC-KB-02](so-do/hd-uc-kb-02.png)

## UC-KB-03 Lập phiếu nhập kho, ghi số serial

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-03 Lập phiếu nhập kho, ghi số serial |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Không có |
| Mô tả | Thủ kho nhận hàng nhà cung cấp giao, lập phiếu nhập kho theo mẫu 01-VT ghi số lượng theo chứng từ và số lượng thực nhập, ghi số serial của từng chiếc máy đạt yêu cầu; các chiếc máy vào kho ở trạng thái Trong kho |
| Điều kiện trước | Đã đăng nhập với vai Thủ kho; nhà cung cấp đã có trong danh mục (UC-KB-01); có đơn đặt hàng nhà cung cấp đã duyệt (UC-KB-02); mẫu máy đã có trong danh mục sản phẩm |
| Điều kiện sau | Có một `PhieuNhap` ghi nhà cung cấp, đơn đặt hàng, số hoá đơn, ngày hoá đơn, tên người giao, ngày nhập, người lập, ghi chú chênh lệch và tình trạng hàng; mỗi dòng có mẫu máy, số lượng theo chứng từ, số lượng thực nhập, đơn giá nhập; mỗi chiếc máy thực nhập có một `SanPhamSerial` mới ở trạng thái Trong kho, ghi `ngayNhap` (gắn đơn của khách nếu là hàng đặt riêng); số tồn của mẫu máy tăng theo số thực nhập; phiếu đã lưu thì khoá, chỉ sửa qua `PhieuDieuChinh` |
| Màn hình | Trang `quan-tri/g5/phieu-nhap.html` (danh sách, phân trang), `phieu-nhap-chon-don.html` (chọn đơn đặt hàng), `phieu-nhap-lap.html` (lập phiếu, kiểm serial khi quét), `phieu-nhap-chi-tiet.html` (phiếu đã khoá, phiếu điều chỉnh) và `in-phieu-nhap.html` (in mẫu 01-VT) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Nhập kho", bấm "Lập phiếu nhập" | Hiện danh sách đơn đặt hàng nhà cung cấp Đã gửi chưa nhận đủ (mã đơn, nhà cung cấp, ngày giao dự kiến) |
| 2 | Chọn đơn đặt hàng của lô hàng vừa về | Kiểm tra đơn vẫn Đã gửi; tạo phiếu nhập nháp: chép từng mẫu máy, số đặt, số đã nhập; điền sẵn số theo chứng từ và số thực nhập bằng số còn thiếu, đơn giá nhập gần nhất của mẫu; đơn đặt riêng cho đơn của khách thì điền sẵn mã đơn đó vào ô "Giữ cho đơn khách" của các mẫu thuộc đơn khách; mẫu có giá bán từ 15 000 000 đ trở lên được đánh dấu "Bật thử trước khi nhận" |
| 3 | Nhập số hoá đơn nhà cung cấp, ngày hoá đơn, tên người giao; với từng mẫu máy: sửa số lượng theo chứng từ (theo hoá đơn), số lượng thực nhập (sau khi đếm, kiểm thùng, bật thử máy giá trị cao), đơn giá nhập | |
| 4 | Với từng chiếc máy thực nhập: quét hoặc gõ số serial, mỗi dòng một máy | Trang kiểm ngay từng serial vừa quét: đúng định dạng (chữ in hoa, số, dấu `. _ / -`, không quá 50 ký tự), chưa gõ trùng trên phiếu, chưa có trong hệ thống (hỏi máy chủ qua `/kiem-serial`); báo lỗi dưới ô serial và đếm "Đã ghi … / … serial · còn thiếu …" so với số thực nhập |
| 5 | Bấm "Lưu phiếu nhập" | Trang chặn gửi nếu còn serial lỗi. Máy chủ khoá đơn đặt hàng rồi kiểm lại: đơn vẫn Đã gửi; số hoá đơn không trống, không quá 30 ký tự; ngày hoá đơn (nếu có) không sau hôm nay; mỗi mẫu có số chứng từ lớn hơn 0, số thực nhập không lớn hơn số chứng từ và không vượt số còn phải nhận của đơn; đơn giá lớn hơn 0; số serial của mẫu đúng bằng số thực nhập, đúng định dạng, không trùng trên phiếu và chưa có trong hệ thống; có mẫu thực nhập ít hơn chứng từ thì phải ghi tình trạng hàng |
| 6 | | Lưu `PhieuNhap` cùng các dòng chi tiết, ghi người lập, thời điểm, ghi chú "Chênh lệch: …; Tình trạng: …"; tạo `SanPhamSerial` cho từng chiếc ở trạng thái Trong kho, ghi `ngayNhap`; số tồn của mẫu máy tăng; khoá phiếu |
| 7 | | Cập nhật số đã nhập của đơn đặt hàng nhà cung cấp (nhận đủ thì đơn sang Đã nhận); hiện trang chi tiết phiếu, báo "Phiếu đã khoá" |
| 8 | Bấm "In phiếu (2 liên, A4)" | Mở trang in phiếu nhập kho mẫu 01-VT gồm liên 1 lưu tại kho và liên 2 giao người giao hàng (số theo chứng từ, thực nhập, đơn giá, thành tiền, tổng tiền bằng chữ, serial, chỗ ký); thủ kho in, cùng người giao ký |

**Luồng thay thế**
- `1a.` Không có đơn đặt hàng nào Đã gửi chưa nhận đủ: hiện "Không có đơn đặt hàng chờ nhập"; hàng không có đơn đặt hàng thì không nhận vào kho (QĐ1 của BUC-05).
- `2a.` Đơn đặt hàng không còn ở Đã gửi (đã nhận đủ hoặc bị huỷ): báo "Đơn đặt hàng #… đang ở trạng thái …; chỉ nhận hàng cho đơn đã gửi nhà cung cấp và chưa nhận đủ", quay về bước 1.
- `3a.` Hàng thiếu, thùng móp hoặc máy bật thử không chạy: thủ kho trả chiếc máy hư cho người giao, nhập số thực nhập nhỏ hơn số theo chứng từ và ghi lý do (thiếu, hư) vào ô tình trạng hàng; hệ thống ghi phần chênh lệch vào phiếu để báo nhà cung cấp giao bù hoặc đổi máy; hàng giao bù về sau lập phiếu nhập mới cho cùng đơn đặt hàng.
- `4a.` Serial sai định dạng, đã có trong hệ thống hoặc đã gõ trên phiếu này: trang báo ngay dưới ô "Serial … đã tồn tại (phiếu nhập #…)" (hoặc lỗi định dạng), tô đỏ ô; thủ kho đọc lại tem trên máy rồi sửa.
- `4b.` Lô hàng đặt riêng cho đơn của khách: ô "Giữ cho đơn khách" đã điền sẵn (hoặc thủ kho tự nhập mã đơn); hệ thống kiểm đơn đó đang Chờ xác nhận hoặc Đã xác nhận và có mẫu máy này, rồi gắn đơn vào các serial của dòng để UC-KB-04 chỉ xuất những chiếc này cho đúng đơn đó.
- `5a.` Còn serial lỗi khi bấm Lưu: trang không gửi, báo "Còn serial không hợp lệ, xem thông báo dưới ô serial rồi sửa trước khi lưu", đưa con trỏ tới ô lỗi đầu tiên.
- `5b.` Máy chủ phát hiện lỗi (số thực nhập lớn hơn chứng từ, vượt số còn phải nhận, thiếu hoặc thừa serial, serial trùng, thiếu số hoá đơn, đơn giá sai, chênh lệch mà chưa ghi tình trạng hàng): báo đúng lỗi đó ("Mẫu … còn thiếu … serial", "Số thực nhập không được lớn hơn số theo chứng từ"…), giữ nguyên phiếu nháp, không lưu.
- `7a.` Phát hiện ghi sai serial sau khi phiếu đã khoá: không sửa phiếu; thủ kho mở phiếu nhập, ở khối "Lập phiếu điều chỉnh" ghi lý do, đánh dấu serial ghi sai cần bỏ (chỉ máy của phiếu còn Trong kho) và gõ serial đúng cần thêm theo từng dòng mẫu máy; hệ thống khoá các serial bị bỏ, kiểm lý do bắt buộc (không quá 255 ký tự), có ít nhất một serial bỏ hoặc thêm, serial thêm đúng định dạng, không trùng và chưa có trong hệ thống, số máy của mỗi dòng sau điều chỉnh không vượt số theo chứng từ; lưu `PhieuDieuChinh` (loại Điều chỉnh phiếu nhập, dẫn số phiếu gốc, người lập, thời điểm) cùng các dòng `ChiTietDieuChinh`; máy bị bỏ chuyển Trong kho sang Đã loại khỏi kho, máy thêm vào ở Trong kho; phiếu gốc giữ nguyên, trang chi tiết liệt kê các phiếu điều chỉnh.
- `7b.` Điều chỉnh làm số máy vượt số theo chứng từ: báo "Mẫu …: sau điều chỉnh có … máy, vượt số theo chứng từ (…). Hàng giao bù lập phiếu nhập mới theo đơn đặt hàng", không lưu.

**Ngoại lệ**
- Mất kết nối khi lưu: phiếu nhập, các serial và số tồn lưu cùng một lần; lỗi thì không lưu gì, giữ nguyên phiếu nháp trên màn hình, báo "Chưa lưu được, thử lại".
- Hai thủ kho cùng nhập một serial gần như cùng lúc: hệ thống kiểm tra lại lúc ghi, người lưu sau nhận báo "Chưa lưu được, thử lại: có serial vừa được người khác nhập vào hệ thống", không lưu gì.

**Quy tắc nghiệp vụ:** QĐ1 (đơn đặt hàng đã duyệt mới nhận), QĐ4 (bật thử máy giá trị cao, mức 15 000 000 đ do nhóm đặt), QĐ5 (mọi chiếc máy đều ghi serial, kể cả hàng giá thấp), QĐ6 (mẫu 01-VT có số theo chứng từ và thực nhập, 2 liên), QĐ7 (phiếu đã ký không sửa, lập phiếu điều chỉnh), QĐ8 (công nợ theo số thực nhập) của BUC-05;
YC-KB-02, YC-KB-04; YC-HT-05; trạng thái chiếc máy theo mục 5 của `lop-va-trang-thai-chung.md` ((mới) sang Trong kho; Trong kho sang Đã loại khỏi kho khi điều chỉnh bỏ serial). Serial là duy nhất trong toàn hệ thống (nhóm đặt).

**Ghi chú hiện thực:** website chưa có danh sách chờ kế toán đối chiếu phiếu nhập với hoá đơn nhà cung cấp và chưa ghi công nợ nhà cung cấp (bước 8, 9 của BUC-05 làm ngoài hệ thống); ô "tình trạng hàng" là một ô chung cho cả phiếu, không tách theo từng mẫu máy.

![Sơ đồ hoạt động UC-KB-03](so-do/hd-uc-kb-03.png)

## UC-KB-04 Lập phiếu xuất kho theo đơn

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-04 Lập phiếu xuất kho theo đơn |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Không có |
| Mô tả | Thủ kho lập phiếu xuất kho theo mẫu 02-VT cho đơn đã xác nhận, chọn đúng những chiếc máy (theo serial) đang trong kho của từng mẫu máy trong đơn; máy sang Đã xuất, đơn sang Đang giao |
| Điều kiện trước | Đã đăng nhập với vai Thủ kho; đơn ở trạng thái Đã xác nhận (UC-DH-01); đã có lịch giao hoặc ghi gửi đơn vị vận chuyển (UC-DH-02) |
| Điều kiện sau | Có một `PhieuXuat` của đơn, ghi lý do xuất, ngày xuất, người lập, đúng những serial đã xuất; mỗi mẫu máy có một `DongPhieuXuat` ghi số lượng yêu cầu và số lượng thực xuất; người nhận hàng (nhân viên giao hàng – kỹ thuật hoặc đơn vị vận chuyển) lấy từ phiếu giao của đơn; các chiếc máy chuyển Trong kho sang Đã xuất, gắn với đơn; số tồn của mẫu máy giảm; đơn chuyển Đã xác nhận sang Đang giao, thêm một dòng `LichSuTrangThaiDon`; phiếu đã lưu thì khoá |
| Màn hình | Trang `quan-tri/g5/phieu-xuat.html` (đơn chờ xuất, yêu cầu đổi máy chờ xuất, phiếu đã lập), `phieu-xuat-lap.html` (chọn, quét serial), `phieu-xuat-chi-tiet.html` (phiếu đã khoá) và `in-phieu-xuat.html` (in mẫu 02-VT) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Xuất kho" | Hiện hai danh sách: đơn Đã xác nhận chưa có phiếu xuất (mã đơn, người nhận, ngày giờ hẹn giao, người giao hoặc đơn vị vận chuyển kèm mã vận đơn), đơn hẹn giao sớm ở đầu; và "Yêu cầu đổi máy đã duyệt chờ xuất máy mới" (yêu cầu, mẫu máy) |
| 2 | Chọn một đơn, bấm "Lập phiếu xuất" | Kiểm tra đơn vẫn Đã xác nhận và chưa có phiếu xuất; tạo phiếu xuất nháp với lý do "Xuất bán theo đơn DH…"; chép từng mẫu máy và số lượng yêu cầu từ đơn; với mỗi mẫu máy hiện danh sách serial đang Trong kho, serial nhập trước ở đầu, đánh dấu sẵn đủ số cần xuất |
| 3 | Với từng chiếc máy lấy trên kệ: quét serial vào ô quét hoặc đánh dấu serial trong danh sách | |
| 4 | Bấm "Lưu phiếu xuất" | Khoá đơn và các serial đã chọn, lập lại phiếu nháp để kiểm: đơn vẫn Đã xác nhận, chưa có phiếu xuất; mỗi mẫu đủ máy; từng serial có trong hệ thống, thuộc một mẫu của phiếu, đang Trong kho, không giữ riêng cho đơn khác, không chọn hai lần; mỗi mẫu có số serial đã chọn bằng số lượng yêu cầu |
| 5 | | Lưu `PhieuXuat` cùng các serial và `DongPhieuXuat` (số lượng yêu cầu, thực xuất của từng mẫu); gắn từng chiếc máy với đơn, chuyển Trong kho sang Đã xuất; giảm số tồn; ghi người lập, thời điểm; khoá phiếu |
| 6 | | Chuyển đơn Đã xác nhận sang Đang giao, thêm dòng lịch sử "Xuất kho theo phiếu xuất #…"; hiện trang chi tiết phiếu xuất; đơn hiện trong danh sách theo dõi giao hàng (UC-DH-03) |
| 7 | Bấm "In phiếu (mẫu 02-VT, A4)" | Mở trang in phiếu xuất kho mẫu 02-VT gồm liên 1 lưu tại kho và liên 2 giao người nhận hàng (mẫu máy, số lượng yêu cầu, thực xuất, đơn giá, thành tiền, tổng tiền bằng chữ, serial, chỗ ký); người nhận hàng ký |

**Luồng thay thế**
- `1a.` Không có đơn chờ xuất: hiện "Không có đơn chờ xuất kho".
- `1b.` Xuất máy đổi cho yêu cầu đổi trả đã duyệt (UC-DH-06): thủ kho chọn yêu cầu trong danh sách "Yêu cầu đổi máy đã duyệt chờ xuất máy mới", bấm "Lập phiếu xuất"; hệ thống kiểm yêu cầu vẫn Đã duyệt, hình thức Đổi máy và chưa có phiếu xuất máy đổi; số cần xuất là số máy khách trả theo từng mẫu; lý do xuất "Xuất đổi máy cho yêu cầu #…"; làm như bước 3–5 nhưng không đổi trạng thái đơn (đơn giữ Hoàn thành); máy mới ở Đã xuất cho tới khi nhân viên bán hàng giao cho khách và bấm "Đã giao máy đổi" ở UC-DH-06. Yêu cầu đã có phiếu xuất máy đổi thì ra khỏi danh sách chờ.
- `2a.` Đơn có máy đặt riêng (serial đã gắn mã đơn ở UC-KB-03): hệ thống chỉ hiện những serial gắn với đơn này cho mẫu máy đó.
- `2b.` Mẫu máy trong đơn không đủ số chiếc Trong kho (không kể máy giữ riêng cho đơn khác): báo "Mẫu … còn …, đơn cần …"; không cho lưu phiếu, báo nhân viên bán hàng gọi khách hẹn lại; thủ kho có thể lập đơn đặt hàng nhà cung cấp (UC-KB-02).
- `2c.` Đơn không còn Đã xác nhận hoặc đã có phiếu xuất: báo "Đơn DH… đã ở trạng thái …, không xuất kho được" (hoặc "đã có phiếu xuất kho"), quay về danh sách.
- `4a.` Serial không có trong hệ thống, thuộc mẫu không có trong phiếu, không ở trạng thái Trong kho, đã giữ riêng cho đơn khác, hoặc đơn có máy đặt riêng mà chọn máy khác: báo "Serial … không xuất được: …" kèm lý do, không lưu, giữ các serial đã chọn để sửa.
- `4b.` Serial chọn hai lần trên phiếu: báo "Serial … đã chọn trên phiếu này, không nhận lần hai", không lưu.
- `4c.` Số serial đã chọn khác số lượng yêu cầu: báo "Mẫu … cần … chiếc, đã chọn …", không lưu.
- `4d.` Đơn đã đổi trạng thái trong lúc lập phiếu (khách huỷ ở UC-DH-01): báo "Đơn DH… đã ở trạng thái …", không lưu phiếu, các serial giữ Trong kho.
- `6a.` Phát hiện xuất nhầm serial sau khi phiếu đã khoá: không sửa phiếu; thủ kho lập phiếu điều chỉnh dẫn số phiếu gốc, ghi lý do; hệ thống đổi trạng thái hai chiếc máy theo phiếu điều chỉnh.

**Ngoại lệ**
- Mất kết nối khi lưu: phiếu xuất, trạng thái các chiếc máy, số tồn và trạng thái đơn lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".
- Hai thủ kho cùng chọn một serial cho hai phiếu: serial bị khoá khi lưu, người lưu sau nhận báo như `4a` (máy đã Đã xuất).

**Quy tắc nghiệp vụ:** Phiếu xuất là chứng từ duy nhất ghi serial theo đơn, dùng để tra bảo hành (BUC-09 bước 2, QĐ4); xuất đúng serial gắn riêng cho đơn đặt riêng (dòng thay thế tại bước 6 của BUC-05); phiếu xuất kho theo mẫu 02-VT có số lượng yêu cầu và thực xuất, 2 liên (nhóm đặt, cùng cách với mẫu 01-VT ở QĐ6 của BUC-05);
YC-KB-03, YC-KB-04; YC-HT-05 (lưu vết ai xuất kho, lúc nào); trạng thái chiếc máy theo mục 5 (Trong kho sang Đã xuất), trạng thái đơn theo mục 4 (Đã xác nhận sang Đang giao) của `lop-va-trang-thai-chung.md`.

**Ghi chú hiện thực:** website chưa có phiếu điều chỉnh cho phiếu xuất (`6a`): xuất nhầm serial sau khi phiếu đã khoá phải xử lý ngoài hệ thống; số lượng thực xuất luôn bằng số yêu cầu vì hệ thống không cho lưu phiếu xuất thiếu.

![Sơ đồ hoạt động UC-KB-04](so-do/hd-uc-kb-04.png)

## UC-KB-05 Kiểm kê, cảnh báo tồn thấp

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-05 Kiểm kê, cảnh báo tồn thấp |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Không có |
| Mô tả | Thủ kho xem số máy theo từng mẫu và từng trạng thái serial, đặt mức tồn tối thiểu riêng cho từng mẫu và thấy ngay mẫu máy dưới mức đó để lập đơn đặt hàng; khi kiểm kê, thủ kho nhập số đếm thực tế, hệ thống lưu thành một phiên kiểm kê, so với số Trong kho, chỉ ra mẫu lệch; mẫu thiếu mà không tìm ra thì lập biên bản hao hụt đúng những chiếc máy mất |
| Điều kiện trước | Đã đăng nhập với vai Thủ kho; các chiếc máy đã được ghi serial khi nhập (UC-KB-03) |
| Điều kiện sau | Thủ kho có bảng tồn theo mẫu và trạng thái chiếc máy cùng danh sách mẫu dưới mức tồn tối thiểu. Đặt mức: `SanPham.tonToiThieu` của các mẫu đã sửa được lưu (0 là không theo dõi). Kiểm kê: có một `PhienKiemKe` (thời điểm, người lập, ghi chú) và các dòng `ChiTietKiemKe` (số hệ thống lúc kiểm, số đếm thực tế) để xem lại, in hoặc tải CSV làm biên bản kiểm kê. Số tồn trên hệ thống **không** bị sửa theo số đếm; chỉ khi lập biên bản hao hụt thì những chiếc máy được chọn mới chuyển Trong kho sang Đã loại khỏi kho, có một `PhieuDieuChinh` loại Biên bản hao hụt gắn với phiên |
| Màn hình | Trang `quan-tri/g5/ton-kho.html` (tồn theo mẫu, mức tối thiểu, nhập số đếm, các phiên đã lưu) và `kiem-ke-chi-tiet.html` (kết quả một phiên, biên bản hao hụt, in) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Tồn kho, kiểm kê" | Đếm serial theo mẫu máy và trạng thái; hiện bảng tồn theo mẫu (kèm mức tồn tối thiểu và nhà cung cấp của mẫu), tổng số máy trong kho, số mẫu dưới mức tồn tối thiểu; tô nổi và ghi "Dưới tồn tối thiểu" ở mẫu có mức lớn hơn 0 và số Trong kho không quá mức đó; hiện danh sách các phiên kiểm kê đã lưu (phân trang) |
| 2 | Đếm máy trên kệ theo từng mẫu, nhập số đếm thực tế vào cột "Đếm thực tế" của những mẫu đã đếm, ghi chú (nếu cần), bấm "So với hệ thống" | Kiểm tra số đếm là số nguyên không âm, có ít nhất một mẫu đã nhập, ghi chú không quá 255 ký tự |
| 3 | | Lưu `PhienKiemKe` ghi thời điểm, người lập; mỗi mẫu đã đếm một dòng ghi số Trong kho của hệ thống lúc đó và số đếm thực tế; mở trang kết quả phiên: bảng mã, tên, model, hệ thống, thực tế, chênh lệch; báo "Kiểm kê khớp" hoặc "Có … mẫu máy lệch" |
| 4 | Bấm "Tải kết quả kiểm kê (CSV)" hoặc "In biên bản" | Xuất tệp CSV của phiên (ghi số phiên, thời điểm, người lập) hoặc in trang kết quả làm biên bản kiểm kê; phiên đã lưu mở lại được bất cứ lúc nào |
| 5 | Với mẫu dưới mức tồn tối thiểu: bấm "Lập đơn đặt cho mẫu sắp hết" | Mở UC-KB-02 Lập đơn đặt hàng nhà cung cấp, điền sẵn số lượng gợi ý = max(1, 2 × mức tồn tối thiểu − số Trong kho) cho các mẫu đó |

**Luồng thay thế**
- `1a.` Không có mẫu nào dưới mức tồn tối thiểu: không hiện cảnh báo; thủ kho có thể kiểm kê tiếp (bước 2) hoặc kết thúc.
- `1b.` Đặt mức tồn tối thiểu: thủ kho (hoặc quản lý cửa hàng theo mức chủ quy định) sửa số ở cột "Tồn tối thiểu" của các mẫu, bấm "Lưu mức tồn tối thiểu"; hệ thống kiểm mỗi mức là số nguyên 0–999 (0 là không theo dõi mẫu đó), lưu những mẫu có mức thay đổi, báo "Đã lưu mức tồn tối thiểu mới cho … mẫu máy"; mức sai thì báo "Mức tồn tối thiểu của mẫu … phải từ 0 đến 999", giữ số đã nhập. Mẫu chưa đặt mức dùng mức mặc định 2.
- `2a.` Chưa nhập số đếm của mẫu nào: báo "Chưa nhập số đếm thực tế của mẫu máy nào", không lưu phiên.
- `2b.` Số đếm không phải số nguyên hoặc âm: báo "Số đếm của mẫu … không phải số nguyên" (hoặc "không được âm"), giữ số đã nhập để sửa.
- `3a.` Mẫu thiếu (đếm ít hơn hệ thống): thủ kho kiểm lại theo serial, đối chiếu phiếu nhập (UC-KB-03), phiếu xuất (UC-KB-04) và máy nhận lại (UC-KB-08) trong kỳ; tìm ra do ghi sai phiếu nhập thì lập phiếu điều chỉnh (`7a` của UC-KB-03). Không tìm ra: trên trang phiên, ở khối "Biên bản hao hụt" của mẫu đó, thủ kho đánh dấu đúng serial những chiếc không thấy trên kệ (trong danh sách máy Trong kho của mẫu), ghi lý do, bấm "Lập biên bản hao hụt"; hệ thống khoá phiên, kiểm lý do bắt buộc (không quá 255 ký tự), đã chọn ít nhất một serial, số serial chọn không vượt số máy thiếu chưa xử lý, mỗi serial đúng mẫu và đang Trong kho; lưu `PhieuDieuChinh` loại Biên bản hao hụt gắn với phiên, các máy đã chọn chuyển Trong kho sang Đã loại khỏi kho; dòng của mẫu ghi "Đã lập biên bản hao hụt" khi đã xử lý hết số thiếu.
- `3b.` Mẫu thừa (đếm nhiều hơn hệ thống): trang phiên liệt kê tới 5 phiếu nhập gần nhất của mẫu đó; thủ kho mở phiếu nhập gốc, kiểm serial bị sót và lập phiếu điều chỉnh thêm serial (`7a` của UC-KB-03).
- `3c.` Kiểm kê khớp: thủ kho tải hoặc in kết quả làm biên bản (bước 4) rồi kết thúc.
- `3d.` Lập biên bản hao hụt cho mẫu không thiếu, chọn nhiều serial hơn số thiếu, hoặc serial không còn Trong kho: báo lỗi tương ứng ("Mẫu … chỉ thiếu … máy chưa xử lý, đã chọn …"…), không lập.

**Ngoại lệ**
- Trong lúc đếm có phiếu nhập hoặc phiếu xuất mới được lưu: số hệ thống của phiên lấy theo lúc bấm "So với hệ thống"; thủ kho kiểm lại mẫu bị ảnh hưởng.
- Hai người cùng lập biên bản hao hụt cho một phiên: phiên và các serial bị khoá khi ghi, người lưu sau được kiểm lại theo số máy thiếu còn chưa xử lý.

**Quy tắc nghiệp vụ:** mức tồn tối thiểu của từng mẫu máy theo mức chủ cửa hàng quy định (vấn đề "không có mức tồn tối thiểu, hay báo muộn" của BUC-05, `MP1 E1`, `MP2 E1`); số lượng gợi ý đặt đưa mẫu về khoảng gấp đôi mức tối thiểu, ít nhất 1 (nhóm đặt); kiểm kê định kỳ (hằng tháng hoặc hằng quý), lệch thì kiểm lại theo serial và phiếu nhập, xuất trong kỳ, mất thật thì lập biên bản (`MP2 E3`, `MP3 E3`); số tồn chỉ thay đổi qua phiếu nhập, phiếu xuất, nhận lại máy, phiếu điều chỉnh và biên bản hao hụt, không sửa tay (nhóm đặt); YC-KB-05; trạng thái chiếc máy theo mục 5 của `lop-va-trang-thai-chung.md` (Trong kho sang Đã loại khỏi kho).

**Ghi chú hiện thực:** trang mở cho cả Thủ kho và Quản lý cửa hàng: chỉ thủ kho nhập số đếm, còn mức tồn tối thiểu và biên bản hao hụt thì cả hai vai đều làm được.

![Sơ đồ hoạt động UC-KB-05](so-do/hd-uc-kb-05.png)

## UC-KB-06 Tiếp nhận bảo hành

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-06 Tiếp nhận bảo hành |
| Gói | G5 |
| Tác nhân chính | Nhân viên bán hàng |
| Tác nhân phụ | Thủ kho (ghi ngày gửi trung tâm bảo hành hãng và ngày nhận máy về) |
| Mô tả | Nhân viên bán hàng tiếp nhận máy lỗi của khách, tra chiếc máy theo serial (UC-KB-07), lập phiếu tiếp nhận bảo hành ghi lỗi, loại xử lý và ngày hẹn trả, in phiếu 2 liên; hệ thống đếm số lần bảo hành của chiếc máy, theo dõi máy gửi hãng tới khi trả lại khách và lưu hạn bảo hành mới sau mỗi lần |
| Điều kiện trước | Người làm từng bước đã đăng nhập với vai tương ứng; chiếc máy khách mang tới ở trạng thái Đã bán |
| Điều kiện sau | Có một `PhieuBaoHanh` gắn với chiếc máy, ghi họ tên và số điện thoại khách, ngày nhận, mô tả lỗi, tình trạng bên ngoài, loại xử lý (Gửi hãng, Lỗi do lắp đặt, Bảo hành tại nhà), có phí hay không, ngày hẹn trả, lần thứ mấy, người tiếp nhận, trạng thái Đã tiếp nhận; chiếc máy chuyển Đã bán sang Đang bảo hành, `ngayBan` giữ nguyên; số lần bảo hành của chiếc máy tăng một. Khi trả máy: phiếu ghi ngày gửi hãng, ngày nhận về, kết quả, ngày trả và hạn bảo hành mới (hạn gốc cộng tổng số ngày máy nằm ở hãng), trạng thái Đã trả khách; chiếc máy chuyển Đang bảo hành sang Đã bán |
| Màn hình | Trang `quan-tri/g5/bao-hanh.html` (tra cứu, phiếu đang mở, phiếu đã trả), `bao-hanh-tiep-nhan.html` (lập phiếu), `bao-hanh-chi-tiet.html` (gửi hãng, nhận về, trả khách, đổi hẹn) và `in-phieu-bao-hanh.html` (in phiếu tiếp nhận) của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Nhân viên bán hàng: mở trang "Bảo hành" | Hiện ô tra theo số serial, số điện thoại người mua hoặc mã đơn; danh sách phiếu đang mở (tô nổi phiếu quá ngày hẹn, đếm số phiếu quá hạn) và phiếu đã trả khách |
| 2 | Nhập số serial đọc trên tem máy (hoặc số điện thoại, mã đơn), bấm Tra | Thực hiện UC-KB-07 Tra cứu bảo hành: hiện chiếc máy (tên, model, serial), đơn, người mua, ngày bán, hạn gốc, số ngày đã nằm ở hãng, hạn bảo hành, các lần bảo hành trước |
| 3 | Chọn chiếc máy, bấm "Lập phiếu tiếp nhận" | Kiểm tra chiếc máy không có phiếu đang mở; hiện biểu mẫu với họ tên, số điện thoại người nhận của đơn điền sẵn, ngày hẹn trả mặc định 10 ngày sau, cảnh báo nếu là lần thứ 3 |
| 4 | Sửa họ tên, số điện thoại khách nếu cần; ghi lời khách tả lỗi, tình trạng bên ngoài (trầy, móp, thiếu phụ kiện); chọn loại xử lý (Gửi hãng, Lỗi do lắp đặt, Bảo hành tại nhà); chọn ngày hẹn trả (thường trong 7–15 ngày); bấm "Lưu phiếu tiếp nhận" | Khoá chiếc máy rồi kiểm tra: không có phiếu đang mở; máy ở trạng thái Đã bán; chưa bảo hành đủ 3 lần; còn hạn hoặc khách đã đồng ý sửa có phí; họ tên bắt buộc, tối đa 100 ký tự; số điện thoại 10–11 chữ số bắt đầu bằng 0; mô tả lỗi bắt buộc, tối đa 400 ký tự; tình trạng bên ngoài bắt buộc, tối đa 255 ký tự; ngày hẹn không trước hôm nay |
| 5 | | Tạo `PhieuBaoHanh` trạng thái Đã tiếp nhận, ghi lần thứ, loại xử lý, có phí (khi máy hết hạn), người tiếp nhận, thời điểm; chuyển chiếc máy Đã bán sang Đang bảo hành; mở trang chi tiết phiếu, báo "Đã lập phiếu tiếp nhận bảo hành #… (lần thứ … của máy). In 2 liên, giao khách 1 liên" |
| 6 | Bấm "In phiếu tiếp nhận (2 liên, A4)"; hai bên ký, giao khách liên 2 | Mở trang in phiếu gồm liên 1 lưu tại cửa hàng và liên 2 giao khách (thông tin khách, máy, serial, ngày mua, hạn bảo hành, lỗi, tình trạng, loại xử lý, ngày hẹn trả, chỗ ký) |
| 7 | Thủ kho: mở phiếu Gửi hãng đang Đã tiếp nhận, gửi máy tới trung tâm bảo hành hãng (ngoài hệ thống), chọn ngày gửi, bấm "Đã gửi hãng" | Kiểm tra phiếu vẫn Đã tiếp nhận và là loại Gửi hãng; ngày gửi không sau hôm nay, không trước ngày nhận; ghi ngày gửi, phiếu sang Đã gửi hãng; danh sách phiếu đang mở hiện số ngày máy đã ở hãng |
| 8 | Thủ kho: nhận máy về, kiểm tra máy chạy được, chọn ngày nhận về và kết quả "Hãng đã sửa xong", ghi chú; bấm "Đã nhận về" | Kiểm tra phiếu vẫn Đã gửi hãng, ngày nhận không sau hôm nay, không trước ngày gửi; ghi ngày nhận về, kết quả; phiếu sang Đã nhận về; báo "báo nhân viên bán hàng gọi khách tới nhận" |
| 9 | Nhân viên bán hàng: báo khách (ngoài hệ thống); khách tới, thu lại liên phiếu của khách, trả máy, khách ký nhận; ghi kết quả (nếu cần), bấm "Đã trả khách" | Kiểm tra phiếu đã Đã nhận về; ghi ngày trả; tính và lưu hạn bảo hành mới = ngày bán + thời hạn bảo hành + tổng số ngày máy nằm ở hãng qua các lần; phiếu sang Đã trả khách; chuyển chiếc máy Đang bảo hành sang Đã bán, giữ nguyên `ngayBan` |

**Luồng thay thế**
- `2a.` Không tìm thấy chiếc máy hoặc serial trên máy khác chứng từ (theo UC-KB-07): hệ thống báo "Không tìm thấy máy do cửa hàng bán. Hướng dẫn khách tới nơi bán hoặc trung tâm bảo hành của hãng"; use case kết thúc.
- `3a.` Máy hết hạn bảo hành: khi lưu, nếu chưa đánh dấu "Khách đồng ý sửa có phí" thì hệ thống báo "Hết hạn bảo hành từ ngày …. Chỉ nhận sửa có phí theo báo giá của trung tâm bảo hành hãng khi khách đồng ý", không lập phiếu; khách đồng ý thì nhân viên đánh dấu ô đó và lưu lại, phiếu ghi có phí; khách từ chối thì use case kết thúc.
- `3b.` Lần tiếp nhận này là lần bảo hành thứ 3 của chiếc máy: hệ thống cảnh báo "Máy đã bảo hành 2 lần, đây là lần thứ 3: lần này sửa không được thì đổi máy mới hoặc hoàn tiền"; nhân viên báo khách rồi tiếp tục bước 4; thông báo sau khi lưu nhắc lại điều này.
- `3c.` Chiếc máy đã bảo hành từ 3 lần trở lên: hệ thống báo "Máy đã bảo hành … lần mà vẫn lỗi: không gửi hãng nữa, chuyển sang đổi máy mới hoặc hoàn tiền (Xử lý đổi trả)", không lập phiếu; nhân viên chuyển sang UC-DH-06 Xử lý đổi trả, hoàn tiền; use case kết thúc.
- `3d.` Chiếc máy đang có một phiếu bảo hành chưa trả khách: báo "Máy đang bảo hành theo phiếu #…, không tạo phiếu mới" và mở phiếu đó.
- `4a.` Ô bắt buộc để trống, số điện thoại sai, ngày hẹn trước hôm nay hoặc máy không còn Đã bán: báo lỗi, giữ dữ liệu đã nhập, không lập phiếu.
- `5a.` Lỗi do lắp đặt: phiếu lưu với loại Lỗi do lắp đặt, không vào danh sách gửi hãng (bấm "Đã gửi hãng" thì hệ thống từ chối); nhân viên báo quản lý cửa hàng phân công nhân viên giao hàng – kỹ thuật tới sửa (ngoài hệ thống); sửa xong nhân viên bán hàng ghi kết quả sửa (bắt buộc) ở khối "Ghi kết quả sửa, đóng phiếu" và bấm "Đã trả khách"; hệ thống ghi ngày xong, hạn bảo hành mới, phiếu sang Đã trả khách, máy về Đã bán; use case kết thúc.
- `5b.` Máy âm tủ hoặc cồng kềnh, khách không mang tới được: nhân viên chọn "Bảo hành tại nhà"; phiếu không vào danh sách gửi hãng; nhân viên báo trung tâm bảo hành hãng cử kỹ thuật tới nhà khách (ngoài hệ thống); hãng sửa xong, nhân viên gọi khách xác nhận rồi ghi kết quả (bắt buộc), đóng phiếu như `5a`; use case kết thúc.
- `7a.` Máy ở hãng quá ngày hẹn trả: danh sách phiếu đang mở tô nổi phiếu quá hạn; nhân viên bán hàng gọi báo khách, chọn ngày hẹn mới (không trước hôm nay), bấm "Lưu ngày hẹn mới"; hệ thống lưu ngày hẹn mới và ghi "Hẹn cũ … đổi sang …" vào kết quả của phiếu.
- `8a.` Hãng báo không sửa được: thủ kho chọn kết quả "Hãng không sửa được"; hệ thống ghi nhận máy về, báo "Hãng không sửa được: báo nhân viên bán hàng chuyển sang đổi máy hoặc hoàn tiền (Xử lý đổi trả)"; nhân viên trả máy cho khách theo bước 9 rồi lập yêu cầu đổi trả (UC-DH-06).
- `8b.` Chưa chọn kết quả hãng trả về: báo "Chọn kết quả hãng trả về", không ghi.

**Ngoại lệ**
- Mất kết nối khi lưu phiếu: phiếu bảo hành và trạng thái chiếc máy lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".
- Hai người cùng cập nhật một phiếu: người lưu sau nhận báo "Phiếu #… đã được cập nhật sang … trước đó, không ghi đè".

**Quy tắc nghiệp vụ:** QĐ1 (giao khách văn bản tiếp nhận ghi lỗi, tình trạng, ngày hẹn trả), QĐ2 (cửa hàng không tự sửa, gửi hãng 7–15 ngày), QĐ3 (kỹ thuật cửa hàng chỉ xử lý lỗi lắp đặt), QĐ4 (bảo hành tại nhà cho máy âm tủ, cồng kềnh), QĐ5 (3 lần sửa không được thì đổi mới hoặc hoàn tiền), QĐ6 (thời gian ở hãng không tính vào hạn), QĐ7 (hết hạn chỉ sửa có phí khi khách đồng ý), QĐ8 của BUC-06; QĐ1–QĐ6 của BUC-09 (qua UC-KB-07);
YC-KB-06, YC-KB-07, YC-KB-08; trạng thái chiếc máy theo mục 5 của `lop-va-trang-thai-chung.md` (Đã bán sang Đang bảo hành, Đang bảo hành sang Đã bán, giữ nguyên `ngayBan`).
Trạng thái phiếu bảo hành: Đã tiếp nhận → Đã gửi hãng → Đã nhận về → Đã trả khách; phiếu Lỗi do lắp đặt, Bảo hành tại nhà đi thẳng Đã tiếp nhận → Đã trả khách.

**Ghi chú hiện thực:** máy hãng không sửa được (`8a`) vẫn phải trả khách để đóng phiếu rồi mới lập yêu cầu đổi trả, hệ thống không tự mở UC-DH-06; ngày hẹn cũ chỉ ghi nối vào ô kết quả của phiếu, không có bảng lịch sử hẹn riêng.

![Sơ đồ hoạt động UC-KB-06](so-do/hd-uc-kb-06.png)

## UC-KB-07 Tra cứu bảo hành

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-07 Tra cứu bảo hành (theo số serial hoặc số điện thoại) |
| Gói | G5 |
| Tác nhân chính | Khách vãng lai (khách hàng có tài khoản cũng dùng được); Nhân viên bán hàng khi UC-KB-06 «include» |
| Tác nhân phụ | Không có |
| Mô tả | Người tra nhập số serial in trên tem máy, hoặc số điện thoại người mua (kèm mã đơn nếu muốn), để biết chiếc máy có phải cửa hàng bán không, ngày bán, hạn bảo hành, còn hạn hay không và các lần bảo hành trước |
| Điều kiện trước | Không cần đăng nhập; chiếc máy đã được bán (đã ghi `ngayBan` khi đơn Hoàn thành ở UC-DH-03, UC-DH-05) |
| Điều kiện sau | Không thay đổi dữ liệu; người tra thấy thông tin bảo hành của từng chiếc máy tìm được |
| Màn hình | Trang `khach/bao-hanh.html` của website (link có ở khung chung `layout/khung.html` của mọi trang khách); phía nhân viên dùng trang `quan-tri/g5/bao-hanh.html` (UC-KB-06) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Tra cứu bảo hành" | Hiện hai cách tra: "Theo số serial" (mặc định) và "Theo số điện thoại" (ô số điện thoại người nhận, ô mã đơn không bắt buộc); ghi chú số serial in trên tem dán ở thân máy và trên phiếu bảo hành |
| 2 | Chọn cách tra, nhập số serial (hoặc số điện thoại, mã đơn), bấm "Tra cứu" | Kiểm tra số serial không trống; số điện thoại có 10 chữ số, bắt đầu bằng 0; mã đơn (nếu có) dạng `DH000012` hoặc chỉ số `12` |
| 3 | | Tìm chiếc máy có số serial đó; theo số điện thoại thì tìm mọi chiếc máy đã bán của các đơn có số điện thoại người nhận đó, lọc theo mã đơn nếu có |
| 4 | | Với mỗi chiếc máy: lấy mẫu máy (tên, thương hiệu, model, thời hạn bảo hành theo tháng), mã đơn, ngày bán, các phiếu bảo hành của chiếc máy; tính hạn gốc = ngày bán + thời hạn bảo hành, số ngày máy đã nằm ở trung tâm bảo hành hãng (từ ngày gửi tới ngày nhận về của từng phiếu, máy còn ở hãng thì tính tới hôm nay), hạn bảo hành = hạn gốc + số ngày ở hãng |
| 5 | | Hiện kết quả từng máy: tên, thương hiệu, model, serial, mã đơn, ngày bán, thời hạn, hạn bảo hành (có số ngày ở hãng thì ghi kèm "hạn gốc …, cộng … ngày máy nằm ở hãng bảo hành"), "Còn hạn" hoặc "Hết hạn", trạng thái máy, số lần bảo hành và danh sách các lần (ngày nhận, lỗi khách báo, ngày hẹn trả, tình trạng) |

**Luồng thay thế**
- `2a.` Để trống số serial, số điện thoại sai định dạng hoặc mã đơn sai dạng: báo lỗi ngay dưới ô, giữ dữ liệu đã nhập.
- `3a.` Không tìm thấy máy có số serial đó: báo "Không tìm thấy máy có số serial này. Bạn xem lại tem serial dán trên máy hoặc trên phiếu bảo hành"; người tra có thể đổi sang tra theo số điện thoại.
- `3b.` Không có máy đã bán nào theo số điện thoại (và mã đơn): báo "Không tìm thấy máy đã bán theo số điện thoại …".
- `3c.` Serial có trong hệ thống nhưng máy chưa bán (Trong kho, Đã xuất): báo "Máy có số serial này chưa bán ra nên chưa có thông tin bảo hành".
- `4a.` Chiếc máy đã trả lại cửa hàng (trạng thái Trả về kho, Lỗi chờ gửi hãng hoặc đã nhập lại kho sau đổi trả): kết quả ghi "Máy đã trả lại cửa hàng (đổi trả), không còn bảo hành", không tính còn hạn.
- `5a.` Nhân viên bán hàng tra trong UC-KB-06: tra thêm được theo mã đơn và theo số điện thoại tài khoản khách; kết quả kèm số lần đã bảo hành, phiếu đang mở, cảnh báo lần thứ 3 và nút "Lập phiếu tiếp nhận"; tiếp tục bước 3 của UC-KB-06.

**Ngoại lệ**
- Mất kết nối: báo "Chưa tra được, thử lại"; không có dữ liệu nào bị thay đổi.

**Quy tắc nghiệp vụ:** QĐ1 (hạn bảo hành tính từ ngày bán cộng thời hạn bảo hành), QĐ2 (thời gian máy nằm ở trung tâm bảo hành không tính vào hạn), QĐ4 (số serial trên máy khớp chứng từ bán), QĐ5 (chỉ máy do cửa hàng bán), QĐ6 (tra theo số serial, số điện thoại người mua hoặc mã đơn) của BUC-09; YC-KB-06.

**Ghi chú hiện thực:** phía khách chỉ tra theo số điện thoại người nhận trên đơn, mã đơn chỉ dùng để lọc thêm, không tra riêng theo mã đơn được; tra riêng theo mã đơn và theo số điện thoại tài khoản chỉ có ở phía nhân viên (`5a`).

![Sơ đồ hoạt động UC-KB-07](so-do/hd-uc-kb-07.png)

## UC-KB-08 Nhận lại máy về kho

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-KB-08 Nhận lại máy về kho (giao không thành công, đổi trả) |
| Gói | G5 |
| Tác nhân chính | Thủ kho |
| Tác nhân phụ | Không có |
| Mô tả | Thủ kho nhận lại chiếc máy của đơn giao không thành công (nhân viên giao hàng – kỹ thuật chở về) hoặc chiếc máy khách trả theo yêu cầu đổi trả đã duyệt, đối chiếu serial, kiểm tra và ghi tình trạng máy; máy còn tốt quay về Trong kho để bán lại, máy lỗi chuyển sang Lỗi chờ gửi hãng; thủ kho ghi gửi máy lỗi tới trung tâm bảo hành hãng hoặc đổi với nhà cung cấp và ghi kết quả khi máy về (sửa xong, đổi máy mới, không sửa được) |
| Điều kiện trước | Đã đăng nhập với vai Thủ kho; chiếc máy ở trạng thái Đã xuất thuộc đơn Giao không thành công (UC-DH-03), ở trạng thái Trả về kho do yêu cầu đổi trả đã duyệt (UC-DH-06), hoặc ở trạng thái Lỗi chờ gửi hãng (gửi đi) |
| Điều kiện sau | Máy giao không thành công: chuyển Đã xuất sang Trong kho, bỏ gắn với đơn, xoá ngày bán. Máy trả về còn tốt: chuyển Trả về kho sang Trong kho, bỏ gắn với đơn cũ. Máy trả về lỗi: chuyển Trả về kho sang Lỗi chờ gửi hãng. Đơn liên quan có thêm một dòng `LichSuTrangThaiDon` ghi người nhận, thời điểm, serial và tình trạng máy. Gửi máy lỗi: có một `PhieuGuiMayLoi` (nơi nhận là trung tâm bảo hành hãng hoặc một nhà cung cấp, ngày gửi, người gửi, ghi chú, trạng thái Đang ở hãng), máy chuyển Lỗi chờ gửi hãng sang Đang gửi hãng. Nhận về: phiếu gửi sang Đã nhận về, ghi ngày nhận, người nhận, kết quả; máy về Trong kho (sửa xong), hoặc máy cũ sang Đã trả nhà cung cấp và có một `SanPhamSerial` mới Trong kho (đổi máy mới), hoặc máy quay lại Lỗi chờ gửi hãng (không sửa được). Số tồn của mẫu máy cập nhật theo trạng thái serial |
| Màn hình | Trang `quan-tri/g5/nhan-lai.html` của website |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Nhận lại máy về kho" | Hiện năm danh sách: "Máy của đơn giao không thành công" (serial, mẫu máy, đơn, phiếu xuất), "Máy trả về kho từ đổi trả" (serial, mẫu máy, đơn gốc, yêu cầu đổi trả), "Máy lỗi chờ gửi hãng hoặc đổi với nhà cung cấp" (kèm nhà cung cấp đang hợp tác của mẫu và các lần gửi trước), "Máy đang ở hãng hoặc nhà cung cấp" và "Máy gửi hãng đã nhận về gần đây" |
| 2 | Nhận máy từ nhân viên giao hàng – kỹ thuật hoặc khách; đọc serial trên tem máy, đối chiếu với dòng trong danh sách; kiểm tra hộp, seal, bật thử máy | |
| 3 | Ghi tình trạng máy khi nhận (nguyên seal, hộp móp, trầy, không lên nguồn…); với máy trả về từ đổi trả chọn kết quả kiểm tra "Còn tốt, bán lại được" hoặc "Máy lỗi"; bấm "Nhận về kho" | Kiểm tra serial có trong một trong hai danh sách chờ; tình trạng không trống, không quá 150 ký tự; máy trả về phải có kết quả kiểm tra |
| 4 | | Máy giao không thành công: chuyển Đã xuất sang Trong kho, bỏ gắn đơn, xoá ngày bán. Máy trả về: còn tốt thì chuyển sang Trong kho và bỏ gắn đơn cũ; lỗi thì chuyển sang Lỗi chờ gửi hãng |
| 5 | | Thêm dòng lịch sử vào đơn liên quan "Kho nhận lại máy … (trạng thái mới), tình trạng: …", ghi người nhận và thời điểm; báo "Đã nhận máy … về kho"; máy ra khỏi danh sách chờ |

**Luồng thay thế**
- `1a.` Không có máy nào chờ nhận lại: mỗi danh sách trống hiện "Không có máy nào chờ nhận lại" (hoặc "chờ kiểm tra").
- `2a.` Serial trên máy mang về khác với serial đã xuất cho đơn: thủ kho không nhận, báo quản lý cửa hàng kiểm tra lại với nhân viên giao hàng – kỹ thuật; use case kết thúc với chiếc máy đó.
- `3a.` Serial không có trong hệ thống: báo "Không tìm thấy máy có serial …", không nhận.
- `3b.` Serial có nhưng máy không ở trạng thái chờ nhận lại (ví dụ đang Trong kho, Đã bán) hoặc máy Đã xuất không thuộc đơn giao không thành công nào: báo "Máy … đang …, không phải máy chờ nhận lại", không nhận.
- `3c.` Chưa ghi tình trạng máy: báo "Phải ghi tình trạng máy khi nhận lại về kho".
- `3d.` Máy trả về chưa chọn kết quả kiểm tra: báo "Chọn kết quả kiểm tra: máy còn tốt hay máy lỗi".
- `4a.` Máy giao không thành công nhưng hộp móp, còn dùng tốt: thủ kho vẫn nhận về Trong kho, ghi "hộp móp" vào tình trạng để quản lý cửa hàng quyết định bán giảm giá (`MP2 C6`).
- `4b.` Gửi máy lỗi đi: với máy trong danh sách "Máy lỗi chờ gửi hãng…", thủ kho gửi máy (ngoài hệ thống, cửa hàng giả định gửi 7–15 ngày, `MP2 E4`), chọn nơi gửi là "Trung tâm bảo hành hãng" hoặc một nhà cung cấp đang hợp tác đã gắn với mẫu máy (đổi máy với nhà cung cấp), ghi chú (lỗi, số phiếu gửi của hãng), bấm "Ghi đã gửi"; hệ thống khoá chiếc máy, kiểm máy đang Lỗi chờ gửi hãng, nhà cung cấp (nếu chọn) có gắn với mẫu máy đó, ghi chú không quá 255 ký tự; tạo `PhieuGuiMayLoi` trạng thái Đang ở hãng, ghi nơi nhận, ngày gửi, người gửi; máy chuyển sang Đang gửi hãng, hiện trong danh sách "Máy đang ở hãng hoặc nhà cung cấp".
- `4c.` Nhận máy gửi đi về: ở danh sách "Máy đang ở hãng hoặc nhà cung cấp", thủ kho chọn kết quả, ghi chú (không quá 200 ký tự), bấm "Ghi nhận về"; hệ thống khoá phiếu gửi, kiểm phiếu vẫn Đang ở hãng, rồi theo kết quả: "Đã sửa xong" thì máy về Trong kho (bỏ gắn đơn, xoá ngày bán); "Đổi máy mới" thì thủ kho nhập serial máy mới (đúng định dạng, chưa có trong hệ thống), hệ thống tạo chiếc máy mới cùng mẫu, cùng dòng phiếu nhập gốc ở Trong kho, máy cũ chuyển sang Đã trả nhà cung cấp, phiếu gửi ghi serial máy mới; "Không sửa được" thì máy quay lại Lỗi chờ gửi hãng để gửi lại hoặc đổi với nhà cung cấp (`4b`). Phiếu gửi sang Đã nhận về, ghi ngày nhận, người nhận, kết quả; báo kết quả.
- `4d.` Đổi máy mới mà chưa nhập serial máy mới, serial sai định dạng hoặc đã có trong hệ thống: báo "Nhập serial của máy mới đổi về" (hoặc "Serial … đã tồn tại trong hệ thống"), không ghi.
- `4e.` Chọn nhà cung cấp không gắn với mẫu máy: báo "Nhà cung cấp … không cung cấp mẫu …, không đổi máy với nhà cung cấp này được", không ghi gửi.

**Ngoại lệ**
- Mất kết nối khi lưu: trạng thái chiếc máy và dòng lịch sử đơn (hoặc phiếu gửi máy lỗi) lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".
- Hai thủ kho cùng nhận một máy: chiếc máy bị khoá khi ghi, người lưu sau nhận báo như `3b` vì máy đã đổi trạng thái; hai người cùng ghi nhận một phiếu gửi thì người sau nhận báo "Phiếu gửi máy #… đã được ghi nhận về trước đó, không ghi đè".

**Quy tắc nghiệp vụ:** máy trả về còn nguyên seal thì nhập lại kho bán tiếp, hộp móp thì bán giảm giá, máy chưa lắp thì thủ kho kiểm tình trạng và đối chiếu serial rồi nhập lại kho (`MP1 C6`, `MP2 C6`, `MP3 C6`); máy lỗi do hãng gửi trung tâm bảo hành hãng (QĐ2 của BUC-06) hoặc đổi với nhà cung cấp đã cung cấp mẫu đó (QĐ2 của BUC-05); YC-KB-09; trạng thái chiếc máy theo mục 5 của `lop-va-trang-thai-chung.md` (Đã xuất sang Trong kho, Trả về kho sang Trong kho, Trả về kho sang Lỗi chờ gửi hãng, Lỗi chờ gửi hãng sang Đang gửi hãng, Đang gửi hãng sang Trong kho, Lỗi chờ gửi hãng hoặc Đã trả nhà cung cấp).

**Ghi chú hiện thực:** website ghi tình trạng máy vào ghi chú của `LichSuTrangThaiDon` (trạng thái đơn giữ nguyên), không có phiếu nhập lại riêng; bước đối chiếu serial khác (`2a`) làm ngoài hệ thống vì thủ kho chọn đúng serial trên danh sách; máy mới đổi về dùng lại dòng phiếu nhập của máy cũ chứ không lập phiếu nhập mới.

![Sơ đồ hoạt động UC-KB-08](so-do/hd-uc-kb-08.png)

## Sơ đồ use case phân hệ G5

![Sơ đồ use case phân hệ Kho, nhà cung cấp, bảo hành](so-do/uc-phan-he-g5.png)
