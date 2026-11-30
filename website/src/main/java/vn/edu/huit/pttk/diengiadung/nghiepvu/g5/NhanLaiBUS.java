package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.LichSuTrangThaiDonDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.DonHangTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.GuiMayLoiTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.PhieuXuatTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SerialTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.YeuCauDoiTraTruyVanG5;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.SerialBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.KetQuaGuiHang;
import vn.edu.huit.pttk.diengiadung.thucthe.LichSuTrangThaiDon;
import vn.edu.huit.pttk.diengiadung.thucthe.NhaCungCap;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuGuiMayLoi;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiGuiHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

@Service
public class NhanLaiBUS {

    public static final String CON_TOT = "TOT";
    public static final String BI_LOI = "LOI";
    public static final String NOI_HANG = "Trung tâm bảo hành hãng";

    public record MayCanNhan(SanPhamSerial may, DonHang don, Long maPhieuXuat, Long maYeuCau) {
    }

    public record MayLoi(SanPhamSerial may, List<NhaCungCapBUS.NccNgan> nhaCungCap, List<PhieuGuiMayLoi> lanGuiTruoc) {
    }

    private final PhieuXuatTruyVanG5 phieuXuatDAO;
    private final SerialTruyVanG5 serialDAO;
    private final DonHangTruyVanG5 donHangDAO;
    private final YeuCauDoiTraTruyVanG5 yeuCauDAO;
    private final GuiMayLoiTruyVanG5 guiMayDAO;
    private final LichSuTrangThaiDonDAO lichSuDAO;
    private final SerialBUS serialBUS;
    private final NhaCungCapBUS nhaCungCapBUS;

    public NhanLaiBUS(PhieuXuatTruyVanG5 phieuXuatDAO, SerialTruyVanG5 serialDAO, DonHangTruyVanG5 donHangDAO,
                      YeuCauDoiTraTruyVanG5 yeuCauDAO, GuiMayLoiTruyVanG5 guiMayDAO, LichSuTrangThaiDonDAO lichSuDAO, SerialBUS serialBUS,
                      NhaCungCapBUS nhaCungCapBUS) {
        this.phieuXuatDAO = phieuXuatDAO;
        this.serialDAO = serialDAO;
        this.donHangDAO = donHangDAO;
        this.yeuCauDAO = yeuCauDAO;
        this.guiMayDAO = guiMayDAO;
        this.lichSuDAO = lichSuDAO;
        this.serialBUS = serialBUS;
        this.nhaCungCapBUS = nhaCungCapBUS;
    }

    @Transactional(readOnly = true)
    public List<MayCanNhan> mayGiaoKhongThanh() {
        List<MayCanNhan> kq = new ArrayList<>();
        for (Object[] r : phieuXuatDAO.serialCuaDonTheoTrangThai(TrangThaiSerial.DA_XUAT, TrangThaiDonHang.GIAO_KHONG_THANH_CONG)) {
            SanPhamSerial s = serialDAO.dayDu((String) r[0]).orElseThrow();
            DonHang d = donHangDAO.findById((Long) r[1]).orElseThrow();
            kq.add(new MayCanNhan(s, d, (Long) r[2], null));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<MayCanNhan> mayTraVe() {
        List<MayCanNhan> kq = new ArrayList<>();
        for (SanPhamSerial s : serialDAO.theoTrangThai(TrangThaiSerial.TRA_VE_KHO)) {
            List<Long> yc = yeuCauDAO.yeuCauCuaSerial(s.getSoSerial());
            kq.add(new MayCanNhan(s, s.getDonHangBan(), null, yc.isEmpty() ? null : yc.get(0)));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<MayLoi> mayLoiChoGui() {
        Map<Long, List<NhaCungCapBUS.NccNgan>> ncc = nhaCungCapBUS.nccTheoMau();
        List<MayLoi> kq = new ArrayList<>();
        for (SanPhamSerial s : serialDAO.theoTrangThai(TrangThaiSerial.LOI_CHO_GUI_HANG)) {
            List<NhaCungCapBUS.NccNgan> ds = ncc.getOrDefault(s.getSanPham().getMaSanPham(), List.of()).stream()
                    .filter(NhaCungCapBUS.NccNgan::dangHopTac).toList();
            kq.add(new MayLoi(s, ds, guiMayDAO.theoSerial(s.getSoSerial())));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<PhieuGuiMayLoi> dangOHang() {
        return guiMayDAO.theoTrangThai(TrangThaiGuiHang.DANG_GUI);
    }

    @Transactional(readOnly = true)
    public List<PhieuGuiMayLoi> daNhanGanDay() {
        return guiMayDAO.ganDay(TrangThaiGuiHang.DA_NHAN_VE);
    }

    @Transactional(rollbackFor = Exception.class)
    public String nhanVe(String soSerial, String ketQua, String tinhTrang, NhanVien thuKho) {
        String so = soSerial == null ? "" : soSerial.trim();
        serialDAO.khoa(so).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy máy có serial " + soSerial + "."));
        SanPhamSerial s = serialDAO.dayDu(so).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy máy có serial " + soSerial + "."));
        String tt = tinhTrang == null ? "" : tinhTrang.trim();
        if (tt.isEmpty()) {
            throw new LoiNghiepVu("Phải ghi tình trạng máy khi nhận lại về kho.");
        }
        if (tt.length() > 150) {
            throw new LoiNghiepVu("Tình trạng máy dài quá 150 ký tự.");
        }
        DonHang don;
        TrangThaiSerial moi;
        if (s.getTrangThai() == TrangThaiSerial.DA_XUAT) {
            don = mayGiaoKhongThanh().stream().filter(m -> m.may().getSoSerial().equals(s.getSoSerial()))
                    .map(MayCanNhan::don).findFirst()
                    .orElseThrow(() -> new LoiNghiepVu("Máy " + s.getSoSerial() + " không thuộc đơn giao không thành công nào."));
            don = donHangDAO.findById(don.getMaDonHang()).orElseThrow();
            moi = TrangThaiSerial.TRONG_KHO;
            s.setDonHangBan(null);
            s.setNgayBan(null);
        } else if (s.getTrangThai() == TrangThaiSerial.TRA_VE_KHO) {
            don = s.getDonHangBan();
            if (CON_TOT.equals(ketQua)) {
                moi = TrangThaiSerial.TRONG_KHO;
                s.setDonHangBan(null);
                s.setNgayBan(null);
            } else if (BI_LOI.equals(ketQua)) {
                moi = TrangThaiSerial.LOI_CHO_GUI_HANG;
            } else {
                throw new LoiNghiepVu("Chọn kết quả kiểm tra: máy còn tốt hay máy lỗi.");
            }
        } else {
            throw new LoiNghiepVu("Máy " + s.getSoSerial() + " đang \"" + s.getTrangThai().getNhan() + "\", không phải máy chờ nhận lại.");
        }
        serialBUS.doiTrangThai(s, moi);
        if (don != null) {
            LichSuTrangThaiDon ls = new LichSuTrangThaiDon();
            ls.setDonHang(don);
            ls.setTrangThaiCu(don.getTrangThai());
            ls.setTrangThaiMoi(don.getTrangThai());
            ls.setThoiDiem(LocalDateTime.now());
            ls.setNhanVien(thuKho);
            ls.setGhiChu(DonDatBUS.cat("Kho nhận lại máy " + s.getSoSerial() + " (" + moi.getNhan() + "), tình trạng: " + tt, 255));
            lichSuDAO.save(ls);
        }
        return "Đã nhận máy " + s.getSoSerial() + " về kho: " + moi.getNhan() + ". Tình trạng: " + tt + ".";
    }

    @Transactional(rollbackFor = Exception.class)
    public String guiHang(String soSerial, Long maNhaCungCap, String ghiChu, NhanVien thuKho) {
        String so = soSerial == null ? "" : soSerial.trim();
        SanPhamSerial s = serialDAO.khoa(so).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy máy có serial " + soSerial + "."));
        if (s.getTrangThai() != TrangThaiSerial.LOI_CHO_GUI_HANG) {
            throw new LoiNghiepVu("Máy " + s.getSoSerial() + " đang \"" + s.getTrangThai().getNhan() + "\", chỉ gửi đi máy Lỗi chờ gửi hãng.");
        }
        String gc = ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim();
        if (gc != null && gc.length() > 255) {
            throw new LoiNghiepVu("Ghi chú dài quá 255 ký tự.");
        }
        PhieuGuiMayLoi p = new PhieuGuiMayLoi();
        p.setSerial(s);
        if (maNhaCungCap != null) {
            NhaCungCap ncc = nhaCungCapBUS.tim(maNhaCungCap);
            boolean cungCap = nhaCungCapBUS.nccTheoMau().getOrDefault(s.getSanPham().getMaSanPham(), List.of()).stream()
                    .anyMatch(n -> n.ma().equals(maNhaCungCap));
            if (!cungCap) {
                throw new LoiNghiepVu("Nhà cung cấp \"" + ncc.getTenNhaCungCap() + "\" không cung cấp mẫu " + s.getSanPham().getModel()
                        + ", không đổi máy với nhà cung cấp này được.");
            }
            p.setNhaCungCap(ncc);
            p.setNoiNhan(DonDatBUS.cat(ncc.getTenNhaCungCap(), 150));
        } else {
            p.setNoiNhan(NOI_HANG);
        }
        p.setNgayGui(LocalDateTime.now());
        p.setNguoiGui(thuKho);
        p.setGhiChu(gc);
        p.setTrangThai(TrangThaiGuiHang.DANG_GUI);
        guiMayDAO.save(p);
        serialBUS.doiTrangThai(s, TrangThaiSerial.DANG_GUI_HANG);
        return "Đã ghi gửi máy " + s.getSoSerial() + " tới " + p.getNoiNhan() + "; máy chuyển Đang gửi hãng.";
    }

    @Transactional(rollbackFor = Exception.class)
    public String nhanTuHang(Long maPhieu, String ketQua, String serialMoi, String ghiChu, NhanVien thuKho) {
        PhieuGuiMayLoi p = guiMayDAO.khoa(maPhieu).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiếu gửi máy #" + maPhieu + "."));
        if (p.getTrangThai() != TrangThaiGuiHang.DANG_GUI) {
            throw new LoiNghiepVu("Phiếu gửi máy #" + maPhieu + " đã được ghi nhận về trước đó, không ghi đè.");
        }
        SanPhamSerial s = serialDAO.khoa(p.getSerial().getSoSerial()).orElseThrow();
        KetQuaGuiHang kq;
        try {
            kq = KetQuaGuiHang.valueOf(ketQua == null ? "" : ketQua);
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu("Chọn kết quả hãng hoặc nhà cung cấp trả về.");
        }
        String gc = ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim();
        if (gc != null && gc.length() > 200) {
            throw new LoiNghiepVu("Ghi chú dài quá 200 ký tự.");
        }
        String thongBao;
        if (kq == KetQuaGuiHang.SUA_XONG) {
            s.setDonHangBan(null);
            s.setNgayBan(null);
            serialBUS.doiTrangThai(s, TrangThaiSerial.TRONG_KHO);
            thongBao = "Máy " + s.getSoSerial() + " đã sửa xong, nhập lại kho: Trong kho.";
        } else if (kq == KetQuaGuiHang.DOI_MAY_MOI) {
            String moi = serialMoi == null ? "" : serialMoi.trim().toUpperCase();
            String loi = PhieuNhapBUS.loiDinhDang(moi);
            if (loi != null) {
                throw new LoiNghiepVu(moi.isEmpty() ? "Nhập serial của máy mới đổi về." : loi);
            }
            if (serialDAO.existsById(moi)) {
                throw new LoiNghiepVu("Serial " + moi + " đã tồn tại trong hệ thống.");
            }
            SanPhamSerial m = new SanPhamSerial();
            m.setSoSerial(moi);
            m.setSanPham(s.getSanPham());
            m.setChiTietNhap(s.getChiTietNhap());
            m.setNgayNhap(LocalDateTime.now());
            m.setTrangThai(TrangThaiSerial.TRONG_KHO);
            try {
                serialDAO.themMoi(m);
                serialDAO.flush();
            } catch (DataIntegrityViolationException ex) {
                throw new LoiNghiepVu("Serial " + moi + " vừa được nhập vào hệ thống, kiểm tra lại tem máy.");
            }
            serialBUS.doiTrangThai(s, TrangThaiSerial.DA_TRA_NCC);
            p.setSerialMoi(m);
            thongBao = "Máy lỗi " + s.getSoSerial() + " đã đổi lấy máy mới " + moi + " (Trong kho); máy cũ chuyển Đã trả nhà cung cấp.";
        } else {
            serialBUS.doiTrangThai(s, TrangThaiSerial.LOI_CHO_GUI_HANG);
            thongBao = "Hãng không sửa được máy " + s.getSoSerial() + "; máy quay lại Lỗi chờ gửi hãng để đổi với nhà cung cấp.";
        }
        p.setNgayNhanVe(LocalDateTime.now());
        p.setNguoiNhan(thuKho);
        p.setKetQua(kq);
        if (gc != null) {
            p.setGhiChu(DonDatBUS.noi(p.getGhiChu(), gc));
        }
        p.setTrangThai(TrangThaiGuiHang.DA_NHAN_VE);
        guiMayDAO.save(p);
        return thongBao;
    }
}
