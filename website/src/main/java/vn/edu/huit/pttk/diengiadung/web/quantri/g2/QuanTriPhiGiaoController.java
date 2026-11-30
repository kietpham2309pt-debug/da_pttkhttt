package vn.edu.huit.pttk.diengiadung.web.quantri.g2;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.LoiNhapLieu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g2.QuanTriPhiGiaoBUS;

@Controller
@RequestMapping("/quan-tri/khuyen-mai/phi-giao")
public class QuanTriPhiGiaoController {

    private final QuanTriPhiGiaoBUS bus;

    public QuanTriPhiGiaoController(QuanTriPhiGiaoBUS bus) {
        this.bus = bus;
    }

    @GetMapping
    public String xem(Model model) {
        model.addAttribute("dsKhuVuc", bus.danhSach());
        model.addAttribute("loiO", new HashMap<String, String>());
        model.addAttribute("nhap", new HashMap<String, String>());
        return "quan-tri/g2/phi-giao";
    }

    @PostMapping
    public String luu(@RequestParam Map<String, String> thamSo, Model model, RedirectAttributes ra) {
        Map<String, String> phi = new HashMap<>();
        Map<String, String> mien = new HashMap<>();
        thamSo.forEach((k, v) -> {
            if (k.startsWith("phi-")) {
                phi.put(k.substring(4), v);
            } else if (k.startsWith("mien-")) {
                mien.put(k.substring(5), v);
            }
        });
        try {
            bus.luu(phi, mien);
            ra.addFlashAttribute("thongBao", "Đã lưu bảng phí giao hàng. Đơn đặt từ bây giờ tính theo mức mới, đơn đã đặt giữ nguyên phí lúc đặt.");
            return "redirect:/quan-tri/khuyen-mai/phi-giao";
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            model.addAttribute("loiO", e instanceof LoiNhapLieu l ? l.getLoiO() : new HashMap<String, String>());
            model.addAttribute("nhap", thamSo);
            model.addAttribute("dsKhuVuc", bus.danhSach());
            return "quan-tri/g2/phi-giao";
        }
    }
}
