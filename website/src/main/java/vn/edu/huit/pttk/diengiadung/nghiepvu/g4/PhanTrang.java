package vn.edu.huit.pttk.diengiadung.nghiepvu.g4;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public record PhanTrang<T>(List<T> ds, int trang, int soTrang, long tongSo, int coTrang) {

    public static final int CO_TRANG_MAC_DINH = 15;
    private static final int SO_NUT_HAI_BEN = 2;

    public static Pageable yeuCau(Integer trang, int coTrang) {
        int t = trang == null || trang < 1 ? 1 : trang;
        return PageRequest.of(t - 1, coTrang);
    }

    public static <T> PhanTrang<T> tu(Page<?> page, List<T> ds) {
        return new PhanTrang<>(ds, page.getNumber() + 1, Math.max(1, page.getTotalPages()), page.getTotalElements(), page.getSize());
    }

    public boolean rong() {
        return ds.isEmpty();
    }

    public boolean coTruoc() {
        return trang > 1;
    }

    public boolean coSau() {
        return trang < soTrang;
    }

    public long tuDong() {
        return tongSo == 0 ? 0 : (long) (trang - 1) * coTrang + 1;
    }

    public long denDong() {
        return Math.min(tongSo, (long) trang * coTrang);
    }

    public List<Integer> cacTrang() {
        List<Integer> kq = new ArrayList<>();
        int tu = Math.max(1, trang - SO_NUT_HAI_BEN);
        int den = Math.min(soTrang, trang + SO_NUT_HAI_BEN);
        for (int i = tu; i <= den; i++) {
            kq.add(i);
        }
        return kq;
    }
}
