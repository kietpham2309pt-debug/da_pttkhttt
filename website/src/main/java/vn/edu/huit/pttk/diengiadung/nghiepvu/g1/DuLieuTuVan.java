package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.time.format.DateTimeFormatter;
import java.util.List;
import vn.edu.huit.pttk.diengiadung.thucthe.NguoiGuiTin;
import vn.edu.huit.pttk.diengiadung.thucthe.PhienTuVan;
import vn.edu.huit.pttk.diengiadung.thucthe.TinNhanTuVan;

public final class DuLieuTuVan {

    private static final DateTimeFormatter THOI_DIEM = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private DuLieuTuVan() {
    }

    public record Tin(Long ma, String nguoiGui, String tenNguoiGui, String noiDung, String thoiDiem) {
    }

    public record Phien(Long ma, String ten, String soDienThoai, boolean vangLai, String trangThai, String tenTrangThai,
                        String tenNhanVien, int chuaDocNhanVien, int chuaDocKhach, String capNhatLuc, String tinCuoi) {
    }

    public record PhienKhach(Long ma, String trangThai, String tenTrangThai, String tenNhanVien, int chuaDoc) {
    }

    public record KetQua(Phien phien, List<Tin> tinMoi) {

        public PhienKhach choKhach() {
            return new PhienKhach(phien.ma(), phien.trangThai(), phien.tenTrangThai(), phien.tenNhanVien(), phien.chuaDocKhach());
        }
    }

    public static Tin tin(TinNhanTuVan t) {
        String ten = switch (t.getNguoiGui()) {
            case NHAN_VIEN -> t.getNhanVien() == null ? "Nhân viên" : t.getNhanVien().getHoTen();
            case TU_DONG -> "Trợ lý tự động";
            case HE_THONG -> null;
            case KHACH -> null;
        };
        return new Tin(t.getMaTinNhan(), t.getNguoiGui().name(), ten, t.getNoiDung(), t.getThoiDiem().format(THOI_DIEM));
    }

    public static String tenKhach(PhienTuVan p) {
        if (p.getKhachHang() != null) {
            return p.getKhachHang().getHoTen();
        }
        if (p.getHoTenKhach() != null && !p.getHoTenKhach().isBlank()) {
            return p.getHoTenKhach() + " (vãng lai)";
        }
        return "Khách vãng lai #" + p.getMaPhien();
    }

    public static Phien phien(PhienTuVan p, TinNhanTuVan cuoi) {
        String sdt = p.getSoDienThoai();
        if ((sdt == null || sdt.isBlank()) && p.getKhachHang() != null) {
            sdt = p.getKhachHang().getSoDienThoai();
        }
        String tinCuoi = null;
        if (cuoi != null) {
            tinCuoi = (cuoi.getNguoiGui() == NguoiGuiTin.KHACH ? "" : cuoi.getNguoiGui().getNhan() + ": ") + cuoi.getNoiDung();
            if (tinCuoi.length() > 80) {
                tinCuoi = tinCuoi.substring(0, 80) + "…";
            }
        }
        return new Phien(p.getMaPhien(), tenKhach(p), sdt, p.getKhachHang() == null, p.getTrangThai().name(), p.getTrangThai().getNhan(),
                p.getNhanVien() == null ? null : p.getNhanVien().getHoTen(), so(p.getSoChuaDocNhanVien()), so(p.getSoChuaDocKhach()),
                p.getCapNhatLuc().format(THOI_DIEM), tinCuoi);
    }

    private static int so(Integer x) {
        return x == null ? 0 : x;
    }
}
