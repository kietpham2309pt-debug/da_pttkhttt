package vn.edu.huit.pttk.diengiadung.web.quantri.g4;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g4.BangGiaLapDatBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g4.G4Chung;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g4.GiaoHangBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g4.PhanCongForm;
import vn.edu.huit.pttk.diengiadung.thucthe.BangGiaLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiMucLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiViecGiao;

@Controller
@RequestMapping("/quan-tri/giao-hang")
public class GiaoHangController {

    private static final Logger LOG = LoggerFactory.getLogger(GiaoHangController.class);

    private static final String TIEN_TO_SO_LUONG = "sl_";

    private final GiaoHangBUS giaoBUS;
    private final BangGiaLapDatBUS bangGiaBUS;
    private final TaiKhoanBUS taiKhoanBUS;

    public GiaoHangController(GiaoHangBUS giaoBUS, BangGiaLapDatBUS bangGiaBUS, TaiKhoanBUS taiKhoanBUS) {
        this.giaoBUS = giaoBUS;
        this.bangGiaBUS = bangGiaBUS;
        this.taiKhoanBUS = taiKhoanBUS;
    }

    private void batBuocQuanLy() {
        if (!taiKhoanBUS.coVai("QUAN_LY")) {
            throw new AccessDeniedException("Chỉ quản lý cửa hàng làm việc này");
        }
    }

    @GetMapping
    public String trangChinh(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                             @RequestParam(required = false) Long nv, Model model) {
        LocalDate n = ngay == null ? LocalDate.now() : ngay;
        boolean quanLy = taiKhoanBUS.coVai("QUAN_LY");
        boolean giaoHang = taiKhoanBUS.coVai("NV_GIAO_HANG");
        boolean banHang = taiKhoanBUS.coVai("NV_BAN_HANG");
        model.addAttribute("quanLy", quanLy);
        model.addAttribute("giaoHang", giaoHang);
        model.addAttribute("banHang", banHang);
        model.addAttribute("ngay", n);
        model.addAttribute("nv", nv);
        model.addAttribute("dsNhanVien", giaoBUS.nhanVienGiaoHang());
        model.addAttribute("lich", giaoBUS.lich(n, nv));
        if (quanLy) {
            model.addAttribute("donCho", giaoBUS.donChoPhanCong());
        }
        if (giaoHang) {
            model.addAttribute("nvHienTai", taiKhoanBUS.nhanVienHienTai().map(x -> x.getMaNhanVien()).orElse(null));
            model.addAttribute("viecCuaToi", giaoBUS.viecCuaToi());
            model.addAttribute("viecDaXong", giaoBUS.viecDaXongCuaToi());
        }
        if (banHang) {
            model.addAttribute("vanChuyen", giaoBUS.vanChuyenDangCho());
        }
        return "quan-tri/g4/giao-hang";
    }

    private String hienForm(PhanCongForm f, Model model) {
        model.addAttribute("f", f);
        model.addAttribute("don", giaoBUS.donDayDu(f.getMaDon()));
        model.addAttribute("phieuCu", giaoBUS.phieuCuaDon(f.getMaDon()));
        model.addAttribute("dsNhanVien", giaoBUS.nhanVienGiaoHang());
        model.addAttribute("dsLoai", LoaiViecGiao.values());
        model.addAttribute("lichSuDoiLich", giaoBUS.lichSuDoiLich(f.getMaPhieu()));
        if (f.getNgayHen() != null) {
            model.addAttribute("lichNgay", giaoBUS.lich(f.getNgayHen(), null));
        }
        return "quan-tri/g4/phan-cong";
    }

    @GetMapping("/phan-cong")
    public String formPhanCong(@RequestParam Long don, Model model, RedirectAttributes ra) {
        batBuocQuanLy();
        try {
            return hienForm(giaoBUS.formMoi(don), model);
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/giao-hang";
        }
    }

    @GetMapping("/phieu/{ma}/doi-lich")
    public String formDoiLich(@PathVariable Long ma, Model model, RedirectAttributes ra) {
        batBuocQuanLy();
        try {
            return hienForm(giaoBUS.formSua(ma), model);
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/giao-hang/phieu/" + ma;
        }
    }

    @PostMapping("/phan-cong")
    public String phanCong(@ModelAttribute PhanCongForm f, BindingResult loiNhap, Model model, RedirectAttributes ra) {
        batBuocQuanLy();
        if (f.getMaDon() == null) {
            ra.addFlashAttribute("loi", "Chưa chọn đơn để phân công");
            return "redirect:/quan-tri/giao-hang";
        }
        try {
            GiaoHangBUS.KetQuaPhanCong kq = giaoBUS.phanCong(f);
            if (!kq.daLuu()) {
                model.addAttribute("kq", kq);
                return hienForm(f, model);
            }
            String tb = (f.getMaPhieu() == null ? "Đã lưu lịch phiếu PG" : "Đã đổi lịch phiếu PG") + kq.maPhieu()
                    + " cho đơn " + G4Chung.maDon(f.getMaDon()) + ".";
            if (!kq.trung().isEmpty()) {
                tb += " Lưu khi trùng giờ, đã ghi lý do.";
            }
            ra.addFlashAttribute("thongBao", tb);
            return "redirect:/quan-tri/giao-hang?ngay=" + f.getNgayHen();
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            return hienForm(f, model);
        }
    }

    @GetMapping("/phieu/{ma}")
    public String chiTietPhieu(@PathVariable Long ma, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("ct", giaoBUS.chiTietPhieu(ma));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/giao-hang";
        }
        model.addAttribute("quanLy", taiKhoanBUS.coVai("QUAN_LY"));
        return "quan-tri/g4/phieu-giao";
    }

    @GetMapping("/phieu/{ma}/in")
    public String inPhieu(@PathVariable Long ma, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("pi", giaoBUS.phieuIn(ma));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/giao-hang/phieu/" + ma;
        }
        model.addAttribute("lien", List.of("Liên 1: cửa hàng lưu", "Liên 2: giao khách hàng"));
        return "quan-tri/g4/phieu-giao-in";
    }

    private static Map<Long, Integer> soLuongMuc(Map<String, String> thamSo) {
        Map<Long, Integer> kq = new HashMap<>();
        for (Map.Entry<String, String> e : thamSo.entrySet()) {
            if (!e.getKey().startsWith(TIEN_TO_SO_LUONG)) {
                continue;
            }
            String v = e.getValue() == null ? "" : e.getValue().trim();
            if (v.isEmpty()) {
                continue;
            }
            try {
                kq.put(Long.parseLong(e.getKey().substring(TIEN_TO_SO_LUONG.length())), Integer.parseInt(v));
            } catch (NumberFormatException ex) {
                throw new LoiNghiepVu("Số lượng công lắp, vật tư phải là số nguyên");
            }
        }
        return kq;
    }

    @PostMapping("/phieu/{ma}/bien-ban")
    public String bienBan(@PathVariable Long ma, @RequestParam(required = false) String ketQuaChayThu,
                          @RequestParam(required = false) String tinhTrangCongTrinh, @RequestParam(required = false) String phatSinh,
                          @RequestParam(required = false) Long phiPhatSinh, @RequestParam(required = false) List<String> serialLap,
                          @RequestParam(defaultValue = "false") boolean khachDaKy, @RequestParam Map<String, String> thamSo,
                          RedirectAttributes ra) {
        try {
            giaoBUS.luuBienBan(ma, ketQuaChayThu, tinhTrangCongTrinh, phatSinh, soLuongMuc(thamSo), serialLap, phiPhatSinh, khachDaKy);
            ra.addFlashAttribute("thongBao", "Đã lưu biên bản lắp đặt" + (khachDaKy ? " (khách đã ký)." : ". Khách chưa ký: chưa báo hoàn thành được."));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Lỗi lưu biên bản lắp đặt", e);
            ra.addFlashAttribute("loi", "Chưa lưu được, thử lại");
        }
        return "redirect:/quan-tri/giao-hang/phieu/" + ma;
    }

    @PostMapping("/phieu/{ma}/may-loi")
    public String mayLoi(@PathVariable Long ma, @RequestParam(required = false) String soSerial,
                         @RequestParam(required = false) String moTaLoi, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("thongBao", giaoBUS.mayLoiKhiChayThu(ma, soSerial, moTaLoi));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Lỗi ghi máy lỗi khi chạy thử", e);
            ra.addFlashAttribute("loi", "Chưa lưu được, thử lại");
        }
        return "redirect:/quan-tri/giao-hang/phieu/" + ma;
    }

    @PostMapping("/phieu/{ma}/khao-sat")
    public String khaoSat(@PathVariable Long ma, @RequestParam(required = false) Boolean sanSangLap,
                          @RequestParam(required = false) String ketQuaKhaoSat, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("thongBao", giaoBUS.ketQuaKhaoSat(ma, sanSangLap, ketQuaKhaoSat));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/quan-tri/giao-hang/phieu/" + ma;
    }

    @GetMapping("/bang-gia")
    public String bangGia(@RequestParam(required = false) Long sua, Model model) {
        List<BangGiaLapDat> ds = bangGiaBUS.tatCa();
        model.addAttribute("ds", ds);
        model.addAttribute("muc", sua == null ? null : ds.stream().filter(b -> b.getMaMuc().equals(sua)).findFirst().orElse(null));
        model.addAttribute("quanLy", taiKhoanBUS.coVai("QUAN_LY"));
        model.addAttribute("dsLoai", LoaiMucLapDat.values());
        model.addAttribute("sua", sua);
        return "quan-tri/g4/bang-gia-lap-dat";
    }

    @PostMapping("/bang-gia")
    public String luuBangGia(@RequestParam(required = false) Long maMuc, @RequestParam(required = false) String tenMuc,
                             @RequestParam(required = false) LoaiMucLapDat loai, @RequestParam(required = false) String donVi,
                             @RequestParam(required = false) Long donGia, @RequestParam(defaultValue = "false") boolean dangDung,
                             RedirectAttributes ra) {
        batBuocQuanLy();
        try {
            ra.addFlashAttribute("thongBao", bangGiaBUS.luu(maMuc, tenMuc, loai, donVi, donGia, dangDung));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/giao-hang/bang-gia" + (maMuc == null ? "" : "?sua=" + maMuc);
        }
        return "redirect:/quan-tri/giao-hang/bang-gia";
    }

    @PostMapping("/phieu/{ma}/da-giao")
    public String daGiao(@PathVariable Long ma, @RequestParam(required = false) Long tienThu, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("thongBao", giaoBUS.daGiao(ma, tienThu));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Lỗi ghi đã giao", e);
            ra.addFlashAttribute("loi", "Chưa lưu được, thử lại");
        }
        return "redirect:/quan-tri/giao-hang/phieu/" + ma;
    }

    @PostMapping("/phieu/{ma}/khong-thanh-cong")
    public String khongThanhCong(@PathVariable Long ma, @RequestParam(required = false) String lyDo,
                                 @RequestParam(defaultValue = "false") boolean henGiaoLai, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("thongBao", giaoBUS.khongThanhCong(ma, lyDo, henGiaoLai));
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/quan-tri/giao-hang/phieu/" + ma;
    }
}
