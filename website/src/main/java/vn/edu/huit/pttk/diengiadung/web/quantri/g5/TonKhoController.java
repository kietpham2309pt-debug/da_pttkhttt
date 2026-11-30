package vn.edu.huit.pttk.diengiadung.web.quantri.g5;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g5.KiemKeBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g5.NhaCungCapBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g5.TonKhoBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

@Controller
@RequestMapping("/quan-tri/kho/ton-kho")
public class TonKhoController {

    private final TonKhoBUS tonKhoBUS;
    private final KiemKeBUS kiemKeBUS;
    private final NhaCungCapBUS nhaCungCapBUS;
    private final QuyenG5 quyen;

    public TonKhoController(TonKhoBUS tonKhoBUS, KiemKeBUS kiemKeBUS, NhaCungCapBUS nhaCungCapBUS, QuyenG5 quyen) {
        this.tonKhoBUS = tonKhoBUS;
        this.kiemKeBUS = kiemKeBUS;
        this.nhaCungCapBUS = nhaCungCapBUS;
        this.quyen = quyen;
    }

    private void moTrang(Model model, Map<Long, String> soDem, Map<Long, String> mucMoi, Integer trang) {
        List<TonKhoBUS.DongTon> ton = tonKhoBUS.tonTheoMau();
        model.addAttribute("ton", ton);
        model.addAttribute("cacTrangThai", TrangThaiSerial.values());
        model.addAttribute("soDuoi", ton.stream().filter(TonKhoBUS.DongTon::duoiToiThieu).count());
        model.addAttribute("tongTrongKho", ton.stream().mapToLong(TonKhoBUS.DongTon::trongKho).sum());
        model.addAttribute("soDem", soDem);
        model.addAttribute("mucMoi", mucMoi);
        model.addAttribute("nccTheoMau", nhaCungCapBUS.nccTheoMau());
        model.addAttribute("phien", kiemKeBUS.trang(trang));
    }

    @GetMapping
    public String xem(@RequestParam(required = false) Integer trang, Model model) {
        moTrang(model, Map.of(), Map.of(), trang);
        return "quan-tri/g5/ton-kho";
    }

    private static Map<Long, String> docTheoTienTo(MultiValueMap<String, String> p, String tienTo) {
        Map<Long, String> kq = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> e : p.entrySet()) {
            if (e.getKey().startsWith(tienTo) && !e.getValue().isEmpty()) {
                try {
                    kq.put(Long.parseLong(e.getKey().substring(tienTo.length())), e.getValue().get(0));
                } catch (NumberFormatException ex) {
                    continue;
                }
            }
        }
        return kq;
    }

    @PostMapping("/muc-toi-thieu")
    public String mucToiThieu(@RequestParam MultiValueMap<String, String> p, Model model, RedirectAttributes ra) {
        quyen.batBuoc("THU_KHO", "QUAN_LY");
        Map<Long, String> muc = docTheoTienTo(p, "min_");
        try {
            int doi = tonKhoBUS.capNhatToiThieu(muc);
            ra.addFlashAttribute("thongBao", doi == 0 ? "Mức tồn tối thiểu không thay đổi." : "Đã lưu mức tồn tối thiểu mới cho " + doi + " mẫu máy.");
            return "redirect:/quan-tri/kho/ton-kho";
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            moTrang(model, docTheoTienTo(p, "dem_"), muc, null);
            return "quan-tri/g5/ton-kho";
        }
    }

    @PostMapping("/kiem-ke")
    public String kiemKe(@RequestParam MultiValueMap<String, String> p, Model model, RedirectAttributes ra) {
        NhanVien nv = quyen.batBuoc("THU_KHO");
        Map<Long, String> soDem = docTheoTienTo(p, "dem_");
        try {
            Long ma = kiemKeBUS.lapPhien(soDem, p.getFirst("ghiChu"), nv);
            KiemKeBUS.PhienXem x = kiemKeBUS.xem(ma);
            long lech = x.soMauLech();
            ra.addFlashAttribute("thongBao", lech == 0
                    ? "Đã lưu phiên kiểm kê #" + ma + ". Kiểm kê khớp: số đếm thực tế bằng số Trong kho ở mọi mẫu đã đếm."
                    : "Đã lưu phiên kiểm kê #" + ma + ". Có " + lech + " mẫu máy lệch; kiểm lại theo serial rồi lập phiếu điều chỉnh hoặc biên bản hao hụt.");
            return "redirect:/quan-tri/kho/ton-kho/kiem-ke/" + ma;
        } catch (LoiNghiepVu e) {
            model.addAttribute("loi", e.getMessage());
            moTrang(model, soDem, docTheoTienTo(p, "min_"), null);
            return "quan-tri/g5/ton-kho";
        }
    }

    @GetMapping("/kiem-ke/{ma}")
    public String phien(@PathVariable Long ma, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("x", kiemKeBUS.xem(ma));
            return "quan-tri/g5/kiem-ke-chi-tiet";
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
            return "redirect:/quan-tri/kho/ton-kho";
        }
    }

    @PostMapping("/kiem-ke/{ma}/hao-hut")
    public String haoHut(@PathVariable Long ma, @RequestParam Long maSanPham, @RequestParam(required = false) List<String> serial,
                         @RequestParam(required = false) String lyDo, RedirectAttributes ra) {
        NhanVien nv = quyen.batBuoc("THU_KHO", "QUAN_LY");
        try {
            Long so = kiemKeBUS.lapBienBanHaoHut(ma, maSanPham, serial, lyDo, nv);
            ra.addFlashAttribute("thongBao", "Đã lập biên bản hao hụt #" + so + "; các máy đã chọn chuyển Đã loại khỏi kho.");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/quan-tri/kho/ton-kho/kiem-ke/" + ma;
    }

    @GetMapping("/kiem-ke/{ma}.csv")
    public ResponseEntity<byte[]> taiCsv(@PathVariable Long ma) {
        KiemKeBUS.PhienXem x;
        try {
            x = kiemKeBUS.xem(ma);
        } catch (LoiNghiepVu e) {
            return ResponseEntity.badRequest().contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                    .body(e.getMessage().getBytes(StandardCharsets.UTF_8));
        }
        StringBuilder sb = new StringBuilder("﻿Phiên kiểm kê #" + ma + " lúc "
                + x.phien().getThoiDiem().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ", người lập: "
                + csv(x.phien().getNguoiLap().getHoTen()) + "\r\n");
        sb.append("Mã,Tên sản phẩm,Model,Trong kho (hệ thống),Đếm thực tế,Chênh lệch\r\n");
        for (KiemKeBUS.DongKiemKeXem d : x.dong()) {
            sb.append(d.dong().getSanPham().getMaSanPham()).append(',')
                    .append(csv(d.dong().getSanPham().getTenSanPham())).append(',')
                    .append(csv(d.dong().getSanPham().getModel())).append(',')
                    .append(d.dong().getSoHeThong()).append(',')
                    .append(d.dong().getSoThucTe()).append(',')
                    .append(d.chenhLech()).append("\r\n");
        }
        String ten = "kiem-ke-" + ma + "-" + x.phien().getThoiDiem().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + ten + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String csv(String s) {
        if (s == null) {
            return "";
        }
        return s.contains(",") || s.contains("\"") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
