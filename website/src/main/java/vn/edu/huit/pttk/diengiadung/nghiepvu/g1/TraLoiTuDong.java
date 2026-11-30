package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.text.Normalizer;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import vn.edu.huit.pttk.diengiadung.khodulieu.g12.DonHangTruyVanG12;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiPhienTuVan;

@Component
public class TraLoiTuDong {

    public static final LocalTime MO_CUA = LocalTime.of(8, 0);
    public static final LocalTime DONG_CUA = LocalTime.of(21, 0);
    public static final int SO_LAN_TRA_SAI_TOI_DA = 5;
    private static final String NHAN_VIEN = "nhan-vien";
    private static final Pattern MA_DON = Pattern.compile("(?i)(?:\\bDH\\s*0*(\\d{1,9})\\b|ma\\s*don\\s*(?:so\\s*)?:?\\s*0*(\\d{1,9})\\b)");
    private static final Pattern SO_DIEN_THOAI = Pattern.compile("(?<!\\d)(0\\d{9})(?!\\d)");
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Map<String, List<String>> TU_KHOA = new LinkedHashMap<>();

    static {
        TU_KHOA.put(NHAN_VIEN, List.of("nhan vien", "tu van vien", "nguoi that", "gap nguoi", "tong dai", "tu van truc tiep"));
        TU_KHOA.put("don-hang", List.of("don hang", "tra cuu", "ma don", "don cua", "trang thai don"));
        TU_KHOA.put("giao-hang", List.of("giao", "ship", "van chuyen", "lap dat", "phi lap"));
        TU_KHOA.put("bao-hanh", List.of("bao hanh", "doi tra", "tra hang", "bi loi", "hong", "doi may"));
        TU_KHOA.put("thanh-toan", List.of("thanh toan", "chuyen khoan", "dat coc", "tien coc", "tra truoc", "tra tien"));
        TU_KHOA.put("lien-he", List.of("dia chi", "hotline", "so dien thoai cua hang", "gio mo", "lien he", "o dau"));
        TU_KHOA.put("chao", List.of("xin chao", "chao", "hello", "alo", "shop oi"));
    }

    public record TraLoi(String noiDung, boolean chuyenNhanVien) {
    }

    private final DonHangTruyVanG12 donHangTruyVan;
    private final Map<Long, Integer> traSai = new ConcurrentHashMap<>();

    public TraLoiTuDong(DonHangTruyVanG12 donHangTruyVan) {
        this.donHangTruyVan = donHangTruyVan;
    }

    public String loiChao(String tenKhach) {
        String xung = tenKhach == null || tenKhach.isBlank() ? "" : " " + tenKhach.trim();
        return "Xin chào" + xung + "! Mình là trợ lý tự động của Bep Nè. Bạn có thể hỏi về giao lắp, bảo hành, đổi trả, thanh toán; "
                + "gửi mã đơn kèm số điện thoại đặt hàng (ví dụ: DH000012 0912345678) để tra đơn; hoặc nhắn \"gặp nhân viên\" để được tư vấn trực tiếp.";
    }

    public boolean trongGioLamViec(LocalTime luc) {
        return !luc.isBefore(MO_CUA) && luc.isBefore(DONG_CUA);
    }

    public TraLoi traLoi(Long maPhien, String cauHoi, TrangThaiPhienTuVan trangThai, boolean coNhanVien, KhachHang khach) {
        String gon = cauHoi.replaceAll("(?<=\\d)[\\s.]+(?=\\d)", "");
        Optional<String> traDon = traDon(maPhien, boDau(gon), khach);
        boolean coNguoiTruc = coNhanVien && trongGioLamViec(LocalTime.now());
        if (trangThai == TrangThaiPhienTuVan.CHO_NHAN_VIEN) {
            if (traDon.isPresent() && !coNguoiTruc) {
                return new TraLoi(traDon.get(), false);
            }
            return null;
        }
        if (traDon.isPresent()) {
            return new TraLoi(traDon.get(), false);
        }
        String ma = nhanDien(boDau(gon));
        if (NHAN_VIEN.equals(ma)) {
            if (coNguoiTruc) {
                return new TraLoi("Mình đã chuyển cuộc trò chuyện tới nhân viên bán hàng. Bạn chờ giây lát, nhân viên sẽ trả lời ngay tại khung này.", true);
            }
            return new TraLoi("Hiện chưa có nhân viên trực tuyến (giờ làm việc 8:00 tới 21:00). Mình đã chuyển câu hỏi, nhân viên sẽ trả lời "
                    + "tại khung này khi trực tuyến. Trong lúc chờ, bạn vẫn có thể gửi mã đơn kèm số điện thoại để tra đơn.", true);
        }
        return new TraLoi(traLoiChuDe(ma, khach), false);
    }

    private String traLoiChuDe(String ma, KhachHang khach) {
        if (ma == null) {
            return "Mình chưa hiểu rõ câu hỏi. Bạn có thể hỏi về giao lắp, bảo hành, đổi trả, thanh toán; gửi mã đơn kèm số điện thoại "
                    + "để tra đơn; hoặc nhắn \"gặp nhân viên\" để được nhân viên trả lời trực tiếp.";
        }
        return switch (ma) {
            case "don-hang" -> traLoiDonHang(khach);
            case "giao-hang" -> "Bep Nè giao và lắp đặt tại nhà trong nội thành TP.HCM. Đơn có tiền hàng trên 5 triệu đồng được miễn phí lắp, "
                    + "từ 5 triệu trở xuống thu 250.000 đ. Sau khi đặt, nhân viên gọi xác nhận đơn và hẹn lịch giao với bạn.";
            case "bao-hanh" -> "Máy được đổi trả trong 7 ngày nếu còn nguyên seal, hoặc trong 30 ngày nếu lỗi nhà sản xuất. "
                    + "Tra cứu bảo hành theo số serial hoặc số điện thoại tại trang /bao-hanh.";
            case "thanh-toan" -> "Bạn trả tiền mặt khi nhận hàng hoặc thanh toán trực tuyến qua cổng thanh toán. Đơn có tiền hàng trên "
                    + "10 triệu đồng cần đặt cọc từ 10% đến 20% trước khi giao.";
            case "lien-he" -> "Cửa hàng Bep Nè: 140 Lê Trọng Tấn, phường Tây Thạnh, TP. Hồ Chí Minh. Hotline 0339 999 999, "
                    + "mở cửa 8:00 tới 21:00 cả tuần.";
            default -> "Chào bạn! Bạn cần Bep Nè hỗ trợ gì? Ví dụ: phí lắp đặt, bảo hành, đổi trả, tra đơn hoặc gặp nhân viên tư vấn.";
        };
    }

    private String traLoiDonHang(KhachHang khach) {
        if (khach == null) {
            return "Bạn gửi mã đơn (dạng DH000012) kèm số điện thoại đặt hàng, ví dụ: DH000012 0912345678, mình tra ngay; "
                    + "hoặc tra tại trang /tra-cuu-don.";
        }
        List<DonHang> ds = donHangTruyVan.findTop3ByKhachHang_MaKhachHangOrderByNgayDatDesc(khach.getMaKhachHang());
        if (ds.isEmpty()) {
            return "Tài khoản của bạn chưa có đơn hàng nào. Xem sản phẩm tại /san-pham nhé.";
        }
        StringBuilder sb = new StringBuilder("Các đơn gần đây của bạn:");
        for (DonHang d : ds) {
            sb.append("\n• ").append(moTaDon(d));
        }
        return sb.append("\nXem chi tiết tại /tai-khoan").toString();
    }

    private Optional<String> traDon(Long maPhien, String cauHoi, KhachHang khach) {
        Matcher m = MA_DON.matcher(cauHoi);
        if (!m.find()) {
            return Optional.empty();
        }
        long ma = Long.parseLong(m.group(1) != null ? m.group(1) : m.group(2));
        Matcher s = SO_DIEN_THOAI.matcher(cauHoi);
        String sdt = s.find() ? s.group(1) : null;
        if (traSai.getOrDefault(maPhien, 0) >= SO_LAN_TRA_SAI_TOI_DA) {
            return Optional.of("Bạn đã tra đơn sai nhiều lần trong cuộc trò chuyện này. Vui lòng tra tại trang /tra-cuu-don hoặc nhắn \"gặp nhân viên\".");
        }
        Optional<DonHang> don = donHangTruyVan.findById(ma);
        boolean cuaKhach = don.isPresent() && khach != null && don.get().getKhachHang() != null
                && don.get().getKhachHang().getMaKhachHang().equals(khach.getMaKhachHang());
        if (sdt == null && !cuaKhach) {
            return Optional.of("Bạn gửi kèm số điện thoại đặt hàng của đơn " + String.format("DH%06d", ma)
                    + " để mình tra giúp nhé, ví dụ: " + String.format("DH%06d", ma) + " 0912345678.");
        }
        if (don.isPresent() && (cuaKhach || don.get().getSoDienThoaiNhan().equals(sdt))) {
            traSai.remove(maPhien);
            return Optional.of(moTaDon(don.get()) + ". Xem chi tiết và lịch sử đơn tại trang /tra-cuu-don.");
        }
        traSai.merge(maPhien, 1, Integer::sum);
        return Optional.of("Không tìm thấy đơn khớp với mã đơn và số điện thoại bạn gửi. Bạn kiểm tra lại giúp mình nhé.");
    }

    private static String moTaDon(DonHang d) {
        return String.format("Đơn DH%06d: %s, đặt ngày %s, tổng tiền %s", d.getMaDonHang(), d.getTrangThai().getNhan(),
                d.getNgayDat() == null ? "" : d.getNgayDat().format(NGAY), tien(d.getTongTien()));
    }

    private static String tien(Long so) {
        return so == null ? "0 ₫" : String.format(Locale.ROOT, "%,d", so).replace(',', '.') + " ₫";
    }

    private static String nhanDien(String chuan) {
        for (Map.Entry<String, List<String>> muc : TU_KHOA.entrySet()) {
            for (String tu : muc.getValue()) {
                if ((" " + chuan + " ").contains(" " + tu + " ") || (tu.contains(" ") && chuan.contains(tu))) {
                    return muc.getKey();
                }
            }
        }
        return null;
    }

    public static String boDau(String chuoi) {
        if (chuoi == null) {
            return "";
        }
        String tach = Normalizer.normalize(chuoi.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return tach.replaceAll("\\p{M}", "").replace('đ', 'd').replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }
}
