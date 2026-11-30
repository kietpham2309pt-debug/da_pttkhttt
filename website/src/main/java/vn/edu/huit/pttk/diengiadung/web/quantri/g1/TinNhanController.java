package vn.edu.huit.pttk.diengiadung.web.quantri.g1;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;
import vn.edu.huit.pttk.diengiadung.web.tuvan.KenhTuVan;

@Controller
@RequestMapping("/quan-tri/tin-nhan")
public class TinNhanController {

    private final TuVanBUS bus;
    private final KenhTuVan kenh;

    public TinNhanController(TuVanBUS bus, KenhTuVan kenh) {
        this.bus = bus;
        this.kenh = kenh;
    }

    @GetMapping
    public String trang(@RequestParam(required = false) Long phien, Model model) {
        model.addAttribute("phienDangMo", phien);
        return "quan-tri/g1/tin-nhan";
    }

    @GetMapping("/danh-sach")
    @ResponseBody
    public List<Map<String, Object>> danhSach() {
        return bus.danhSach().stream().map(kenh::phienChoNhanVien).toList();
    }

    @GetMapping("/{ma}/lich-su")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> lichSu(@PathVariable Long ma) {
        try {
            return ResponseEntity.ok(Map.of("phien", kenh.phienChoNhanVien(bus.phien(ma)), "tinNhan", bus.lichSu(ma)));
        } catch (LoiNghiepVu e) {
            return ResponseEntity.status(404).body(Map.of("thongBao", e.getMessage()));
        }
    }
}
