package vn.edu.huit.pttk.diengiadung.web.quantri.g5;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g5.NhaCungCapBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.NhaCungCap;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;

@Controller
@RequestMapping("/quan-tri/kho/nha-cung-cap")
public class NhaCungCapController {

    private final NhaCungCapBUS nhaCungCapBUS;
    private final QuyenG5 quyen;

    public NhaCungCapController(NhaCungCapBUS nhaCungCapBUS, QuyenG5 quyen) {
        this.nhaCungCapBUS = nhaCungCapBUS;
        this.quyen = quyen;
    }

    @GetMapping
    public String danhSach(@RequestParam(required = false) Integer trang, Model model) {
        model.addAttribute("kq", nhaCungCapBUS.trang(trang));
        return "quan-tri/g5/nha-cung-cap";
    }

    private void moForm(Model model, NhaCungCap ncc, Set<Long> mauChon) {
        model.addAttribute("ncc", ncc);
        model.addAttribute("dsMau", nhaCungCapBUS.tatCaMau());
        model.addAttribute("mauChon", mauChon);
        model.addAttribute("nccTheoMau", nhaCungCapBUS.nccTheoMau());
        model.addAttribute("toiDa", NhaCungCapBUS.SO_NCC_TOI_DA_MOI_MAU);
    }

    @GetMapping("/them")
    public String them(Model model) {
        moForm(model, new NhaCungCap(), Set.of());
        return "quan-tri/g5/nha-cung-cap-form";
    }

    @GetMapping("/{ma}/sua")
    public String sua(@PathVariable Long ma, Model model, RedirectAttributes ra) {
        try {
            NhaCungCap n = nhaCungCapBUS.kemMauMay(ma);
            Set<Long> chon = new LinkedHashSet<>();
            for (SanPham sp : n.getSanPham()) {
                chon.add(sp.getMaSanPham());
            }
            moForm(model, n, chon);
            return "quan-tri/g5/nha-cung-cap-form";
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/kho/nha-cung-cap";
        }
    }

    @PostMapping("/luu")
    public String luu(@RequestParam(required = false) Long ma, @RequestParam String tenNhaCungCap,
                      @RequestParam String soDienThoai, @RequestParam(required = false) String email,
                      @RequestParam(required = false) String diaChi, @RequestParam(required = false) List<Long> maSanPham,
                      Model model, RedirectAttributes ra) {
        NhanVien nv = quyen.batBuoc("THU_KHO", "QUAN_LY");
        try {
            NhaCungCap n = nhaCungCapBUS.luu(ma, tenNhaCungCap, soDienThoai, email, diaChi, maSanPham, nv);
            ra.addFlashAttribute("thongBao", (ma == null ? "Đã thêm" : "Đã cập nhật") + " nhà cung cấp \"" + n.getTenNhaCungCap() + "\".");
            return "redirect:/quan-tri/kho/nha-cung-cap";
        } catch (LoiNghiepVu e) {
            NhaCungCap n = new NhaCungCap();
            n.setMaNhaCungCap(ma);
            n.setTenNhaCungCap(tenNhaCungCap);
            n.setSoDienThoai(soDienThoai);
            n.setEmail(email);
            n.setDiaChi(diaChi);
            moForm(model, n, new LinkedHashSet<>(maSanPham == null ? List.of() : maSanPham));
            model.addAttribute("loi", e.getMessage());
            return "quan-tri/g5/nha-cung-cap-form";
        }
    }

    @PostMapping("/{ma}/ngung")
    public String ngung(@PathVariable Long ma, RedirectAttributes ra) {
        return doiHopTac(ma, false, ra);
    }

    @PostMapping("/{ma}/hop-tac")
    public String hopTac(@PathVariable Long ma, RedirectAttributes ra) {
        return doiHopTac(ma, true, ra);
    }

    private String doiHopTac(Long ma, boolean co, RedirectAttributes ra) {
        NhanVien nv = quyen.batBuoc("THU_KHO", "QUAN_LY");
        try {
            nhaCungCapBUS.doiHopTac(ma, co, nv);
            ra.addFlashAttribute("thongBao", co ? "Đã hợp tác lại với nhà cung cấp." : "Đã chuyển nhà cung cấp sang ngừng hợp tác; không lập đơn đặt hàng mới với nhà cung cấp này.");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/quan-tri/kho/nha-cung-cap";
    }

    @PostMapping("/{ma}/xoa")
    public String xoa(@PathVariable Long ma, RedirectAttributes ra) {
        quyen.batBuoc("THU_KHO", "QUAN_LY");
        try {
            nhaCungCapBUS.xoa(ma);
            ra.addFlashAttribute("thongBao", "Đã xoá nhà cung cấp.");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/quan-tri/kho/nha-cung-cap";
    }
}
