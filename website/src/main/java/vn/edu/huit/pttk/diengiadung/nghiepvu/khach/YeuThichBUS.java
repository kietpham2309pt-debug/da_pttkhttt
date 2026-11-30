package vn.edu.huit.pttk.diengiadung.nghiepvu.khach;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.KhachHangTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.SanPhamTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.YeuThichTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.YeuThich;

@Service
public class YeuThichBUS {

    public static final int SO_TOI_DA = 100;

    private final YeuThichTruyVanKhach yeuThichTV;
    private final SanPhamTruyVanKhach sanPhamTV;
    private final KhachHangTruyVanKhach khachTV;
    private final GiaBUS giaBUS;

    public YeuThichBUS(YeuThichTruyVanKhach yeuThichTV, SanPhamTruyVanKhach sanPhamTV, KhachHangTruyVanKhach khachTV, GiaBUS giaBUS) {
        this.yeuThichTV = yeuThichTV;
        this.sanPhamTV = sanPhamTV;
        this.khachTV = khachTV;
        this.giaBUS = giaBUS;
    }

    @Transactional(readOnly = true)
    public Set<Long> maDaThich(KhachHang kh) {
        return kh == null ? Set.of() : new LinkedHashSet<>(yeuThichTV.maSanPhamCuaKhach(kh.getMaKhachHang()));
    }

    @Transactional(readOnly = true)
    public List<TheSanPham> danhSach(KhachHang kh) {
        return giaBUS.dongThe(yeuThichTV.sanPhamCuaKhach(kh.getMaKhachHang()));
    }

    @Transactional
    public boolean doi(KhachHang kh, Long maSanPham) {
        SanPham sp = sanPhamTV.findById(maSanPham).orElse(null);
        if (sp == null || sp.getTrangThai() == TrangThaiSanPham.CHUA_MO_BAN) {
            throw new LoiNghiepVu("Không tìm thấy sản phẩm.");
        }
        if (yeuThichTV.bo(kh.getMaKhachHang(), maSanPham) > 0) {
            return false;
        }
        if (yeuThichTV.maSanPhamCuaKhach(kh.getMaKhachHang()).size() >= SO_TOI_DA) {
            throw new LoiNghiepVu("Danh sách yêu thích đã đủ " + SO_TOI_DA + " sản phẩm, bạn bỏ bớt rồi thêm lại.");
        }
        YeuThich yt = new YeuThich();
        yt.setKhachHang(khachTV.findById(kh.getMaKhachHang()).orElseThrow());
        yt.setSanPham(sp);
        yt.setNgayThem(LocalDateTime.now());
        yeuThichTV.save(yt);
        return true;
    }
}
