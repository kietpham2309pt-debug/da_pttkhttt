package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public class KetQuaPhanTrang<T> {

    public static final int SO_DONG_MAC_DINH = 10;
    private static final int SO_NUT_TOI_DA = 5;

    private final List<T> danhSach;
    private final int trangHienTai;
    private final int soTrang;
    private final long tongSo;
    private final int soDongMoiTrang;

    public KetQuaPhanTrang(List<T> danhSach, int trangHienTai, int soTrang, long tongSo, int soDongMoiTrang) {
        this.danhSach = danhSach;
        this.trangHienTai = trangHienTai;
        this.soTrang = soTrang;
        this.tongSo = tongSo;
        this.soDongMoiTrang = soDongMoiTrang;
    }

    public static <T> KetQuaPhanTrang<T> tu(Page<T> trang) {
        return new KetQuaPhanTrang<>(trang.getContent(), trang.getNumber() + 1, trang.getTotalPages(), trang.getTotalElements(),
                trang.getSize());
    }

    public static <A, B> KetQuaPhanTrang<B> tu(Page<A> trang, Function<List<A>, List<B>> doi) {
        return new KetQuaPhanTrang<>(doi.apply(trang.getContent()), trang.getNumber() + 1, trang.getTotalPages(),
                trang.getTotalElements(), trang.getSize());
    }

    public static Pageable yeuCau(Integer trang) {
        return yeuCau(trang, SO_DONG_MAC_DINH);
    }

    public static Pageable yeuCau(Integer trang, int soDong) {
        int t = trang == null || trang < 1 ? 0 : trang - 1;
        return PageRequest.of(t, soDong);
    }

    public List<T> getDanhSach() {
        return danhSach;
    }

    public int getTrangHienTai() {
        return trangHienTai;
    }

    public int getSoTrang() {
        return soTrang;
    }

    public long getTongSo() {
        return tongSo;
    }

    public boolean isTrong() {
        return danhSach.isEmpty();
    }

    public boolean isCoTrangTruoc() {
        return trangHienTai > 1;
    }

    public boolean isCoTrangSau() {
        return trangHienTai < soTrang;
    }

    public long getTuDong() {
        return tongSo == 0 ? 0 : (long) (trangHienTai - 1) * soDongMoiTrang + 1;
    }

    public long getDenDong() {
        return Math.min(tongSo, (long) (trangHienTai - 1) * soDongMoiTrang + danhSach.size());
    }

    public List<Integer> getDanhSachSoTrang() {
        int batDau = Math.max(1, trangHienTai - SO_NUT_TOI_DA / 2);
        int ketThuc = Math.min(soTrang, batDau + SO_NUT_TOI_DA - 1);
        batDau = Math.max(1, ketThuc - SO_NUT_TOI_DA + 1);
        List<Integer> kq = new ArrayList<>();
        for (int so = batDau; so <= ketThuc; so++) {
            kq.add(so);
        }
        return kq;
    }
}
