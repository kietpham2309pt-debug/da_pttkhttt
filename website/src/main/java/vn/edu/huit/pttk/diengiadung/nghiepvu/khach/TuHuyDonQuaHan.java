package vn.edu.huit.pttk.diengiadung.nghiepvu.khach;

import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.DonHangTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.PhuongThucThanhToan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiThanhToan;

@Component
public class TuHuyDonQuaHan {

    private static final Logger NHAT_KY = LoggerFactory.getLogger(TuHuyDonQuaHan.class);

    private final DonHangTruyVanKhach donHangTV;
    private final DonHangKhachBUS donHangKhachBUS;
    private final long soGio;

    public TuHuyDonQuaHan(DonHangTruyVanKhach donHangTV, DonHangKhachBUS donHangKhachBUS,
                          @Value("${cuahang.tu-huy.sau-gio:24}") long soGio) {
        this.donHangTV = donHangTV;
        this.donHangKhachBUS = donHangKhachBUS;
        this.soGio = Math.max(1, soGio);
    }

    public long getSoGio() {
        return soGio;
    }

    public LocalDateTime hanThanhToan(DonHang don) {
        if (don == null || don.getTrangThai() != TrangThaiDonHang.CHO_XAC_NHAN
                || don.getPhuongThucThanhToan() != PhuongThucThanhToan.CONG_THANH_TOAN
                || don.getTrangThaiThanhToan() != TrangThaiThanhToan.CHUA_THANH_TOAN) {
            return null;
        }
        return don.getNgayDat().plusHours(soGio);
    }

    @Scheduled(initialDelayString = "${cuahang.tu-huy.tre-ms:60000}", fixedDelayString = "${cuahang.tu-huy.chu-ky-ms:600000}")
    public void chay() {
        huyDonQuaHan(LocalDateTime.now().minusHours(soGio));
    }

    public int huyDonQuaHan(LocalDateTime moc) {
        List<Long> quaHan = donHangTV.quaHanThanhToan(TrangThaiDonHang.CHO_XAC_NHAN, PhuongThucThanhToan.CONG_THANH_TOAN,
                TrangThaiThanhToan.CHUA_THANH_TOAN, moc);
        int daHuy = 0;
        for (Long ma : quaHan) {
            try {
                if (donHangKhachBUS.tuHuyQuaHan(ma, moc, soGio)) {
                    daHuy++;
                }
            } catch (RuntimeException e) {
                NHAT_KY.warn("Bỏ qua đơn {} khi tự huỷ: {}", ma, e.getMessage());
            }
        }
        if (!quaHan.isEmpty()) {
            NHAT_KY.info("Tự huỷ đơn thanh toán trực tuyến quá {} giờ: {} đơn quá hạn, đã huỷ {} đơn", soGio, quaHan.size(), daHuy);
        }
        return daHuy;
    }
}
