package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuBaoHanh;

public record BaoCaoTonKho(LocalDate tuNgay, LocalDate denNgay, String maDanhMuc, String tenDanhMuc, List<Dong> dong, Dong tong,
                           List<PhieuBaoHanh> baoHanh, String ghiChu, LocalDateTime thoiDiemLap) {

    public record Dong(String model, String tenSanPham, String danhMuc, String trangThai, long tonDau, long nhapMoi, long nhapLai,
                       long xuat, long tonCuoi, int tonToiThieu, boolean duoiToiThieu) {
    }

    public boolean coDuLieu() {
        return !dong.isEmpty();
    }

    public long soMauDuoiToiThieu() {
        return dong.stream().filter(Dong::duoiToiThieu).count();
    }
}
