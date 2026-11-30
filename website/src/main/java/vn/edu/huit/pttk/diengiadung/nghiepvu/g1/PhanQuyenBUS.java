package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.stereotype.Service;
import vn.edu.huit.pttk.diengiadung.thucthe.VaiTro;

@Service
public class PhanQuyenBUS {

    public record ChucNang(String nhom, String ten, String duongDan) {
    }

    public record DongQuyen(ChucNang chucNang, Map<String, Boolean> theoVai) {
    }

    public static final List<ChucNang> CHUC_NANG = List.of(
            new ChucNang("Quản trị hệ thống", "Tổng quan", "/quan-tri"),
            new ChucNang("Quản trị hệ thống", "Tài khoản nhân viên, phân quyền", "/quan-tri/tai-khoan"),
            new ChucNang("Quản trị hệ thống", "Báo cáo doanh thu", "/quan-tri/bao-cao/doanh-thu"),
            new ChucNang("Quản trị hệ thống", "Báo cáo tồn kho, bảo hành", "/quan-tri/bao-cao/ton-kho"),
            new ChucNang("Quản trị hệ thống", "Tin nhắn tư vấn", "/quan-tri/tin-nhan"),
            new ChucNang("Quản trị hệ thống", "Đổi mật khẩu", "/doi-mat-khau"),
            new ChucNang("Sản phẩm", "Sản phẩm, giá", "/quan-tri/san-pham"),
            new ChucNang("Sản phẩm", "Danh mục, thương hiệu", "/quan-tri/danh-muc"),
            new ChucNang("Sản phẩm", "Khuyến mãi", "/quan-tri/khuyen-mai"),
            new ChucNang("Đơn hàng", "Đơn hàng", "/quan-tri/don-hang"),
            new ChucNang("Đơn hàng", "Giao hàng, lắp đặt", "/quan-tri/giao-hang"),
            new ChucNang("Đơn hàng", "Tiền thu khi giao", "/quan-tri/tien-thu"),
            new ChucNang("Đơn hàng", "Đổi trả", "/quan-tri/doi-tra"),
            new ChucNang("Kho và bảo hành", "Nhà cung cấp", "/quan-tri/kho/nha-cung-cap"),
            new ChucNang("Kho và bảo hành", "Đơn đặt hàng nhà cung cấp", "/quan-tri/kho/don-dat"),
            new ChucNang("Kho và bảo hành", "Phiếu nhập kho", "/quan-tri/kho/phieu-nhap"),
            new ChucNang("Kho và bảo hành", "Xuất kho theo đơn", "/quan-tri/kho/phieu-xuat"),
            new ChucNang("Kho và bảo hành", "Tồn kho, kiểm kê", "/quan-tri/kho/ton-kho"),
            new ChucNang("Kho và bảo hành", "Nhận lại máy", "/quan-tri/kho/nhan-lai"),
            new ChucNang("Kho và bảo hành", "Bảo hành", "/quan-tri/bao-hanh"));

    private final WebInvocationPrivilegeEvaluator danhGiaQuyen;
    private final QuanTriTaiKhoanBUS taiKhoanBUS;

    public PhanQuyenBUS(WebInvocationPrivilegeEvaluator danhGiaQuyen, QuanTriTaiKhoanBUS taiKhoanBUS) {
        this.danhGiaQuyen = danhGiaQuyen;
        this.taiKhoanBUS = taiKhoanBUS;
    }

    public boolean vaiMoDuoc(String maVai, String duongDan) {
        Authentication thu = UsernamePasswordAuthenticationToken.authenticated("kiem-tra-quyen", null,
                List.of(new SimpleGrantedAuthority("ROLE_" + maVai)));
        return danhGiaQuyen.isAllowed(duongDan, thu);
    }

    public List<DongQuyen> bangQuyen() {
        List<DongQuyen> ds = new ArrayList<>();
        for (ChucNang cn : CHUC_NANG) {
            Map<String, Boolean> m = new LinkedHashMap<>();
            for (String v : QuanTriTaiKhoanBUS.VAI_NHAN_VIEN) {
                m.put(v, vaiMoDuoc(v, cn.duongDan()));
            }
            ds.add(new DongQuyen(cn, m));
        }
        return ds;
    }

    public Map<String, List<ChucNang>> chucNangTheoVai() {
        Map<String, List<ChucNang>> m = new LinkedHashMap<>();
        for (VaiTro v : taiKhoanBUS.vaiChoNhanVien()) {
            List<ChucNang> ds = new ArrayList<>();
            for (ChucNang cn : CHUC_NANG) {
                if (vaiMoDuoc(v.getMaVaiTro(), cn.duongDan())) {
                    ds.add(cn);
                }
            }
            m.put(v.getMaVaiTro(), ds);
        }
        return m;
    }
}
