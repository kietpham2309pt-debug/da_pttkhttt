# Đặc tả use case hệ thống · G4 Xử lý đơn, giao hàng, lắp đặt, đổi trả

Bản 0.2 (30/11/2026; bản 0.1 ngày 14/10/2026) · G4 · việc t102, t103 · làm theo khuôn mục 2 của [`../chung/mau-dac-ta.md`](../chung/mau-dac-ta.md)

Tên, mã use case theo [`../chung/danh-muc-use-case.md`](../chung/danh-muc-use-case.md); trạng thái đơn và trạng thái chiếc máy theo mục 4, 5 của [`../chung/lop-va-trang-thai-chung.md`](../chung/lop-va-trang-thai-chung.md).
Quy tắc `QĐx` dẫn lại từ [`dac-ta-nghiep-vu.md`](dac-ta-nghiep-vu.md); mã `YC-…` từ mục 3 của [`../chung/hien-trang-va-yeu-cau.md`](../chung/hien-trang-va-yeu-cau.md).

## Sơ đồ use case phân hệ G4

![Sơ đồ use case phân hệ G4](so-do/uc-phan-he-g4.png)

Tám use case UC-DH-01 đến UC-DH-08. So với danh mục chung có hai chỗ đổi, theo quyết định ngày 14/10/2026:
**Kế toán** là tác nhân mới kế thừa Nhân viên, làm tác nhân của UC-DH-04 Xác nhận tiền thu khi giao (thay Quản lý cửa hàng),
và tham gia UC-DH-06 ở bước ghi đã hoàn tiền (vì trong use case nghiệp vụ Đổi trả hàng, kế toán là người hoàn tiền).
Đợt hoàn thiện ngày 30/11/2026 thêm hai use case của Quản lý cửa hàng: UC-DH-07 Quản lý phí giao theo khu vực (bảng phí mà UC-MH-04 Đặt hàng dùng để tính phí giao)
và UC-DH-08 Quản lý bảng giá lắp đặt (bảng giá công lắp, vật tư mà UC-DH-05 dùng để tính phí trên biên bản); Quản lý cửa hàng cũng tham gia UC-DH-04 ở bước xem, xử lý khoản lệch.
Hai use case mới chỉ cung cấp dữ liệu cho use case khác, không chen vào luồng của chúng, nên sơ đồ không vẽ quan hệ include, extend nào.
In hoá đơn, in phiếu giao không thành use case riêng: là luồng thay thế `2a` của UC-DH-01 và `2a` của UC-DH-03.

| Mã | Use case | Tác nhân | Đặc tả |
|---|---|---|---|
| UC-DH-01 | Duyệt, xác nhận đơn hàng | Nhân viên bán hàng | ★ dưới đây |
| UC-DH-02 | Phân công giao hàng, lắp đặt | Quản lý cửa hàng | ✓ dưới đây |
| UC-DH-03 | Cập nhật trạng thái giao hàng | Nhân viên giao hàng – kỹ thuật; Nhân viên bán hàng (đơn gửi đơn vị vận chuyển) | ✓ dưới đây |
| UC-DH-04 | Xác nhận tiền thu khi giao | Kế toán; Quản lý cửa hàng (xem khoản lệch) | ✓ dưới đây |
| UC-DH-05 | Lập biên bản lắp đặt | Nhân viên giao hàng – kỹ thuật | ✓ dưới đây |
| UC-DH-06 | Xử lý đổi trả, hoàn tiền | Nhân viên bán hàng (tiếp nhận, nhận máy), Quản lý cửa hàng (duyệt), Kế toán (hoàn tiền) | ★ dưới đây |
| UC-DH-07 | Quản lý phí giao theo khu vực | Quản lý cửa hàng | ✓ dưới đây |
| UC-DH-08 | Quản lý bảng giá lắp đặt | Quản lý cửa hàng | ✓ dưới đây |

## UC-DH-01 Duyệt, xác nhận đơn hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-01 Duyệt, xác nhận đơn hàng |
| Gói | G4 |
| Tác nhân chính | Nhân viên bán hàng |
| Tác nhân phụ | Không có |
| Mô tả | Nhân viên bán hàng gọi khách xác nhận đơn vừa đặt rồi chuyển đơn sang Đã xác nhận để xếp lịch và xuất kho, hoặc huỷ đơn kèm lý do; in hoá đơn A4 của đơn khi cần |
| Điều kiện trước | Đã đăng nhập với vai Nhân viên bán hàng; có đơn ở trạng thái Chờ xác nhận (tạo ở UC-MH-04) |
| Điều kiện sau | Đơn ở trạng thái Đã xác nhận, hoặc Đã huỷ kèm lý do; đơn ghi nhân viên duyệt; thêm một dòng `LichSuTrangThaiDon` (người đổi, thời điểm); đơn Đã xác nhận hiện trong danh sách chờ xếp lịch (UC-DH-02) và chờ xuất kho (UC-KB-04); đơn huỷ đã nhận tiền thì có một giao dịch hoàn tiền |
| Màn hình | `giao-dien/quan-tri/don-hang.html` (danh sách đơn lọc theo trạng thái); website: `quan-tri/g4/don-hang.html`, `quan-tri/g4/don-hang-chi-tiet.html`, `quan-tri/g4/hoa-don-in.html` (hoá đơn A4) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang Đơn hàng, chọn lọc "Chờ xác nhận" (có thể tìm theo mã đơn hoặc số điện thoại) | Hiện số đơn theo từng trạng thái và danh sách đơn Chờ xác nhận, đơn mới ở đầu, chia trang 15 đơn; mỗi dòng có mã đơn, ngày giờ đặt, người nhận, số điện thoại, tổng tiền, số phút đã chờ và số lần đã gọi; đơn chờ quá 30 phút được tô nổi |
| 2 | Chọn một đơn | Hiện chi tiết: người nhận, số điện thoại, địa chỉ giao (nội thành hay tỉnh), sản phẩm, số lượng, đơn giá lúc đặt, khuyến mãi, phí giao, phí lắp, cách thanh toán, tiền cọc đã nhận, có cần lắp đặt không; số máy còn trong kho của từng mẫu sau khi trừ số đang giữ cho đơn đã xác nhận khác; lịch sử trạng thái, phiếu giao, phiếu xuất, giao dịch của đơn |
| 3 | Gọi điện cho khách (ngoài hệ thống) xác nhận sản phẩm, địa chỉ, cách thanh toán; ghi ngày giờ khách muốn nhận vào ô ghi chú, sửa địa chỉ, nội thành hay tỉnh nếu khách đổi | Lưu ghi chú và địa chỉ đã sửa (chỉ khi đơn còn Chờ xác nhận hoặc Đã xác nhận) |
| 4 | Bấm "Xác nhận đơn" | Khoá đơn để ghi, đọc lại trạng thái; kiểm tra đơn vẫn ở trạng thái lúc nhân viên mở trang và mỗi mẫu máy trong đơn còn đủ số lượng trong kho |
| 5 | | Chuyển đơn sang Đã xác nhận, ghi nhân viên duyệt, thêm dòng lịch sử trạng thái |
| 6 | | Đưa đơn vào danh sách chờ xếp lịch giao lắp (đơn nội thành) hoặc chờ gửi đơn vị vận chuyển (đơn tỉnh) và danh sách chờ xuất kho; báo "Đã xác nhận đơn #…" |

**Luồng thay thế**
- `1a.` Không có đơn chờ: hiện "Không có đơn chờ xác nhận".
- `1b.` Khách gọi huỷ đơn đã xác nhận nhưng chưa xuất kho: nhân viên lọc "Đã xác nhận", mở đơn, bấm "Huỷ đơn" và làm như `3b`; nút Huỷ chỉ hiện khi đơn chưa có phiếu xuất. Đơn đã sang Đang giao thì không huỷ ở đây; khách từ chối nhận xử lý ở UC-DH-03.
- `2a.` In hoá đơn: ở trang chi tiết đơn (hoặc từ yêu cầu đổi trả của đơn), nhân viên bấm "In hoá đơn"; hệ thống mở trang A4 gồm thông tin cửa hàng, số hoá đơn, mã đơn, ngày đặt, ngày giao, khách hàng, địa chỉ giao, cách thanh toán, nhân viên bán hàng,
  từng dòng hàng kèm số serial đã xuất (máy đã trả lại cửa hàng ghi rõ "đã trả lại", đơn chưa xuất kho ghi "Chưa xuất kho"), tiền hàng, khuyến mãi, quà tặng, phí giao, phí lắp, tổng cộng, tiền cọc, khách đã trả, đã hoàn, còn phải thu và chỗ ký; nhân viên bấm "In hoá đơn" trên trang để in.
- `3a.` Khách chưa nghe máy: nhân viên bấm "Gọi lại sau"; hệ thống tăng số lần đã gọi (ghi vào ghi chú đơn), giữ đơn ở Chờ xác nhận và hiện số lần gọi trên danh sách; gọi đủ 3 lần thì nhắc có thể huỷ với lý do Không liên lạc được.
- `3b.` Khách báo huỷ, hoặc đã gọi đủ 3 lần mà không liên lạc được: nhân viên bấm "Huỷ đơn", chọn lý do (Khách huỷ, Không liên lạc được, Hết hàng, Khác; lý do Khác bắt buộc ghi chi tiết); hệ thống bắt buộc có lý do, chuyển đơn sang Đã huỷ, thêm dòng lịch sử;
  phiếu giao Đã phân công của đơn chuyển sang Không thành công; mã giảm giá đơn đã dùng được trả lại một lượt; đơn đã nhận tiền (cọc hoặc trả trước) thì ghi một giao dịch hoàn đủ số đã nhận theo cách khách đã trả, thanh toán sang Đã hoàn tiền, và báo số tiền phải hoàn cho khách (QĐ3 của BUC-03).
- `4a.` Không đủ hàng: hệ thống báo mẫu máy thiếu và số còn; khách đồng ý chờ thì nhân viên ghi ngày dự kiến có hàng vào ghi chú, đơn giữ Chờ xác nhận; khách không chờ thì huỷ như `3b` với lý do Hết hàng.
- `4b.` Đơn đã đổi trạng thái trong lúc nhân viên đang gọi (khách tự huỷ ở UC-MH-07, hệ thống tự huỷ đơn quá hạn thanh toán ở UC-MH-12, hoặc nhân viên khác đã xác nhận): hệ thống báo "Đơn #… đã ở trạng thái …", không ghi đè. Hai nhân viên bấm cùng lúc thì người sau phải chờ khoá đơn và nhận báo này.
- `4c.` Đơn có tổng tiền trên 10 triệu đồng chưa có tiền cọc: trang chi tiết nhắc "Đơn trên 10 triệu: xin cọc 10–20%" kèm số tiền gợi ý; khách chuyển cọc (UC-MH-05) thì đơn hiện số tiền cọc rồi tiếp tục bước 5; khách không cọc thì xử lý theo mức chủ cửa hàng quy định.

**Ngoại lệ**
- Mất kết nối hoặc lỗi máy chủ khi bấm Xác nhận, Huỷ: không đổi trạng thái, không thêm dòng lịch sử; báo "Chưa lưu được, thử lại".
- Phiên đăng nhập hết hạn: chuyển về trang đăng nhập, đơn giữ nguyên trạng thái.

**Quy tắc nghiệp vụ:** QĐ1 (gọi xác nhận trong 30 phút), QĐ3 (huỷ trước khi xuất kho hoàn đủ cọc), QĐ7 (hoá đơn giao cho khách) của BUC-03; đơn trên 10 triệu xin cọc 10–20% (`MP2 C3`);
YC-DH-01; YC-HT-05 (lưu vết ai đổi trạng thái đơn); chuyển trạng thái theo mục 4 của `lop-va-trang-thai-chung.md` (Chờ xác nhận sang Đã xác nhận hoặc Đã huỷ; Đã xác nhận sang Đã huỷ chỉ khi chưa xuất kho).

![Sơ đồ hoạt động UC-DH-01](so-do/hd-uc-dh-01.png)

## UC-DH-02 Phân công giao hàng, lắp đặt

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-02 Phân công giao hàng, lắp đặt |
| Gói | G4 |
| Tác nhân chính | Quản lý cửa hàng |
| Tác nhân phụ | Nhân viên giao hàng – kỹ thuật (nhận việc được phân công trong lịch của mình) |
| Mô tả | Quản lý cửa hàng xếp ngày, khung giờ giao (kèm lắp nếu có) cho đơn đã xác nhận và phân công nhân viên giao hàng – kỹ thuật phụ trách, có thể thêm một người đi cùng; hệ thống cảnh báo khi người được chọn trùng giờ; đổi lịch phải ghi lý do và được lưu lại |
| Điều kiện trước | Đã đăng nhập với vai Quản lý cửa hàng; đơn ở trạng thái Đã xác nhận chưa có phiếu giao còn hiệu lực, hoặc đơn Đang giao mà lần giao trước không thành công (khách hẹn giao lại, máy lỗi khi chạy thử) |
| Điều kiện sau | Phiếu giao hàng của đơn ở trạng thái Đã phân công, có loại việc, ngày, khung giờ hẹn, người phụ trách và người đi cùng (hoặc tên đơn vị vận chuyển, mã vận đơn); trạng thái đơn không đổi; lưu người xếp và lý do nếu lưu khi trùng giờ; đổi lịch thì thêm một dòng `LichSuDoiLich` giữ lịch cũ, người đổi, thời điểm, lý do; khách thấy ngày giờ hẹn khi tra đơn (UC-MH-06) |
| Màn hình | `thiet-ke/man-hinh/phan-cong-giao-lap.png`; website: `quan-tri/g4/giao-hang.html` (lịch giao lắp), `quan-tri/g4/phan-cong.html` (xếp, đổi lịch) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Lịch giao lắp" | Hiện danh sách đơn chờ phân công: đơn Đã xác nhận chưa xếp lịch và đơn Đang giao cần xếp lại (nhãn "Giao lại"), mỗi đơn có mã, địa chỉ, nội thành hay tỉnh, ghi chú ngày giờ khách muốn nhận, các máy cần lắp; và lịch theo ngày của từng nhân viên giao hàng – kỹ thuật, lọc được theo ngày và theo người |
| 2 | Chọn một đơn, bấm "Phân công" | Hiện chi tiết đơn, các máy cần lắp, các phiếu giao cũ của đơn; gợi ý cách giao (nhân viên cửa hàng với đơn nội thành, đơn vị vận chuyển với đơn tỉnh) và loại việc (Giao kèm lắp đặt khi khách chọn lắp) |
| 3 | Chọn ngày, giờ bắt đầu, giờ kết thúc, nhân viên giao hàng – kỹ thuật phụ trách, người đi cùng (không bắt buộc), loại việc (Giao hàng, Giao kèm lắp đặt, Khảo sát lắp đặt), bấm "Lưu lịch" | Khoá đơn và các nhân viên được chọn để ghi; kiểm tra đơn còn được phân công, giờ kết thúc sau giờ bắt đầu, ngày giờ sau hiện tại, cách giao đúng QĐ2, loại việc khớp lựa chọn lắp đặt, người đi cùng khác người phụ trách, đơn chưa có phiếu giao khác còn hiệu lực; kiểm tra người phụ trách và người đi cùng đã có việc khác chồng khung giờ trong ngày chưa |
| 4 | | Không trùng: lưu phiếu giao trạng thái Đã phân công với ngày, khung giờ, người phụ trách, người đi cùng; ghi người xếp |
| 5 | | Việc hiện trong lịch của người phụ trách và người đi cùng; đơn hiện ngày giờ hẹn cho nhân viên bán hàng gọi báo khách và cho khách khi tra đơn; báo "Đã lưu lịch phiếu PG… cho đơn DH…" |

**Luồng thay thế**
- `1a.` Chọn một đơn không còn được phân công (đơn Đang giao theo phiếu đã xếp, hoặc đơn ở trạng thái khác Đã xác nhận): hệ thống báo "chỉ phân công giao lắp cho đơn Đã xác nhận" hoặc "chỉ xếp lại khi lần giao trước không thành công; muốn đổi giờ thì dùng Đổi lịch trên phiếu".
- `2a.` Đơn giao tỉnh: quản lý chọn "Gửi đơn vị vận chuyển", nhập tên đơn vị vận chuyển, mã vận đơn (nếu có) và ngày giờ gửi; loại việc chỉ được là Giao hàng, không có người đi cùng; hệ thống không kiểm tra trùng; việc theo dõi giao làm ở UC-DH-03 (Nhân viên bán hàng cập nhật).
  Đơn nội thành mà chọn gửi vận chuyển, hoặc đơn tỉnh mà chọn nhân viên cửa hàng: báo lỗi theo QĐ2, không lưu.
- `2b.` Đơn có máy âm tủ mà khách chưa có số đo tủ, khoét đá: quản lý xếp một buổi loại Khảo sát lắp đặt trước buổi giao lắp, làm như bước 3–5; phiếu khảo sát không tính là phiếu giao của đơn, kết quả khảo sát ghi ở UC-DH-03 `1b`; sau đó quản lý xếp buổi Giao kèm lắp đặt.
- `3a.` Trùng khung giờ (người phụ trách hoặc người đi cùng): hệ thống cảnh báo "Nhân viên … đã có đơn #… lúc …, địa chỉ …", gợi ý những người khác còn trống cùng khung giờ và khung giờ trống gần nhất của người phụ trách (trong giờ mở cửa 8:00–20:00);
  quản lý chọn lại (quay lại bước 3), hoặc vẫn lưu khi nhập lý do (ví dụ hai đơn cùng một toà nhà), hệ thống lưu lý do trên phiếu để xem lại.
- `3b.` Ngày giờ chọn đã qua: báo "Chọn ngày giờ sau thời điểm hiện tại", không lưu.
- `5a.` Đổi lịch đã xếp (khách xin đổi giờ, hoặc nhân viên giao hàng – kỹ thuật báo chỗ lắp chưa sẵn sàng): quản lý mở phiếu Đã phân công, bấm "Đổi lịch", sửa ngày, khung giờ, người phụ trách, người đi cùng hoặc loại việc và bắt buộc nhập lý do đổi lịch;
  hệ thống kiểm tra như bước 3, báo "Lịch mới giống lịch cũ" nếu không có gì thay đổi; lưu một dòng lịch sử đổi lịch (ngày giờ, người phụ trách, người đi cùng, đơn vị vận chuyển cũ, người đổi, thời điểm, lý do) rồi ghi lịch mới lên phiếu; lịch sử hiện trên trang đổi lịch và trang phiếu giao. Phiếu đã Đã giao, Đã khảo sát hoặc Không thành công thì không đổi lịch được.

**Ngoại lệ**
- Hai lần lưu gần như cùng lúc cho cùng một đơn hoặc cùng một người: hệ thống khoá đơn, phiếu và nhân viên theo một thứ tự cố định trước khi kiểm trùng, lần lưu sau chờ lần trước xong rồi nhận cảnh báo trùng như `3a` hoặc báo đơn đã có phiếu giao.
- Mất kết nối khi lưu: không lưu lịch, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ2 (nội thành tự giao kèm lắp, tỉnh gửi đơn vị vận chuyển), QĐ4 (mỗi người một đơn trong một khung giờ, độ dài khung giờ theo mức chủ cửa hàng quy định) của BUC-03;
QĐ6 của BUC-08 (khảo sát trước khi lắp máy âm); YC-DH-02 (giải quyết vấn đề 3 ở `hien-trang-to-chuc.md`); YC-HT-05 (lưu ai đổi lịch, lúc nào, vì sao).

![Sơ đồ hoạt động UC-DH-02](so-do/hd-uc-dh-02.png)

## UC-DH-03 Cập nhật trạng thái giao hàng

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-03 Cập nhật trạng thái giao hàng |
| Gói | G4 |
| Tác nhân chính | Nhân viên giao hàng – kỹ thuật (đơn cửa hàng tự giao); Nhân viên bán hàng (đơn gửi đơn vị vận chuyển) |
| Tác nhân phụ | Không có |
| Mô tả | Người phụ trách phiếu giao ghi kết quả: đã giao kèm số tiền thu khi giao, giao không thành công kèm lý do, hoặc kết quả buổi khảo sát lắp đặt; hệ thống chuyển trạng thái phiếu, đơn và chiếc máy tương ứng; phiếu giao in được hai liên để khách ký |
| Điều kiện trước | Đã đăng nhập với vai tương ứng; đơn có phiếu giao Đã phân công (UC-DH-02); với nút "Đã giao": đơn ở trạng thái Đang giao (thủ kho đã lập phiếu xuất ở UC-KB-04) |
| Điều kiện sau | Đã giao: phiếu giao sang Đã giao, ghi tiền thu khi giao; có tiền thu thì thêm một `GiaoDichThanhToan`; các chiếc máy Đã xuất của đơn chuyển sang Đã bán, ghi `ngayBan`; đơn sang Hoàn thành, có số hoá đơn, thêm dòng `LichSuTrangThaiDon`. Không thành công: phiếu giao sang Không thành công kèm lý do; đơn sang Giao không thành công (máy chờ thủ kho nhận lại ở UC-KB-08), hoặc giữ Đang giao nếu khách chỉ hẹn giao lại. Khảo sát: phiếu sang Đã khảo sát, ghi kết quả khảo sát và chỗ lắp đã sẵn sàng hay chưa, đơn không đổi |
| Màn hình | Chưa có trong `giao-dien/`; website: `quan-tri/g4/giao-hang.html` (việc của tôi), `quan-tri/g4/phieu-giao.html` (chi tiết phiếu), `quan-tri/g4/phieu-giao-in.html` (phiếu giao in 2 liên) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở danh sách việc giao của mình (nhân viên bán hàng: danh sách đơn gửi vận chuyển đang chờ) | Hiện các phiếu giao Đã phân công của người đăng nhập (kể cả việc mình là người đi cùng), xếp theo ngày, giờ hẹn; bên dưới là việc đã xong trong 7 ngày qua |
| 2 | Chọn một phiếu | Hiện lịch hẹn, người đi cùng, lịch sử đổi lịch, thông tin đơn, các máy và số serial theo phiếu xuất kho, số tiền còn phải thu và số tiền gợi ý thu (cộng phí lắp, vật tư trên biên bản nếu có) |
| 3 | Đối chiếu serial trên máy với phiếu xuất kho, giao máy; khách kiểm hàng và ký phiếu giao | |
| 4 | Đơn có lắp: thực hiện UC-DH-05 Lập biên bản lắp đặt | |
| 5 | Nhập số tiền thu khi giao (đơn vận chuyển: tiền đơn vị vận chuyển thu hộ), bấm "Đã giao" | Khoá đơn và phiếu để ghi; kiểm tra phiếu còn Đã phân công, người bấm là người phụ trách, phiếu không phải buổi khảo sát, đơn đang Đang giao, đơn có lắp thì đã có biên bản khách ký, máy đổi của yêu cầu "máy lỗi khi chạy thử" (nếu có) đã được thủ kho xuất, số tiền không âm |
| 6 | | Ghi tiền thu lên phiếu, phiếu sang Đã giao; tiền thu lớn hơn 0 thì lưu một giao dịch thanh toán; thu đủ thì `trangThaiThanhToan` sang Đã thanh toán; yêu cầu "máy lỗi khi chạy thử" của đơn sang Hoàn tất |
| 7 | | Chuyển các chiếc máy Đã xuất của đơn sang Đã bán, ghi ngày bán; cấp số hoá đơn; chuyển đơn sang Hoàn thành, thêm dòng lịch sử; báo "Đã ghi giao xong đơn #…, n máy chuyển sang Đã bán" |

**Luồng thay thế**
- `1a.` Không có việc nào: hiện danh sách rỗng.
- `1b.` Phiếu là buổi Khảo sát lắp đặt: người phụ trách khảo sát tủ, khoét đá, điện, nước, chọn "chỗ lắp đã sẵn sàng" hoặc "chưa sẵn sàng", nhập kết quả khảo sát (bắt buộc), bấm "Ghi kết quả khảo sát"; hệ thống lưu kết quả, chuyển phiếu sang Đã khảo sát, đơn không đổi;
  báo quản lý xếp buổi giao kèm lắp (sẵn sàng) hoặc hẹn lại khi công trình xong (chưa sẵn sàng). Không khảo sát được thì bấm "Không thành công" kèm lý do, phiếu sang Không thành công, quản lý xếp lại. Nút "Đã giao" không dùng cho phiếu khảo sát.
- `2a.` In phiếu giao: ở trang phiếu (hoặc từ chi tiết đơn), người dùng bấm "In phiếu giao"; hệ thống mở phiếu giao hàng A4 hai liên (liên 1 cửa hàng lưu, liên 2 giao khách) gồm thông tin cửa hàng, số phiếu, mã đơn, loại việc, người nhận, địa chỉ, ngày giờ hẹn, người giao (kèm người đi cùng hoặc đơn vị vận chuyển), ghi chú đơn,
  từng dòng hàng kèm số serial để đối chiếu và có lắp hay không, tổng giá trị đơn, số tiền thu khi giao, chỗ ký của khách và người giao. Buổi khảo sát không in phiếu giao.
- `2b.` Người đăng nhập là người đi cùng: trang phiếu hiện "Bạn đi cùng … trong việc này"; chỉ người phụ trách ghi biên bản và kết quả giao.
- `3a.` Khách từ chối nhận: người phụ trách nhập lý do, bấm "Không thành công"; hệ thống bắt buộc có lý do, chuyển phiếu sang Không thành công, chuyển đơn sang Giao không thành công, thêm dòng lịch sử; máy đưa vào danh sách chờ thủ kho nhận lại (UC-KB-08); tiền cọc xử lý theo QĐ3 của BUC-03.
- `3b.` Khách chỉ hẹn giao lại: người phụ trách đánh dấu "chỉ hẹn giao lại" rồi bấm "Không thành công"; hệ thống ghi lý do vào phiếu và ghi chú đơn, đơn giữ Đang giao và quay về danh sách chờ phân công với nhãn "Giao lại" (UC-DH-02). Đơn chưa xuất kho (còn Đã xác nhận) mà báo không thành công thì cũng chỉ ghi chú đơn, đơn giữ trạng thái.
- `5a.` Thủ kho chưa xuất kho (đơn chưa Đang giao): báo "thủ kho chưa xuất kho nên chưa báo đã giao được", không đổi gì.
- `5b.` Đơn có lắp mà chưa có biên bản khách ký: báo "lập biên bản lắp đặt và có chữ ký khách trước khi báo hoàn thành".
- `5c.` Phiếu phân công cho người khác, hoặc đã được cập nhật: báo "chỉ người đó cập nhật được" hoặc "phiếu đã …, không cập nhật lại được".
- `5d.` Đơn có yêu cầu "máy lỗi khi chạy thử" (UC-DH-05 `4a`) mà thủ kho chưa xuất máy đổi: báo "Thủ kho chưa xuất máy đổi cho yêu cầu #…, chưa báo đã giao được".
- `6a.` Tiền thu ít hơn số còn phải thu: vẫn ghi đã giao, báo số còn thiếu, `trangThaiThanhToan` giữ nguyên (hoá đơn vẫn giao cho khách theo QĐ7).

**Ngoại lệ**
- Mất kết nối hoặc lỗi máy chủ khi lưu: phiếu, đơn, chiếc máy và giao dịch lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ2 (đơn tỉnh gửi đơn vị vận chuyển), QĐ3 (huỷ hoặc không nhận sau khi xuất kho), QĐ5 (đối chiếu serial), QĐ6 (phiếu giao 2 liên, khách giữ một liên), QĐ7 (hoá đơn giao lúc giao máy kể cả khi khách chưa trả) của BUC-03; QĐ6 của BUC-08 (khảo sát trước khi lắp máy âm);
YC-DH-04; YC-HT-05; trạng thái đơn theo mục 4 (Đang giao sang Hoàn thành hoặc Giao không thành công), trạng thái chiếc máy theo mục 5 (Đã xuất sang Đã bán, ghi `ngayBan`) của `lop-va-trang-thai-chung.md`.

**Ghi chú hiện thực:** website không có bước riêng cho khách ký phiếu giao trên hệ thống (khách ký trên phiếu giao in 2 liên).

![Sơ đồ hoạt động UC-DH-03](so-do/hd-uc-dh-03.png)

## UC-DH-04 Xác nhận tiền thu khi giao

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-04 Xác nhận tiền thu khi giao |
| Gói | G4 |
| Tác nhân chính | Kế toán |
| Tác nhân phụ | Quản lý cửa hàng (xem và ghi đã xử lý khoản lệch); nhân viên giao hàng – kỹ thuật nộp tiền ngoài hệ thống |
| Mô tả | Kế toán nhận tiền thu khi giao do nhân viên giao hàng – kỹ thuật nộp (hoặc tiền đơn vị vận chuyển đối soát), đối chiếu với các phiếu giao đã ghi và xác nhận đã nhận; số nộp lệch thì hệ thống ghi một khoản lệch để quản lý cửa hàng xem và xử lý |
| Điều kiện trước | Đã đăng nhập với vai Kế toán; có phiếu giao Đã giao có tiền thu khi giao lớn hơn 0 chưa được xác nhận (UC-DH-03) |
| Điều kiện sau | Các phiếu được chọn ghi kế toán xác nhận và thời điểm xác nhận; phiếu đã xác nhận không xác nhận lại được; nếu lệch: có một `KhoanLechTienThu` (tổng phải thu, số tiền thực nhận, số lệch, ghi chú, kế toán, thời điểm) gắn với các phiếu đó, chờ quản lý cửa hàng xem; quản lý xem xong thì khoản lệch ghi người xem, thời điểm, cách xử lý |
| Màn hình | Chưa có trong `giao-dien/`; website: `quan-tri/g4/tien-thu.html`, `quan-tri/g4/khoan-lech.html` |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang "Tiền thu khi giao" | Hiện các phiếu Đã giao có tiền thu chưa xác nhận, gom theo ngày giao và người nộp (nhân viên hoặc đơn vị vận chuyển), mỗi nhóm có tổng tiền; bên dưới là các phiếu đã xác nhận trong 7 ngày qua (kèm mã khoản lệch nếu có) |
| 2 | Nhận tiền và liên phiếu giao có chữ ký khách từ người nộp (ngoài hệ thống), đếm tiền | |
| 3 | Chọn các phiếu của nhóm, nhập số tiền thực nhận, bấm "Xác nhận đã nhận" | Khoá các phiếu được chọn để ghi; kiểm tra mỗi phiếu chưa được ai xác nhận, ở Đã giao và có tiền thu; cộng tổng tiền thu của các phiếu |
| 4 | | So số tiền thực nhận với tổng: khớp thì ghi kế toán xác nhận và thời điểm lên từng phiếu |
| 5 | | Báo "Đã xác nhận nhận đủ … của n phiếu giao" |

**Luồng thay thế**
- `1a.` Không có phiếu chờ xác nhận: hiện danh sách rỗng.
- `3a.` Chưa chọn phiếu nào: báo "Chọn ít nhất một phiếu giao để xác nhận".
- `3b.` Một phiếu đã được kế toán khác xác nhận: báo "Phiếu PG… đã được … xác nhận lúc …, không ghi đè", không lưu gì.
- `4a.` Số tiền nộp lệch tổng mà chưa có ghi chú: báo số lệch thừa hoặc thiếu, bắt buộc ghi chú khoản lệch; kế toán đối chiếu lại từng phiếu với người nộp, ghi chú rồi bấm lại (quay lại bước 3).
- `4b.` Lệch có ghi chú: hệ thống lưu một khoản lệch tiền thu (tổng phải thu, số thực nhận, số lệch, ghi chú, kế toán, thời điểm), vẫn xác nhận các phiếu và gắn chúng với khoản lệch; báo "Đã xác nhận n phiếu, ghi khoản lệch … (khoản lệch #…). Quản lý cửa hàng thấy khoản lệch trên trang tổng quan".
- `5a.` Quản lý cửa hàng xử lý khoản lệch: trang tổng quan của quản lý hiện ô "Khoản lệch tiền thu chưa xem"; quản lý mở trang "Khoản lệch tiền thu khi giao" (kế toán cũng xem được trang này), xem kế toán nhận, tổng phải thu, số thực nhận, số lệch, ghi chú của kế toán và các phiếu giao liên quan,
  nhập cách xử lý (không bắt buộc), bấm "Đã xem, đã xử lý"; hệ thống ghi quản lý xem, thời điểm, ghi chú; khoản lệch đã có người xem thì báo "đã được … xem lúc …, không ghi đè".

**Ngoại lệ**
- Mất kết nối khi lưu: không phiếu nào được xác nhận, không ghi khoản lệch, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ8 (tiền thu khi giao nộp kế toán trong ngày), QĐ9 (đơn vị vận chuyển đối soát tiền thu hộ sau 3–5 ngày) của BUC-03, dòng thay thế "Xử lý tiền nộp lệch" tại bước 10 của BUC-03 (ghi khoản lệch vào sổ nộp tiền và báo quản lý cửa hàng);
YC-DH-06; YC-HT-05 (lưu ai xác nhận, ai xem khoản lệch, lúc nào).

**Ghi chú hiện thực:** không có thực thể Sổ nộp tiền riêng, phiếu giao đóng vai dòng sổ (kế toán xác nhận, thời điểm), khoản lệch là bảng `KhoanLechTienThu` riêng.

![Sơ đồ hoạt động UC-DH-04](so-do/hd-uc-dh-04.png)

## UC-DH-05 Lập biên bản lắp đặt

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-05 Lập biên bản lắp đặt |
| Gói | G4 |
| Tác nhân chính | Nhân viên giao hàng – kỹ thuật |
| Tác nhân phụ | Không có (khách hàng ký biên bản giấy) |
| Mô tả | Nhân viên giao hàng – kỹ thuật lắp máy tại nhà khách, chạy thử, rồi lập biên bản lắp đặt ghi các máy và serial đã lắp, kết quả chạy thử, tình trạng công trình, công lắp và vật tư theo bảng giá, phát sinh ngoài bảng giá, có xác nhận khách đã ký; hệ thống tự tính phí lắp và phí vật tư. Máy lỗi khi chạy thử thì ghi lỗi để đổi máy và hẹn lắp lại |
| Điều kiện trước | Đã đăng nhập với vai Nhân viên giao hàng – kỹ thuật; là người phụ trách phiếu giao loại Giao kèm lắp đặt (hoặc phiếu Giao hàng của đơn có lắp do cửa hàng tự giao) ở trạng thái Đã phân công; thủ kho đã xuất máy cho đơn; bảng giá lắp đặt có các mục đang dùng (UC-DH-08) |
| Điều kiện sau | Có một `PhieuLapDat` gắn với phiếu giao, ghi kết quả chạy thử, tình trạng công trình, phát sinh, phí phát sinh, phí lắp, phí vật tư, ngày lập, khách đã ký hay chưa; các máy đã lắp (`MayLapDat`); các dòng công lắp, vật tư theo bảng giá kèm số lượng và đơn giá lúc lập (`ChiTietLapDat`); khi khách đã ký thì phiếu giao được phép báo "Đã giao" ở UC-DH-03 |
| Màn hình | Chưa có trong `giao-dien/`; website: khối "Biên bản lắp đặt" và "Máy lỗi khi chạy thử" trên `quan-tri/g4/phieu-giao.html` |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở phiếu giao kèm lắp được phân công | Hiện đơn, các máy đang giao và số serial theo phiếu xuất kho, khung biên bản lắp đặt (trống nếu chưa lập) gồm danh sách máy để đánh dấu, các mục công lắp và vật tư đang dùng của bảng giá (tên, đơn vị, đơn giá) để nhập số lượng; báo đơn có được miễn công lắp không |
| 2 | Khảo sát chỗ lắp (tủ, khoét đá, điện, nước), lắp máy, đấu nối, chạy thử cùng khách (ngoài hệ thống) | |
| 3 | Đánh dấu các máy đã lắp (đối chiếu serial trên máy), nhập kết quả chạy thử, tình trạng công trình, số lượng từng mục công lắp, vật tư đã dùng, phát sinh ngoài bảng giá (việc, vật tư đã báo giá khách) và tiền phát sinh; bấm "Lập biên bản" | Khoá đơn và phiếu; kiểm tra phiếu có việc lắp, không phải đơn gửi vận chuyển, người lập là người phụ trách, kết quả chạy thử không trống, mỗi serial đánh dấu là máy đang giao của đơn và có ít nhất một máy, số lượng từ 0 đến 999, mục chọn có trong bảng giá đang dùng, tiền phát sinh không âm và có ghi rõ phát sinh khi lớn hơn 0 |
| 4 | | Tính phí lắp = tổng tiền các mục công lắp (bằng 0 nếu đơn nội thành có tiền hàng trên 5 triệu), phí vật tư = tổng tiền các mục vật tư + tiền phát sinh; lưu biên bản với ngày lập, các máy đã lắp, các dòng công lắp, vật tư kèm đơn giá lúc lập; báo "Đã lưu biên bản lắp đặt. Khách chưa ký: chưa báo hoàn thành được" |
| 5 | Đưa khách ký biên bản giấy, ký tên người lắp; đánh dấu "Khách đã ký", bấm "Lưu biên bản" | Lưu lại biên bản với khách đã ký; báo "Đã lưu biên bản lắp đặt (khách đã ký)" |
| 6 | | Phiếu giao cho phép báo "Đã giao"; số tiền gợi ý thu cộng thêm phí vật tư và phần phí lắp vượt mức đã tính trên đơn; tiếp tục bước 5 của UC-DH-03 |

**Luồng thay thế**
- `1a.` Thủ kho chưa xuất máy cho đơn: khung biên bản báo "Không có máy đang giao"; bấm lập biên bản thì báo "Thủ kho chưa xuất máy cho đơn, chưa lập biên bản được".
- `2a.` Chỗ lắp chưa sẵn sàng (tủ chưa xong, chưa khoét đá, thiếu điện nước): nhân viên hẹn với khách, bấm "Không thành công" kèm lý do (ghi tình trạng công trình) và đánh dấu "chỉ hẹn giao lại" (UC-DH-03 `3b`); quản lý cửa hàng xếp lại buổi lắp (UC-DH-02).
- `3a.` Bỏ trống kết quả chạy thử, chưa đánh dấu máy, số lượng hoặc tiền âm, có tiền phát sinh mà không ghi phát sinh: báo lỗi tương ứng ("Ghi kết quả chạy thử", "Đánh dấu các máy đã lắp", "… không được âm", "ghi rõ việc, vật tư ngoài bảng giá đã báo giá khách"), không lưu.
- `3b.` Phiếu phân công cho người khác hoặc đã cập nhật xong: báo không cập nhật được, không lưu.
- `4a.` Máy lỗi khi chạy thử, không do lắp đặt: nhân viên chọn chiếc máy lỗi, ghi mô tả lỗi, bấm "Máy lỗi khi chạy thử"; hệ thống kiểm tra đơn đang Đang giao, máy là máy đang giao của đơn và chưa được ghi lỗi; ghi lỗi vào kết quả chạy thử của biên bản (khách chưa ký), chuyển chiếc máy lỗi sang Trả về kho,
  tự tạo một yêu cầu đổi máy (lỗi nhà sản xuất, không cần duyệt, đã nhận máy) để thủ kho xuất máy cùng mẫu (UC-KB-04); phiếu giao sang Không thành công kèm lý do, đơn giữ Đang giao và quay về danh sách chờ phân công để hẹn lắp lại (UC-DH-02).
  Buổi lắp lại lập biên bản với máy mới; khi báo Đã giao (UC-DH-03) máy mới sang Đã bán và yêu cầu đổi máy sang Hoàn tất.
- `5a.` Sửa biên bản trước khi báo đã giao: mở lại phiếu, sửa các ô rồi "Lưu biên bản"; hệ thống ghi đè biên bản của phiếu (mỗi phiếu giao một biên bản), dòng công lắp, vật tư đã có giữ đơn giá lúc lập đầu tiên, mục bỏ số lượng thì xoá khỏi biên bản.

**Ngoại lệ**
- Mất kết nối khi lưu: biên bản không được lưu, báo "Chưa lưu được, thử lại".

**Quy tắc nghiệp vụ:** QĐ1–QĐ7 của BUC-08 (máy âm tủ và máy lọc nước lắp tận nơi, chỉ đơn nội thành, công lắp miễn phí trên 5 triệu, vật tư tính riêng theo bảng giá, ngoài danh mục phải báo giá trước, khảo sát trước khi lắp máy âm, biên bản ghi đủ máy và serial, có chữ ký khách), dòng thay thế "Xử lý máy lỗi khi chạy thử" tại bước 4 của BUC-08;
YC-DH-05.

![Sơ đồ hoạt động UC-DH-05](so-do/hd-uc-dh-05.png)

## UC-DH-06 Xử lý đổi trả, hoàn tiền

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-06 Xử lý đổi trả, hoàn tiền |
| Gói | G4 |
| Tác nhân chính | Nhân viên bán hàng (tiếp nhận yêu cầu, nhận lại máy, giao máy đổi) |
| Tác nhân phụ | Quản lý cửa hàng (duyệt hoặc từ chối); Kế toán (ghi đã hoàn tiền) |
| Mô tả | Nhân viên bán hàng lập yêu cầu đổi trả cho chiếc máy khách mang lại, hệ thống đối chiếu hạn theo serial, quản lý cửa hàng duyệt; nhân viên nhận lại máy, máy về kho; khách được đổi máy mới do thủ kho xuất hoặc được kế toán hoàn tiền theo cách đã trả |
| Điều kiện trước | Người làm từng bước đã đăng nhập với vai tương ứng; đơn ở trạng thái Hoàn thành; chiếc máy khách mang lại ở trạng thái Đã bán |
| Điều kiện sau | Có một `YeuCauDoiTra` ở trạng thái Từ chối, Đã duyệt hoặc Hoàn tất, ghi người tiếp nhận, người duyệt. Khi nhân viên bấm "Đã nhận máy": chiếc máy chuyển Đã bán sang Trả về kho, yêu cầu ghi ngày nhận, người nhận. Trả hàng: kế toán hoàn tiền, yêu cầu ghi số tiền, cách hoàn, ngày hoàn, kế toán hoàn và sang Hoàn tất, có một giao dịch hoàn tiền; khách trả toàn bộ đơn thì đơn sang Đã trả hàng, `trangThaiThanhToan` sang Đã hoàn tiền. Đổi máy: đơn có thêm phiếu xuất máy mới, máy mới sang Đã bán, yêu cầu sang Hoàn tất, đơn giữ Hoàn thành |
| Màn hình | Website: `quan-tri/g4/doi-tra.html` (danh sách chia trang, lọc theo trạng thái), `quan-tri/g4/doi-tra-tao.html`, `quan-tri/g4/doi-tra-chi-tiet.html` |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Nhân viên bán hàng: tìm đơn theo mã đơn, số điện thoại hoặc số serial, bấm "Tạo yêu cầu đổi trả" | Hiện các chiếc máy của đơn: tên, model, serial, ngày bán, số ngày đã qua từ ngày bán, đã lắp hay chưa |
| 2 | Chọn chiếc máy khách mang lại, chọn hình thức (Đổi máy, Trả hàng), loại lý do (Lỗi nhà sản xuất, Không đúng mô tả, Đổi ý), ghi lý do, tình trạng máy (còn seal, đã lắp, bên ngoài), bấm "Gửi duyệt" | Kiểm tra đơn Hoàn thành, serial thuộc đơn này và đang ở trạng thái Đã bán |
| 3 | | Đối chiếu điều kiện: đổi ý thì trong 7 ngày, còn seal, chưa lắp; lỗi nhà sản xuất thì trong 30 ngày; không đúng mô tả thì luôn nhận; hiện "Đủ điều kiện" hoặc điều kiện nào không đạt |
| 4 | | Tạo `YeuCauDoiTra` trạng thái Chờ duyệt, lưu tình trạng máy và phí khấu trừ gợi ý (đổi ý mà trả hàng thì 10 % giá máy); yêu cầu hiện trong danh sách Chờ duyệt và ô "Đổi trả chờ duyệt" trên trang tổng quan |
| 5 | Quản lý cửa hàng: mở yêu cầu chờ duyệt | Hiện yêu cầu, hoá đơn, các lần bảo hành của chiếc máy, kết quả đối chiếu, phí khấu trừ gợi ý |
| 6 | Sửa phí khấu trừ, đổi hình thức nếu cần, bấm "Duyệt" | Khoá đơn và yêu cầu; kiểm tra yêu cầu vẫn Chờ duyệt, máy vẫn Đã bán, phí khấu trừ từ 0 đến giá máy; chuyển yêu cầu sang Đã duyệt, ghi người duyệt, thời điểm, số tiền phải hoàn (trả hàng); chiếc máy giữ Đã bán |
| 7 | Nhân viên bán hàng: nhận lại máy, hoá đơn, phụ kiện từ khách, bấm "Đã nhận máy" | Chuyển chiếc máy sang Trả về kho, ghi ngày nhận, người nhận; đưa vào danh sách chờ thủ kho nhận về kho (UC-KB-08) |
| 8 | Kế toán: mở yêu cầu đã duyệt hình thức Trả hàng đã nhận máy | Hiện số tiền phải hoàn (số khách đã trả cho chiếc máy trừ phí khấu trừ) và cách khách đã trả |
| 9 | Hoàn tiền cho khách theo đúng cách đó (ngoài hệ thống), chọn cách hoàn, nhập mã giao dịch hoặc ghi chú, bấm "Đã hoàn tiền" | Lưu giao dịch hoàn tiền; ghi cách hoàn, ngày hoàn, kế toán hoàn; yêu cầu sang Hoàn tất; khách trả toàn bộ đơn thì chuyển đơn sang Đã trả hàng, `trangThaiThanhToan` sang Đã hoàn tiền, thêm dòng lịch sử trạng thái |

**Luồng thay thế**
- `1a.` Đơn chưa Hoàn thành: báo "Chỉ tạo yêu cầu đổi trả cho đơn Hoàn thành".
- `2a.` Serial không thuộc đơn hoặc không phải máy Đã bán của đơn: báo "Serial không khớp đơn", không tạo yêu cầu.
- `2b.` Chiếc máy đã có một yêu cầu đổi trả Chờ duyệt: báo trùng và mở yêu cầu đang có.
- `3a.` Không đủ điều kiện (quá 7 ngày, mất seal, đã lắp mà không phải lỗi nhà sản xuất, lỗi nhà sản xuất quá 30 ngày): hệ thống ghi rõ điều kiện không đạt, chưa tạo yêu cầu; lỗi nhà sản xuất quá 30 ngày thì gợi ý chuyển sang Tiếp nhận bảo hành (UC-KB-06); khách xin xét ngoại lệ thì nhân viên đánh dấu "Xin ngoại lệ" và gửi lại, yêu cầu được đánh dấu "Ngoại lệ".
- `6a.` Từ chối: quản lý bấm "Từ chối", bắt buộc nhập lý do; yêu cầu sang Từ chối, chiếc máy giữ Đã bán; nhân viên bán hàng báo khách; use case kết thúc.
- `6b.` Yêu cầu đánh dấu Ngoại lệ: quản lý xin ý kiến chủ cửa hàng (ngoài hệ thống), bắt buộc ghi ý kiến của chủ vào yêu cầu rồi Duyệt hoặc Từ chối theo ý chủ.
- `6c.` Lý do Không đúng mô tả: hệ thống không cho Từ chối; quản lý chỉ chọn đổi máy hoặc trả hàng theo ý khách.
- `7a.` Máy của yêu cầu đã được nhận: báo "đã được … nhận lúc …, không ghi lại".
- `8a.` Hình thức Đổi máy: không qua kế toán; yêu cầu đã duyệt tự hiện trong danh sách "chờ xuất máy đổi" của thủ kho, thủ kho lập phiếu xuất chọn serial mới cùng mẫu cho đơn (UC-KB-04); nhân viên bán hàng giao máy mới, bấm "Đã giao máy đổi";
  hệ thống kiểm tra đã nhận máy cũ và đã có phiếu xuất máy đổi, chuyển chiếc máy mới sang Đã bán, ghi ngày bán, yêu cầu sang Hoàn tất, đơn giữ Hoàn thành. Thủ kho chưa xuất thì báo "Thủ kho chưa lập phiếu xuất máy đổi cùng mẫu".
- `8b.` Kế toán bấm "Đã hoàn tiền" khi nhân viên bán hàng chưa nhận lại máy: báo "chưa nhận lại máy của khách, chưa hoàn tiền được".
- `9a.` Khách chỉ trả một phần đơn: đơn giữ Hoàn thành, `trangThaiThanhToan` giữ nguyên; số tiền hoàn ghi trên yêu cầu và giao dịch hoàn tiền (quy tắc chung 4).
- `9b.` Kế toán chọn cách hoàn khác cách khách đã trả: hệ thống không cho lưu, báo "Hoàn tiền theo cách khách đã trả".

**Ngoại lệ**
- Mất kết nối khi lưu: yêu cầu đổi trả, trạng thái chiếc máy và giao dịch lưu cùng một lần; lỗi thì không lưu gì, báo "Chưa lưu được, thử lại".
- Hai người cùng xử lý một yêu cầu: hệ thống khoá đơn rồi yêu cầu, so bước hiện tại với bước lúc người dùng mở trang; người lưu sau nhận báo "Yêu cầu đã được … xử lý lúc …", không ghi đè.

**Quy tắc nghiệp vụ:** QĐ1–QĐ9 của BUC-04 (hạn 7 ngày, 30 ngày; máy đã lắp chỉ đổi khi lỗi hãng; không đúng mô tả bắt buộc nhận lại; ngoại lệ hỏi chủ; phí khấu trừ theo mức chủ quy định; hoàn theo cách khách đã trả; máy lỗi để riêng);
YC-DH-07, YC-DH-08; YC-HT-05; trạng thái chiếc máy theo mục 5 (Đã bán sang Trả về kho khi nhận máy), trạng thái đơn theo mục 4 (Hoàn thành sang Đã trả hàng) của `lop-va-trang-thai-chung.md`.

![Sơ đồ hoạt động UC-DH-06](so-do/hd-uc-dh-06.png)

## UC-DH-07 Quản lý phí giao theo khu vực

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-07 Quản lý phí giao theo khu vực |
| Gói | G4 |
| Tác nhân chính | Quản lý cửa hàng |
| Tác nhân phụ | Không có |
| Mô tả | Quản lý cửa hàng sửa phí giao và ngưỡng miễn phí giao của từng khu vực giao (nội thành và các miền); khách đặt hàng sau đó được tính phí theo mức mới |
| Điều kiện trước | Đã đăng nhập với vai Quản lý cửa hàng; bảng `KhuVucGiao` đã có các khu vực giao (Nội thành TP. Hồ Chí Minh, Các tỉnh miền Nam, Miền Trung – Tây Nguyên, Miền Bắc) |
| Điều kiện sau | Mỗi khu vực có phí giao từ 0 đến 5 triệu đồng và ngưỡng miễn phí (hoặc không miễn phí); UC-MH-04 Đặt hàng tính phí giao theo khu vực của địa chỉ giao, miễn phí khi giá trị đơn sau giảm từ ngưỡng trở lên; đơn đã đặt giữ phí giao lúc đặt |
| Màn hình | Website: `quan-tri/g2/phi-giao.html` (`/quan-tri/khuyen-mai/phi-giao`, mở từ nút "Phí giao hàng" của trang Khuyến mãi) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang Khuyến mãi, bấm "Phí giao hàng" | Hiện bảng các khu vực theo thứ tự: tên khu vực, cách giao (cửa hàng tự giao, lắp đặt hay gửi đơn vị vận chuyển và số ngày), ô phí giao và ô ngưỡng miễn phí đang áp dụng (để trống là không miễn phí) |
| 2 | Sửa phí giao, ngưỡng miễn phí của một hoặc nhiều khu vực, bấm "Lưu bảng phí" | Kiểm tra từng khu vực: phí giao là số từ 0 đến 5.000.000 đồng; ngưỡng miễn phí để trống hoặc là số lớn hơn 0 |
| 3 | | Lưu phí giao, ngưỡng miễn phí của mọi khu vực cùng một lần |
| 4 | | Báo "Đã lưu bảng phí giao hàng. Đơn đặt từ bây giờ tính theo mức mới, đơn đã đặt giữ nguyên phí lúc đặt"; trang đặt hàng (UC-MH-04) hiện phí theo mức mới trước khi khách bấm đặt |

**Luồng thay thế**
- `2a.` Có ô sai (trống, không phải số, âm, quá 5 triệu; ngưỡng miễn phí bằng 0 hoặc âm): hệ thống báo lỗi ngay dưới từng ô sai, giữ lại các số đã nhập, không lưu khu vực nào; quản lý sửa rồi bấm lại (quay lại bước 2).
- `2b.` Quản lý bấm "Quay lại": không lưu gì, về trang Khuyến mãi.

**Ngoại lệ**
- Mất kết nối khi lưu: không khu vực nào được lưu, bảng phí giữ mức cũ.
- Người không phải Quản lý cửa hàng mở trang: hệ thống chặn (trang thuộc mục Khuyến mãi chỉ quản lý cửa hàng vào được).

**Quy tắc nghiệp vụ:** QĐ2 của BUC-03 (nội thành cửa hàng tự giao, đơn tỉnh gửi đơn vị vận chuyển); phí giao hiện cho khách trước khi đặt (UC-MH-04); phí giao của đơn chốt lúc đặt, đổi bảng phí không sửa đơn cũ.

**Ghi chú hiện thực:** khu vực giao cố định trong dữ liệu mẫu, trang không thêm, xoá hay đổi tên khu vực; trang nằm dưới menu Khuyến mãi (mã của G2: `QuanTriPhiGiaoController`, `QuanTriPhiGiaoBUS`).

![Sơ đồ hoạt động UC-DH-07](so-do/hd-uc-dh-07.png)

## UC-DH-08 Quản lý bảng giá lắp đặt

| Mục | Nội dung |
|---|---|
| Mã, tên | UC-DH-08 Quản lý bảng giá lắp đặt |
| Gói | G4 |
| Tác nhân chính | Quản lý cửa hàng |
| Tác nhân phụ | Không có (nhân viên giao hàng – kỹ thuật, nhân viên bán hàng chỉ xem bảng giá) |
| Mô tả | Quản lý cửa hàng thêm, sửa đơn giá và ngừng dùng các mục công lắp, vật tư trong bảng giá lắp đặt; nhân viên giao hàng – kỹ thuật chọn số lượng theo bảng giá khi lập biên bản (UC-DH-05) |
| Điều kiện trước | Đã đăng nhập với vai Quản lý cửa hàng |
| Điều kiện sau | Bảng `BangGiaLapDat` có mục được thêm hoặc sửa (tên, loại công lắp hay vật tư, đơn vị tính, đơn giá, đang dùng hay ngừng dùng); mục đang dùng hiện trên biên bản lắp đặt mới; biên bản đã lập giữ đơn giá lúc lập |
| Màn hình | Website: `quan-tri/g4/bang-gia-lap-dat.html` (`/quan-tri/giao-hang/bang-gia`, mở từ nút "Bảng giá công lắp, vật tư" của trang Lịch giao lắp) |

**Luồng sự kiện chính**

| Bước | Tác nhân | Hệ thống |
|---|---|---|
| 1 | Mở trang Lịch giao lắp, bấm "Bảng giá công lắp, vật tư" | Hiện các mục xếp theo loại (công lắp trước, vật tư sau), mục đang dùng trước: tên mục, loại, đơn vị, đơn giá, trạng thái, nút "Sửa"; nhắc công lắp được miễn với đơn nội thành trên 5 triệu, việc ngoài bảng giá ghi ở ô Phát sinh của biên bản; bên dưới là biểu mẫu thêm mục |
| 2 | Nhập tên mục, chọn loại (Công lắp, Vật tư), đơn vị tính (lần, máy, mét, cái…), đơn giá, đánh dấu "đang dùng", bấm "Thêm mục" | Kiểm tra tên không trống và tối đa 120 ký tự, đơn vị không trống và tối đa 20 ký tự, đã chọn loại, đơn giá không trống, không âm, không quá 100 triệu đồng; tên chưa có trong bảng giá (không phân biệt hoa thường) |
| 3 | | Lưu mục mới; báo "Đã thêm mục …" |

**Luồng thay thế**
- `2a.` Sửa một mục: quản lý bấm "Sửa" ở dòng mục; hệ thống điền mục vào biểu mẫu; quản lý đổi tên, loại, đơn vị, đơn giá rồi bấm "Lưu mục" (hoặc "Huỷ sửa"); hệ thống kiểm tra như bước 2 (tên không trùng mục khác), lưu và báo "Đã lưu mục …". Đơn giá mới chỉ áp dụng cho biên bản lập sau; dòng đã có trên biên bản cũ giữ đơn giá lúc lập.
- `2b.` Ngừng dùng một mục (không còn bán vật tư đó): quản lý sửa mục, bỏ đánh dấu "đang dùng", bấm "Lưu mục"; hệ thống báo "(ngừng dùng, không hiện trên biên bản mới)"; biên bản đã có mục này vẫn hiện mục. Mục ngừng dùng có thể đánh dấu dùng lại. Bảng giá không xoá mục.
- `2c.` Dữ liệu sai (tên trống hoặc trùng, chưa chọn loại, đơn giá trống, âm hoặc quá lớn): báo lỗi ("Đã có mục … trong bảng giá", "Đơn giá không được để trống hoặc âm"…), không lưu, giữ biểu mẫu sửa mở.
- `2d.` Nhân viên giao hàng – kỹ thuật hoặc nhân viên bán hàng mở trang: chỉ xem bảng giá, không có nút Sửa và biểu mẫu thêm; gửi lưu thì hệ thống từ chối "Chỉ quản lý cửa hàng làm việc này".

**Ngoại lệ**
- Mất kết nối khi lưu: mục không được lưu, bảng giá giữ như cũ.

**Quy tắc nghiệp vụ:** QĐ3 (công lắp miễn phí với đơn nội thành trên 5 triệu đồng), QĐ4 (vật tư tính riêng với công lắp theo bảng giá công lắp và vật tư), QĐ5 (việc, vật tư ngoài danh mục phải báo giá trước) của BUC-08; YC-DH-05.

![Sơ đồ hoạt động UC-DH-08](so-do/hd-uc-dh-08.png)
