package vn.edu.huit.pttk.diengiadung.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.huit.pttk.diengiadung.cauhinh.BaoMat;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;

@Controller
public class ChungController {

    private final TaiKhoanBUS taiKhoanBUS;

    public ChungController(TaiKhoanBUS taiKhoanBUS) {
        this.taiKhoanBUS = taiKhoanBUS;
    }

    @GetMapping("/dang-nhap")
    public String dangNhap() {
        return "dang-nhap";
    }

    @GetMapping("/doi-mat-khau")
    public String doiMatKhau() {
        return "doi-mat-khau";
    }

    @PostMapping("/doi-mat-khau")
    public String doiMatKhau(@RequestParam(defaultValue = "") String matKhauCu, @RequestParam(defaultValue = "") String matKhauMoi,
                             @RequestParam(defaultValue = "") String nhapLai, Model model, HttpServletRequest req, HttpServletResponse res) {
        HttpSession phien = req.getSession(false);
        int soPhienKhac;
        try {
            soPhienKhac = taiKhoanBUS.doiMatKhau(matKhauCu, matKhauMoi, nhapLai, phien == null ? null : phien.getId());
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            return "doi-mat-khau";
        }
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        new CookieClearingLogoutHandler(BaoMat.COOKIE_GHI_NHO).logout(req, res, a);
        new SecurityContextLogoutHandler().logout(req, res, a);
        model.addAttribute("tieuDe", "Đã đổi mật khẩu");
        model.addAttribute("noiDung", soPhienKhac > 0
                ? "Mời bạn đăng nhập lại bằng mật khẩu mới. " + soPhienKhac + " phiên đăng nhập khác của tài khoản này đã bị kết thúc."
                : "Mời bạn đăng nhập lại bằng mật khẩu mới.");
        model.addAttribute("lienKet", "/dang-nhap");
        model.addAttribute("chuLienKet", "Đăng nhập");
        return "thong-diep";
    }

    @RequestMapping("/khong-co-quyen")
    public String khongCoQuyen(Model model) {
        model.addAttribute("tieuDe", "Không có quyền");
        model.addAttribute("noiDung", "Vai trò của tài khoản này không được dùng chức năng vừa mở.");
        boolean nhanVien = taiKhoanBUS.nhanVienHienTai().isPresent();
        model.addAttribute("lienKet", nhanVien ? "/quan-tri" : "/");
        model.addAttribute("chuLienKet", nhanVien ? "Về trang quản trị" : "Về trang chủ");
        return "thong-diep";
    }
}
