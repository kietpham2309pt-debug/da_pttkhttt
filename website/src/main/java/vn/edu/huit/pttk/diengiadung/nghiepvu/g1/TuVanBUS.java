package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.KhachHangDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.NhanVienDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.PhienTuVanDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.TaiKhoanDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.TinNhanTuVanDAO;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.NguoiGuiTin;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhienTuVan;
import vn.edu.huit.pttk.diengiadung.thucthe.TaiKhoan;
import vn.edu.huit.pttk.diengiadung.thucthe.TinNhanTuVan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiPhienTuVan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiTaiKhoan;
import vn.edu.huit.pttk.diengiadung.thucthe.VaiTro;

@Service
public class TuVanBUS {

    public static final int DO_DAI_TOI_DA = 1000;
    public static final int SO_TIN_MOI_PHUT_TOI_DA = 15;
    public static final Set<String> VAI_TU_VAN = Set.of("NV_BAN_HANG", "QUAN_LY");
    private static final int SO_TIN_LICH_SU = 100;
    private static final int SO_PHIEN_DANH_SACH = 100;

    private final PhienTuVanDAO phienDAO;
    private final TinNhanTuVanDAO tinDAO;
    private final KhachHangDAO khachHangDAO;
    private final NhanVienDAO nhanVienDAO;
    private final TaiKhoanDAO taiKhoanDAO;
    private final TraLoiTuDong traLoiTuDong;

    public TuVanBUS(PhienTuVanDAO phienDAO, TinNhanTuVanDAO tinDAO, KhachHangDAO khachHangDAO, NhanVienDAO nhanVienDAO,
                    TaiKhoanDAO taiKhoanDAO, TraLoiTuDong traLoiTuDong) {
        this.phienDAO = phienDAO;
        this.tinDAO = tinDAO;
        this.khachHangDAO = khachHangDAO;
        this.nhanVienDAO = nhanVienDAO;
        this.taiKhoanDAO = taiKhoanDAO;
        this.traLoiTuDong = traLoiTuDong;
    }

    @Transactional(readOnly = true)
    public Optional<Long> timPhienKhach(String tenDangNhapKhach, String maPhienKhach) {
        if (tenDangNhapKhach != null) {
            return khachHangDAO.findByTaiKhoan_TenDangNhap(tenDangNhapKhach)
                    .flatMap(kh -> phienDAO.findFirstByKhachHang_MaKhachHangOrderByMaPhienDesc(kh.getMaKhachHang()))
                    .map(PhienTuVan::getMaPhien);
        }
        if (maPhienKhach == null || maPhienKhach.isBlank()) {
            return Optional.empty();
        }
        return phienDAO.findByMaPhienKhach(maPhienKhach).filter(p -> p.getKhachHang() == null).map(PhienTuVan::getMaPhien);
    }

    @Transactional
    public Long layHoacTaoPhienKhach(String tenDangNhapKhach, String maPhienKhach) {
        Optional<Long> daCo = timPhienKhach(tenDangNhapKhach, maPhienKhach);
        if (daCo.isPresent()) {
            return daCo.get();
        }
        KhachHang kh = null;
        if (tenDangNhapKhach != null) {
            kh = khachHangDAO.findByTaiKhoan_TenDangNhap(tenDangNhapKhach)
                    .orElseThrow(() -> new LoiNghiepVu("Chỉ tài khoản khách hàng dùng được khung tư vấn."));
        } else if (maPhienKhach == null || maPhienKhach.isBlank()) {
            throw new LoiNghiepVu("Không xác định được khách của cuộc trò chuyện.");
        }
        PhienTuVan p = new PhienTuVan();
        p.setKhachHang(kh);
        p.setMaPhienKhach(kh == null ? maPhienKhach : null);
        p.setTrangThai(TrangThaiPhienTuVan.TU_DONG);
        p.setSoChuaDocKhach(0);
        p.setSoChuaDocNhanVien(0);
        p.setNgayTao(LocalDateTime.now());
        p.setCapNhatLuc(LocalDateTime.now());
        phienDAO.save(p);
        them(p, NguoiGuiTin.TU_DONG, null, traLoiTuDong.loiChao(kh == null ? null : kh.getHoTen()));
        return p.getMaPhien();
    }

    @Transactional(readOnly = true)
    public DuLieuTuVan.Phien phien(Long maPhien) {
        PhienTuVan p = phienDAO.dayDu(maPhien).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy cuộc trò chuyện."));
        return DuLieuTuVan.phien(p, tinDAO.findFirstByPhien_MaPhienOrderByMaTinNhanDesc(maPhien).orElse(null));
    }

    @Transactional(readOnly = true)
    public List<DuLieuTuVan.Tin> lichSu(Long maPhien) {
        List<DuLieuTuVan.Tin> ds = new ArrayList<>(tinDAO.moiNhatCuaPhien(maPhien, PageRequest.of(0, SO_TIN_LICH_SU)).stream()
                .map(DuLieuTuVan::tin).toList());
        Collections.reverse(ds);
        return ds;
    }

    @Transactional(readOnly = true)
    public List<DuLieuTuVan.Phien> danhSach() {
        return phienDAO.moiNhat(PageRequest.of(0, SO_PHIEN_DANH_SACH)).stream()
                .map(p -> DuLieuTuVan.phien(p, tinDAO.findFirstByPhien_MaPhienOrderByMaTinNhanDesc(p.getMaPhien()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public long tongChuaDoc() {
        return phienDAO.tongChuaDocNhanVien();
    }

    @Transactional
    public DuLieuTuVan.KetQua khachGui(Long maPhien, String noiDung, boolean coNhanVien) {
        String sach = lamSach(noiDung);
        PhienTuVan p = khoa(maPhien);
        if (tinDAO.demTinKhachTu(maPhien, LocalDateTime.now().minusMinutes(1)) >= SO_TIN_MOI_PHUT_TOI_DA) {
            throw new LoiNghiepVu("Bạn gửi quá nhanh, chờ một chút rồi gửi tiếp nhé.");
        }
        List<DuLieuTuVan.Tin> moi = new ArrayList<>();
        moi.add(them(p, NguoiGuiTin.KHACH, null, sach));
        if (p.getTrangThai() == TrangThaiPhienTuVan.DANG_TU_VAN) {
            p.setSoChuaDocNhanVien(p.getSoChuaDocNhanVien() + 1);
            return ketQua(p, moi);
        }
        if (p.getTrangThai() == TrangThaiPhienTuVan.CHO_NHAN_VIEN) {
            p.setSoChuaDocNhanVien(p.getSoChuaDocNhanVien() + 1);
        }
        TraLoiTuDong.TraLoi tl = traLoiTuDong.traLoi(maPhien, sach, p.getTrangThai(), coNhanVien, p.getKhachHang());
        if (tl != null) {
            if (tl.chuyenNhanVien()) {
                p.setTrangThai(TrangThaiPhienTuVan.CHO_NHAN_VIEN);
                p.setSoChuaDocNhanVien(p.getSoChuaDocNhanVien() + 1);
            }
            moi.add(them(p, NguoiGuiTin.TU_DONG, null, tl.noiDung()));
        }
        return ketQua(p, moi);
    }

    @Transactional
    public DuLieuTuVan.PhienKhach khachDaXem(Long maPhien) {
        PhienTuVan p = khoa(maPhien);
        p.setSoChuaDocKhach(0);
        return ketQua(p, List.of()).choKhach();
    }

    @Transactional
    public DuLieuTuVan.KetQua nhanVienMo(Long maPhien, String tenDangNhap) {
        batBuocNhanVienTuVan(tenDangNhap);
        PhienTuVan p = khoa(maPhien);
        p.setSoChuaDocNhanVien(0);
        return ketQua(p, List.of());
    }

    @Transactional
    public DuLieuTuVan.KetQua nhanVienGui(Long maPhien, String tenDangNhap, String noiDung) {
        NhanVien nv = batBuocNhanVienTuVan(tenDangNhap);
        String sach = lamSach(noiDung);
        PhienTuVan p = khoa(maPhien);
        List<DuLieuTuVan.Tin> moi = new ArrayList<>();
        if (p.getTrangThai() != TrangThaiPhienTuVan.DANG_TU_VAN || p.getNhanVien() == null
                || !p.getNhanVien().getMaNhanVien().equals(nv.getMaNhanVien())) {
            p.setTrangThai(TrangThaiPhienTuVan.DANG_TU_VAN);
            p.setNhanVien(nv);
            moi.add(them(p, NguoiGuiTin.HE_THONG, null, "Nhân viên " + nv.getHoTen() + " đã tham gia cuộc trò chuyện."));
        }
        moi.add(them(p, NguoiGuiTin.NHAN_VIEN, nv, sach));
        p.setSoChuaDocNhanVien(0);
        p.setSoChuaDocKhach(p.getSoChuaDocKhach() + 1);
        return ketQua(p, moi);
    }

    @Transactional
    public DuLieuTuVan.KetQua nhanVienKetThuc(Long maPhien, String tenDangNhap) {
        NhanVien nv = batBuocNhanVienTuVan(tenDangNhap);
        PhienTuVan p = khoa(maPhien);
        if (p.getTrangThai() == TrangThaiPhienTuVan.TU_DONG) {
            throw new LoiNghiepVu("Cuộc trò chuyện này đang do trợ lý tự động trả lời, không có phiên tư vấn để kết thúc.");
        }
        p.setTrangThai(TrangThaiPhienTuVan.TU_DONG);
        p.setNhanVien(null);
        p.setSoChuaDocNhanVien(0);
        List<DuLieuTuVan.Tin> moi = new ArrayList<>();
        moi.add(them(p, NguoiGuiTin.HE_THONG, null, "Nhân viên " + nv.getHoTen() + " đã kết thúc phiên tư vấn. Cảm ơn bạn đã liên hệ Bep Nè!"));
        moi.add(them(p, NguoiGuiTin.TU_DONG, null, "Bạn cần hỗ trợ thêm, cứ nhắn ở đây; nhắn \"gặp nhân viên\" để gặp lại nhân viên tư vấn."));
        p.setSoChuaDocKhach(p.getSoChuaDocKhach() + 1);
        return ketQua(p, moi);
    }

    @Transactional(readOnly = true)
    public boolean coQuyenTuVan(String tenDangNhap) {
        return taiKhoanDAO.findByTenDangNhap(tenDangNhap).filter(tk -> tk.getTrangThai() == TrangThaiTaiKhoan.DANG_DUNG)
                .filter(tk -> !Boolean.TRUE.equals(tk.getPhaiDoiMatKhau()))
                .map(tk -> tk.getVaiTro().stream().map(VaiTro::getMaVaiTro).anyMatch(VAI_TU_VAN::contains)).orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean laKhachDangDung(String tenDangNhap) {
        Optional<TaiKhoan> tk = taiKhoanDAO.findByTenDangNhap(tenDangNhap);
        return tk.isPresent() && tk.get().getTrangThai() == TrangThaiTaiKhoan.DANG_DUNG
                && tk.get().getVaiTro().stream().anyMatch(v -> v.getMaVaiTro().equals("KHACH_HANG"));
    }

    private NhanVien batBuocNhanVienTuVan(String tenDangNhap) {
        if (tenDangNhap == null || !coQuyenTuVan(tenDangNhap)) {
            throw new LoiNghiepVu("Tài khoản không có quyền trả lời tin nhắn tư vấn.");
        }
        return nhanVienDAO.findByTaiKhoan_TenDangNhap(tenDangNhap)
                .orElseThrow(() -> new LoiNghiepVu("Tài khoản không có quyền trả lời tin nhắn tư vấn."));
    }

    private PhienTuVan khoa(Long maPhien) {
        if (maPhien == null) {
            throw new LoiNghiepVu("Thiếu mã cuộc trò chuyện.");
        }
        return phienDAO.khoaTheoMa(maPhien).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy cuộc trò chuyện."));
    }

    private DuLieuTuVan.KetQua ketQua(PhienTuVan p, List<DuLieuTuVan.Tin> moi) {
        phienDAO.save(p);
        TinNhanTuVan cuoi = tinDAO.findFirstByPhien_MaPhienOrderByMaTinNhanDesc(p.getMaPhien()).orElse(null);
        return new DuLieuTuVan.KetQua(DuLieuTuVan.phien(p, cuoi), moi);
    }

    private DuLieuTuVan.Tin them(PhienTuVan p, NguoiGuiTin nguoi, NhanVien nv, String noiDung) {
        TinNhanTuVan t = new TinNhanTuVan();
        t.setPhien(p);
        t.setNguoiGui(nguoi);
        t.setNhanVien(nv);
        t.setNoiDung(noiDung.length() > DO_DAI_TOI_DA ? noiDung.substring(0, DO_DAI_TOI_DA) : noiDung);
        t.setThoiDiem(LocalDateTime.now());
        tinDAO.save(t);
        p.setCapNhatLuc(t.getThoiDiem());
        return DuLieuTuVan.tin(t);
    }

    private static String lamSach(String noiDung) {
        String s = noiDung == null ? "" : noiDung.strip();
        if (s.isEmpty()) {
            throw new LoiNghiepVu("Tin nhắn không được để trống.");
        }
        if (s.length() > DO_DAI_TOI_DA) {
            throw new LoiNghiepVu("Tin nhắn tối đa " + DO_DAI_TOI_DA + " ký tự.");
        }
        return s;
    }
}
