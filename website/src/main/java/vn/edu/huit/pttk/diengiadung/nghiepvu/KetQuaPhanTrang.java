package vn.edu.huit.pttk.diengiadung.nghiepvu;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;

public class KetQuaPhanTrang<T> {

    public static final int KICH_THUOC_MAC_DINH = 10;
    private static final int SO_NUT_TRANG_TOI_DA = 5;

    private final List<T> danhSach;
    private final int trangHienTai;
    private final int soTrang;
    private final long tongSo;
    private final int kichThuoc;

    public KetQuaPhanTrang(Page<T> trangDuLieu) {
        this.danhSach = trangDuLieu.getContent();
        this.trangHienTai = trangDuLieu.getNumber() + 1;
        this.soTrang = Math.max(1, trangDuLieu.getTotalPages());
        this.tongSo = trangDuLieu.getTotalElements();
        this.kichThuoc = trangDuLieu.getSize();
    }

    private KetQuaPhanTrang(List<T> danhSach, int trangHienTai, int soTrang, long tongSo, int kichThuoc) {
        this.danhSach = danhSach;
        this.trangHienTai = trangHienTai;
        this.soTrang = soTrang;
        this.tongSo = tongSo;
        this.kichThuoc = kichThuoc;
    }

    public static <T> KetQuaPhanTrang<T> tuDanhSach(List<T> tatCa, Integer trang, int kichThuoc) {
        int kt = Math.max(1, kichThuoc);
        int soTrang = Math.max(1, (tatCa.size() + kt - 1) / kt);
        int t = trang == null ? 1 : Math.min(Math.max(1, trang), soTrang);
        int dau = (t - 1) * kt;
        int cuoi = Math.min(tatCa.size(), dau + kt);
        return new KetQuaPhanTrang<>(List.copyOf(tatCa.subList(dau, cuoi)), t, soTrang, tatCa.size(), kt);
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
        return tongSo == 0 ? 0 : (long) (trangHienTai - 1) * kichThuoc + 1;
    }

    public long getDenDong() {
        return (long) (trangHienTai - 1) * kichThuoc + danhSach.size();
    }

    public List<Integer> getDanhSachSoTrang() {
        int batDau = Math.max(1, trangHienTai - SO_NUT_TRANG_TOI_DA / 2);
        int ketThuc = Math.min(soTrang, batDau + SO_NUT_TRANG_TOI_DA - 1);
        batDau = Math.max(1, ketThuc - SO_NUT_TRANG_TOI_DA + 1);
        List<Integer> ds = new ArrayList<>();
        for (int so = batDau; so <= ketThuc; so++) {
            ds.add(so);
        }
        return ds;
    }
}
