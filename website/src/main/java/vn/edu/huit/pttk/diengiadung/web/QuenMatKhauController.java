package vn.edu.huit.pttk.diengiadung.web;

import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.time.Instant;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.QuenMatKhauBUS;

@Controller
@RequestMapping("/quen-mat-khau")
public class QuenMatKhauController {

    private static final String PHIEU = "phieuDatLaiMatKhau";
    private static final String DEM_SAI = "demSaiQuenMatKhau";

    private final QuenMatKhauBUS bus;

    public QuenMatKhauController(QuenMatKhauBUS bus) {
        this.bus = bus;
    }

    private record PhieuDatLai(Long maTaiKhoan, Instant hetHan) implements Serializable {
    }

    @GetMapping
    public String bieuMau() {
        return "quen-mat-khau";
    }

    @PostMapping
    public String xacMinh(@RequestParam(defaultValue = "") String tenDangNhap, @RequestParam(defaultValue = "") String lienHe,
                          HttpSession phien, Model model) {
        int daSai = phien.getAttribute(DEM_SAI) instanceof Integer so ? so : 0;
        model.addAttribute("tenDangNhap", tenDangNhap);
        model.addAttribute("lienHe", lienHe);
        if (daSai >= QuenMatKhauBUS.SO_LAN_SAI_TOI_DA) {
            model.addAttribute("loi", "Bạn đã xác minh sai " + QuenMatKhauBUS.SO_LAN_SAI_TOI_DA
                    + " lần. Gọi 0339 999 999 để cửa hàng hỗ trợ đặt lại mật khẩu.");
            return "quen-mat-khau";
        }
        try {
            Long ma = bus.xacMinh(tenDangNhap, lienHe);
            phien.removeAttribute(DEM_SAI);
            phien.setAttribute(PHIEU, new PhieuDatLai(ma, Instant.now().plusSeconds(QuenMatKhauBUS.PHUT_HIEU_LUC_PHIEU * 60L)));
            return "redirect:/quen-mat-khau/dat-lai";
        } catch (LoiNghiepVu e) {
            phien.setAttribute(DEM_SAI, daSai + 1);
            model.addAttribute("loi", e.getMessage());
            return "quen-mat-khau";
        }
    }

    @GetMapping("/dat-lai")
    public String bieuMauDatLai(HttpSession phien, Model model, RedirectAttributes ra) {
        if (layPhieu(phien) == null) {
            ra.addFlashAttribute("loi", "Phiếu đặt lại mật khẩu đã hết hạn hoặc chưa xác minh, mời xác minh lại.");
            return "redirect:/quen-mat-khau";
        }
        model.addAttribute("phutHieuLuc", QuenMatKhauBUS.PHUT_HIEU_LUC_PHIEU);
        return "dat-lai-mat-khau";
    }

    @PostMapping("/dat-lai")
    public String datLai(@RequestParam(defaultValue = "") String matKhauMoi, @RequestParam(defaultValue = "") String nhapLai,
                         HttpSession phien, Model model, RedirectAttributes ra) {
        PhieuDatLai phieu = layPhieu(phien);
        if (phieu == null) {
            ra.addFlashAttribute("loi", "Phiếu đặt lại mật khẩu đã hết hạn hoặc chưa xác minh, mời xác minh lại.");
            return "redirect:/quen-mat-khau";
        }
        try {
            bus.datLai(phieu.maTaiKhoan(), matKhauMoi, nhapLai);
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            model.addAttribute("phutHieuLuc", QuenMatKhauBUS.PHUT_HIEU_LUC_PHIEU);
            return "dat-lai-mat-khau";
        }
        phien.removeAttribute(PHIEU);
        return "redirect:/dang-nhap?daDatLai";
    }

    private PhieuDatLai layPhieu(HttpSession phien) {
        if (phien.getAttribute(PHIEU) instanceof PhieuDatLai p && p.hetHan().isAfter(Instant.now())) {
            return p;
        }
        phien.removeAttribute(PHIEU);
        return null;
    }
}
