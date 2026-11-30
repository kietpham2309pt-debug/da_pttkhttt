package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.KhachHangDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.NhanVienDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.TaiKhoanDAO;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.TaiKhoan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiTaiKhoan;

@Service
public class QuenMatKhauBUS {

    public static final int SO_LAN_SAI_TOI_DA = 5;
    public static final int PHUT_CHAN = 15;
    public static final int PHUT_HIEU_LUC_PHIEU = 10;
    private static final String SAI = "Tên đăng nhập hoặc số điện thoại, email không khớp với tài khoản đã đăng ký.";

    private final TaiKhoanDAO taiKhoanDAO;
    private final KhachHangDAO khachHangDAO;
    private final NhanVienDAO nhanVienDAO;
    private final PasswordEncoder maHoa;
    private final PhienDangNhapBUS phienBUS;
    private final Map<String, int[]> demSai = new ConcurrentHashMap<>();
    private final Map<String, Instant> chanDen = new ConcurrentHashMap<>();

    public QuenMatKhauBUS(TaiKhoanDAO taiKhoanDAO, KhachHangDAO khachHangDAO, NhanVienDAO nhanVienDAO, PasswordEncoder maHoa,
                          PhienDangNhapBUS phienBUS) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.khachHangDAO = khachHangDAO;
        this.nhanVienDAO = nhanVienDAO;
        this.maHoa = maHoa;
        this.phienBUS = phienBUS;
    }

    @Transactional(readOnly = true)
    public Long xacMinh(String tenDangNhap, String lienHe) {
        String ten = tenDangNhap == null ? "" : tenDangNhap.trim();
        String lh = lienHe == null ? "" : lienHe.trim();
        if (ten.isEmpty() || lh.isEmpty()) {
            throw new LoiNghiepVu("Nhập tên đăng nhập và số điện thoại hoặc email đã đăng ký.");
        }
        String khoa = ten.toLowerCase(Locale.ROOT);
        Instant den = chanDen.get(khoa);
        if (den != null && den.isAfter(Instant.now())) {
            throw new LoiNghiepVu("Tài khoản này đã bị xác minh sai " + SO_LAN_SAI_TOI_DA + " lần, thử lại sau " + PHUT_CHAN
                    + " phút hoặc gọi 0339 999 999 để được hỗ trợ.");
        }
        Optional<TaiKhoan> tk = taiKhoanDAO.findByTenDangNhap(ten);
        if (tk.isPresent()) {
            Optional<KhachHang> kh = khachHangDAO.findByTaiKhoan_TenDangNhap(ten);
            if (kh.isPresent() && khop(lh, kh.get().getSoDienThoai(), kh.get().getEmail())) {
                ghiDung(khoa);
                if (tk.get().getTrangThai() == TrangThaiTaiKhoan.DA_KHOA) {
                    throw new LoiNghiepVu("Tài khoản đã bị khoá, liên hệ cửa hàng.");
                }
                return tk.get().getMaTaiKhoan();
            }
            Optional<NhanVien> nv = nhanVienDAO.findByTaiKhoan_TenDangNhap(ten);
            if (nv.isPresent() && khop(lh, nv.get().getSoDienThoai(), null)) {
                ghiDung(khoa);
                throw new LoiNghiepVu("Tài khoản nhân viên không tự đặt lại mật khẩu được. Liên hệ quản trị hệ thống để được cấp mật khẩu tạm.");
            }
            ghiSai(khoa);
        }
        throw new LoiNghiepVu(SAI);
    }

    @Transactional
    public String datLai(Long maTaiKhoan, String matKhauMoi, String nhapLai) {
        TaiKhoanBUS.kiemTraMatKhauMoi(matKhauMoi, nhapLai);
        TaiKhoan tk = taiKhoanDAO.findById(maTaiKhoan).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy tài khoản."));
        if (khachHangDAO.findByTaiKhoan_TenDangNhap(tk.getTenDangNhap()).isEmpty()) {
            throw new LoiNghiepVu("Chỉ tài khoản khách hàng được tự đặt lại mật khẩu.");
        }
        if (tk.getTrangThai() == TrangThaiTaiKhoan.DA_KHOA) {
            throw new LoiNghiepVu("Tài khoản đã bị khoá, liên hệ cửa hàng.");
        }
        tk.setMatKhau(maHoa.encode(matKhauMoi));
        tk.setPhaiDoiMatKhau(false);
        tk.setSoLanSaiLienTiep(0);
        tk.setKhoaDenLuc(null);
        taiKhoanDAO.save(tk);
        phienBUS.huyMoiPhien(tk.getTenDangNhap());
        return tk.getTenDangNhap();
    }

    private static boolean khop(String lienHe, String soDienThoai, String email) {
        if (lienHe.contains("@")) {
            return email != null && email.trim().equalsIgnoreCase(lienHe);
        }
        String so = lienHe.replaceAll("[\\s.\\-]", "");
        if (so.startsWith("+84")) {
            so = "0" + so.substring(3);
        }
        return so.matches("0\\d{9}") && so.equals(soDienThoai == null ? null : soDienThoai.trim());
    }

    private void ghiSai(String khoa) {
        int[] n = demSai.computeIfAbsent(khoa, k -> new int[1]);
        synchronized (n) {
            n[0]++;
            if (n[0] >= SO_LAN_SAI_TOI_DA) {
                n[0] = 0;
                chanDen.put(khoa, Instant.now().plusSeconds(PHUT_CHAN * 60L));
            }
        }
    }

    private void ghiDung(String khoa) {
        demSai.remove(khoa);
        chanDen.remove(khoa);
    }
}
