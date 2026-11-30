package vn.edu.huit.pttk.diengiadung.web.khach;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.khach.YeuThichBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;

@Controller
public class YeuThichController {

    private final TaiKhoanBUS taiKhoanBUS;
    private final YeuThichBUS yeuThichBUS;

    public YeuThichController(TaiKhoanBUS taiKhoanBUS, YeuThichBUS yeuThichBUS) {
        this.taiKhoanBUS = taiKhoanBUS;
        this.yeuThichBUS = yeuThichBUS;
    }

    @GetMapping("/yeu-thich")
    public String danhSach(Model model, RedirectAttributes ra) {
        if (taiKhoanBUS.tenDangNhapHienTai().isEmpty()) {
            return "redirect:/dang-nhap?yeuThich&tiep=/yeu-thich";
        }
        KhachHang kh = taiKhoanBUS.khachHangHienTai().orElse(null);
        if (kh == null) {
            ra.addFlashAttribute("loi", "Danh sách yêu thích dành cho tài khoản khách hàng.");
            return "redirect:/";
        }
        model.addAttribute("dsSanPham", yeuThichBUS.danhSach(kh));
        return "khach/yeu-thich";
    }

    @PostMapping("/yeu-thich/{ma}")
    public String doi(@PathVariable Long ma, @RequestParam(required = false) String ve, RedirectAttributes ra) {
        String quayVe = an(ve) ? ve : "/san-pham/" + ma;
        if (taiKhoanBUS.tenDangNhapHienTai().isEmpty()) {
            return "redirect:/dang-nhap?yeuThich&tiep=" + URLEncoder.encode(quayVe, StandardCharsets.UTF_8);
        }
        KhachHang kh = taiKhoanBUS.khachHangHienTai().orElse(null);
        if (kh == null) {
            ra.addFlashAttribute("loi", "Danh sách yêu thích dành cho tài khoản khách hàng.");
            return "redirect:" + quayVe;
        }
        try {
            boolean daThem = yeuThichBUS.doi(kh, ma);
            ra.addFlashAttribute("thongBao", daThem ? "Đã thêm sản phẩm vào danh sách yêu thích." : "Đã bỏ sản phẩm khỏi danh sách yêu thích.");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("thongBao", "Sản phẩm đã có trong danh sách yêu thích.");
        }
        return "redirect:" + quayVe;
    }

    private static boolean an(String ve) {
        return ve != null && ve.startsWith("/") && !ve.startsWith("//") && !ve.contains("\\") && !ve.contains("\r") && !ve.contains("\n")
                && ve.length() < 400;
    }
}
