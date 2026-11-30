package vn.edu.huit.pttk.diengiadung.web.khach;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.khach.TuHuyDonQuaHan;
import vn.edu.huit.pttk.diengiadung.nghiepvu.khach.YeuThichBUS;

@ControllerAdvice(basePackageClasses = ThongTinKhach.class)
public class ThongTinKhach {

    private final TaiKhoanBUS taiKhoanBUS;
    private final YeuThichBUS yeuThichBUS;
    private final TuHuyDonQuaHan tuHuy;

    public ThongTinKhach(TaiKhoanBUS taiKhoanBUS, YeuThichBUS yeuThichBUS, TuHuyDonQuaHan tuHuy) {
        this.taiKhoanBUS = taiKhoanBUS;
        this.yeuThichBUS = yeuThichBUS;
        this.tuHuy = tuHuy;
    }

    @ModelAttribute("dsYeuThich")
    public Set<Long> dsYeuThich() {
        if (!taiKhoanBUS.coVai("KHACH_HANG")) {
            return Set.of();
        }
        try {
            return taiKhoanBUS.khachHangHienTai().map(yeuThichBUS::maDaThich).orElse(Set.of());
        } catch (RuntimeException e) {
            return Set.of();
        }
    }

    @ModelAttribute("duongDanHienTai")
    public String duongDanHienTai(HttpServletRequest req) {
        String q = req.getQueryString();
        return req.getRequestURI() + (q == null || q.isEmpty() ? "" : "?" + q);
    }

    @ModelAttribute("soGioTuHuy")
    public long soGioTuHuy() {
        return tuHuy.getSoGio();
    }
}
