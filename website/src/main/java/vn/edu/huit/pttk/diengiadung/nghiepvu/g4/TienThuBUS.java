package vn.edu.huit.pttk.diengiadung.nghiepvu.g4;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.KhoanLechTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.PhieuGiaoTruyVanG4;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.KhoanLechTienThu;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuGiaoHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiPhieuGiao;

@Service
public class TienThuBUS {

    public static final int SO_NGAY_DA_XAC_NHAN = 7;

    public record Nhom(String khoa, LocalDate ngay, String nguoiNop, List<PhieuGiaoHang> phieu, long tong) {
    }

    public record DongKhoanLech(KhoanLechTienThu khoan, List<PhieuGiaoHang> phieu) {
    }

    private final PhieuGiaoTruyVanG4 phieuDAO;
    private final KhoanLechTruyVanG4 khoanLechDAO;
    private final TaiKhoanBUS taiKhoanBUS;

    public TienThuBUS(PhieuGiaoTruyVanG4 phieuDAO, KhoanLechTruyVanG4 khoanLechDAO, TaiKhoanBUS taiKhoanBUS) {
        this.phieuDAO = phieuDAO;
        this.khoanLechDAO = khoanLechDAO;
        this.taiKhoanBUS = taiKhoanBUS;
    }

    private static String nguoiNop(PhieuGiaoHang p) {
        return p.getNhanVienGiao() != null ? p.getNhanVienGiao().getHoTen() : "Đơn vị vận chuyển: " + p.getDonViVanChuyen();
    }

    @Transactional(readOnly = true)
    public List<Nhom> chuaXacNhan() {
        Map<String, List<PhieuGiaoHang>> nhom = new LinkedHashMap<>();
        for (PhieuGiaoHang p : phieuDAO.tienChuaXacNhan()) {
            nhom.computeIfAbsent(p.getNgayHen() + "|" + nguoiNop(p), k -> new ArrayList<>()).add(p);
        }
        List<Nhom> kq = new ArrayList<>();
        for (Map.Entry<String, List<PhieuGiaoHang>> e : nhom.entrySet()) {
            PhieuGiaoHang dau = e.getValue().get(0);
            long tong = e.getValue().stream().mapToLong(PhieuGiaoHang::getTienThuKhiGiao).sum();
            kq.add(new Nhom(e.getKey(), dau.getNgayHen(), nguoiNop(dau), e.getValue(), tong));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> daXacNhanGanDay() {
        return phieuDAO.tienDaXacNhan(LocalDateTime.now().minusDays(SO_NGAY_DA_XAC_NHAN));
    }

    @Transactional
    public String xacNhan(List<Long> maPhieu, Long soNop, String ghiChu) {
        NhanVien keToan = taiKhoanBUS.batBuocNhanVien();
        if (maPhieu == null || maPhieu.isEmpty()) {
            throw new LoiNghiepVu("Chọn ít nhất một phiếu giao để xác nhận");
        }
        List<Long> ma = new ArrayList<>(new TreeSet<>(maPhieu));
        phieuDAO.khoa(ma);
        List<PhieuGiaoHang> ds = new ArrayList<>();
        long tong = 0;
        for (Long m : ma) {
            PhieuGiaoHang p = phieuDAO.layDayDu(m).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiếu giao PG" + m));
            if (p.getKeToanXacNhan() != null) {
                throw new LoiNghiepVu("Phiếu PG" + m + " đã được " + p.getKeToanXacNhan().getHoTen() + " xác nhận lúc "
                        + p.getThoiDiemXacNhanTien().format(G4Chung.GIO_NGAY) + ", không ghi đè");
            }
            if (p.getTrangThai() != TrangThaiPhieuGiao.DA_GIAO || p.getTienThuKhiGiao() == null || p.getTienThuKhiGiao() <= 0) {
                throw new LoiNghiepVu("Phiếu PG" + m + " không có tiền thu khi giao cần xác nhận");
            }
            ds.add(p);
            tong += p.getTienThuKhiGiao();
        }
        long nop = soNop == null ? tong : soNop;
        if (nop < 0) {
            throw new LoiNghiepVu("Số tiền nộp không được âm");
        }
        long lech = nop - tong;
        String gc = G4Chung.gioiHan(G4Chung.rong(ghiChu), 255, "Ghi chú khoản lệch");
        if (lech != 0 && gc == null) {
            throw new LoiNghiepVu("Số nộp " + G4Chung.tien(nop) + " lệch " + (lech > 0 ? "thừa " : "thiếu ") + G4Chung.tien(Math.abs(lech))
                    + " so với tổng " + G4Chung.tien(tong) + ": ghi chú khoản lệch trước khi xác nhận");
        }
        LocalDateTime bayGio = LocalDateTime.now();
        KhoanLechTienThu khoan = null;
        if (lech != 0) {
            khoan = new KhoanLechTienThu();
            khoan.setThoiDiem(bayGio);
            khoan.setKeToan(keToan);
            khoan.setTongPhaiThu(tong);
            khoan.setSoTienNhan(nop);
            khoan.setSoTienLech(lech);
            khoan.setGhiChu(gc);
            khoanLechDAO.save(khoan);
        }
        for (PhieuGiaoHang p : ds) {
            p.setKeToanXacNhan(keToan);
            p.setThoiDiemXacNhanTien(bayGio);
            p.setKhoanLech(khoan);
            phieuDAO.save(p);
        }
        if (khoan != null) {
            return "Đã xác nhận " + ds.size() + " phiếu, ghi khoản lệch " + (lech > 0 ? "thừa " : "thiếu ") + G4Chung.tien(Math.abs(lech))
                    + " (khoản lệch #" + khoan.getMaKhoanLech() + "). Quản lý cửa hàng thấy khoản lệch trên trang tổng quan.";
        }
        return "Đã xác nhận nhận đủ " + G4Chung.tien(tong) + " của " + ds.size() + " phiếu giao.";
    }

    @Transactional(readOnly = true)
    public List<DongKhoanLech> khoanLech() {
        List<DongKhoanLech> kq = new ArrayList<>();
        for (KhoanLechTienThu k : khoanLechDAO.tatCa()) {
            kq.add(new DongKhoanLech(k, phieuDAO.theoKhoanLech(k.getMaKhoanLech())));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public long demKhoanLechChuaXem() {
        return khoanLechDAO.demChuaXem();
    }

    @Transactional
    public String quanLyDaXem(Long ma, String ghiChu) {
        NhanVien ql = taiKhoanBUS.batBuocNhanVien();
        KhoanLechTienThu k = khoanLechDAO.khoa(ma).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy khoản lệch #" + ma));
        if (k.getQuanLyXem() != null) {
            throw new LoiNghiepVu("Khoản lệch #" + ma + " đã được " + k.getQuanLyXem().getHoTen() + " xem lúc "
                    + k.getThoiDiemXem().format(G4Chung.GIO_NGAY) + ", không ghi đè");
        }
        k.setQuanLyXem(ql);
        k.setThoiDiemXem(LocalDateTime.now());
        k.setGhiChuQuanLy(G4Chung.gioiHan(G4Chung.rong(ghiChu), 255, "Ghi chú của quản lý"));
        khoanLechDAO.save(k);
        return "Đã ghi xem khoản lệch #" + ma + ".";
    }
}
