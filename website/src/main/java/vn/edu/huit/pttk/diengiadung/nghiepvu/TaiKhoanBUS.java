package vn.edu.huit.pttk.diengiadung.nghiepvu;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.KhachHangDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.NhanVienDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.TaiKhoanDAO;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.PhienDangNhapBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.TaiKhoan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiTaiKhoan;

@Service
public class TaiKhoanBUS implements UserDetailsService {

    private final TaiKhoanDAO taiKhoanDAO;
    private final NhanVienDAO nhanVienDAO;
    private final KhachHangDAO khachHangDAO;
    private final PasswordEncoder maHoa;
    private final PhienDangNhapBUS phienBUS;

    public TaiKhoanBUS(TaiKhoanDAO taiKhoanDAO, NhanVienDAO nhanVienDAO, KhachHangDAO khachHangDAO, PasswordEncoder maHoa,
                       PhienDangNhapBUS phienBUS) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.nhanVienDAO = nhanVienDAO;
        this.khachHangDAO = khachHangDAO;
        this.maHoa = maHoa;
        this.phienBUS = phienBUS;
    }

    public static final int MAT_KHAU_TOI_THIEU = 6;
    public static final int MAT_KHAU_TOI_DA = 64;

    public static void kiemTraMatKhauMoi(String matKhauMoi, String nhapLai) {
        if (matKhauMoi == null || matKhauMoi.length() < MAT_KHAU_TOI_THIEU) {
            throw new LoiNghiepVu("Mật khẩu mới phải có ít nhất " + MAT_KHAU_TOI_THIEU + " ký tự.");
        }
        if (matKhauMoi.length() > MAT_KHAU_TOI_DA) {
            throw new LoiNghiepVu("Mật khẩu mới tối đa " + MAT_KHAU_TOI_DA + " ký tự.");
        }
        if (!matKhauMoi.equals(nhapLai)) {
            throw new LoiNghiepVu("Hai lần nhập mật khẩu mới không giống nhau.");
        }
    }

    @Transactional
    public int doiMatKhau(String matKhauCu, String matKhauMoi, String nhapLai, String phienDangDung) {
        String ten = tenDangNhapHienTai().orElseThrow(() -> new LoiNghiepVu("Phiên đăng nhập đã hết hạn, mời đăng nhập lại."));
        TaiKhoan tk = taiKhoanDAO.findByTenDangNhap(ten).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy tài khoản."));
        if (matKhauCu == null || !maHoa.matches(matKhauCu, tk.getMatKhau())) {
            throw new LoiNghiepVu("Mật khẩu hiện tại không đúng.");
        }
        kiemTraMatKhauMoi(matKhauMoi, nhapLai);
        if (maHoa.matches(matKhauMoi, tk.getMatKhau())) {
            throw new LoiNghiepVu("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        tk.setMatKhau(maHoa.encode(matKhauMoi));
        tk.setPhaiDoiMatKhau(false);
        taiKhoanDAO.save(tk);
        return phienBUS.huyPhienKhac(ten, phienDangDung);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String ten) {
        TaiKhoan tk = taiKhoanDAO.findByTenDangNhap(ten.trim()).orElseThrow(() -> new UsernameNotFoundException(ten));
        boolean tamKhoa = tk.getKhoaDenLuc() != null && tk.getKhoaDenLuc().isAfter(LocalDateTime.now());
        return User.withUsername(tk.getTenDangNhap())
                .password(tk.getMatKhau())
                .disabled(tk.getTrangThai() == TrangThaiTaiKhoan.DA_KHOA)
                .accountLocked(tamKhoa)
                .authorities(tk.getVaiTro().stream().map(v -> new SimpleGrantedAuthority("ROLE_" + v.getMaVaiTro())).toList())
                .build();
    }

    public Optional<String> tenDangNhapHienTai() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getName())) {
            return Optional.empty();
        }
        return Optional.of(a.getName());
    }

    @Transactional(readOnly = true)
    public Optional<NhanVien> nhanVienHienTai() {
        return tenDangNhapHienTai().flatMap(nhanVienDAO::findByTaiKhoan_TenDangNhap);
    }

    @Transactional(readOnly = true)
    public NhanVien batBuocNhanVien() {
        return nhanVienHienTai().orElseThrow(() -> new LoiNghiepVu("Chức năng này chỉ dành cho nhân viên"));
    }

    @Transactional(readOnly = true)
    public Optional<KhachHang> khachHangHienTai() {
        return tenDangNhapHienTai().flatMap(khachHangDAO::findByTaiKhoan_TenDangNhap);
    }

    public boolean coVai(String vai) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_" + vai));
    }
}
