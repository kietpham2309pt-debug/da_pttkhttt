package vn.edu.huit.pttk.diengiadung.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.DuLieuTuVan;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;
import vn.edu.huit.pttk.diengiadung.web.tuvan.BatTayTuVan;

@RestController
@RequestMapping("/tu-van/phien")
public class TuVanKhachController {

    private final TuVanBUS bus;

    public TuVanKhachController(TuVanBUS bus) {
        this.bus = bus;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> xem(HttpServletRequest yc) {
        String ten = BatTayTuVan.tenDangNhap(yc);
        if (ten != null && !bus.laKhachDangDung(ten)) {
            return ResponseEntity.status(403).body(Map.of("thongBao", "Nhân viên dùng trang Tin nhắn tư vấn trong quản trị."));
        }
        Optional<Long> ma = bus.timPhienKhach(ten, ten == null ? BatTayTuVan.docCookie(yc) : null);
        if (ma.isEmpty()) {
            return ResponseEntity.ok(Map.of("coPhien", false));
        }
        return ResponseEntity.ok(noiDung(ma.get()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> tao(HttpServletRequest yc, HttpServletResponse ph) {
        String ten = BatTayTuVan.tenDangNhap(yc);
        if (ten != null && !bus.laKhachDangDung(ten)) {
            return ResponseEntity.status(403).body(Map.of("thongBao", "Nhân viên dùng trang Tin nhắn tư vấn trong quản trị."));
        }
        String maKhach = null;
        if (ten == null) {
            maKhach = BatTayTuVan.docCookie(yc);
            if (maKhach == null) {
                maKhach = UUID.randomUUID().toString();
            }
            ResponseCookie c = ResponseCookie.from(BatTayTuVan.COOKIE_KHACH, maKhach).httpOnly(true).sameSite("Lax").path("/")
                    .maxAge(Duration.ofDays(30)).build();
            ph.addHeader(HttpHeaders.SET_COOKIE, c.toString());
        }
        return ResponseEntity.ok(noiDung(bus.layHoacTaoPhienKhach(ten, maKhach)));
    }

    private Map<String, Object> noiDung(Long ma) {
        DuLieuTuVan.Phien p = bus.phien(ma);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("coPhien", true);
        m.put("phien", new DuLieuTuVan.PhienKhach(p.ma(), p.trangThai(), p.tenTrangThai(), p.tenNhanVien(), p.chuaDocKhach()));
        m.put("tinNhan", bus.lichSu(ma));
        return m;
    }
}
