package vn.edu.huit.pttk.diengiadung.nghiepvu.khach;

import java.util.List;
import vn.edu.huit.pttk.diengiadung.thucthe.KhuVucGiao;
import vn.edu.huit.pttk.diengiadung.thucthe.KhuyenMai;

public class BangTinh {

    private final List<DongGio> dong;
    private final KhuVucGiao khuVuc;
    private final KhuyenMai maGiam;
    private final long giamMa;
    private final String loiMa;
    private final String ghiChuMa;

    public BangTinh(List<DongGio> dong, KhuVucGiao khuVuc, KhuyenMai maGiam, long giamMa, String loiMa, String ghiChuMa) {
        this.dong = dong;
        this.khuVuc = khuVuc;
        this.maGiam = maGiam;
        this.giamMa = giamMa;
        this.loiMa = loiMa;
        this.ghiChuMa = ghiChuMa;
    }

    public List<DongGio> getDong() {
        return dong;
    }

    public KhuVucGiao getKhuVuc() {
        return khuVuc;
    }

    public boolean isNoiThanh() {
        return khuVuc == null || Boolean.TRUE.equals(khuVuc.getNoiThanh());
    }

    public KhuyenMai getMaGiam() {
        return maGiam;
    }

    public String getLoiMa() {
        return loiMa;
    }

    public String getGhiChuMa() {
        return ghiChuMa;
    }

    public int getSoMon() {
        return dong.stream().mapToInt(DongGio::getSoLuong).sum();
    }

    public long getTienHang() {
        return dong.stream().mapToLong(DongGio::getThanhTien).sum();
    }

    public long getGiamSanPham() {
        return dong.stream().mapToLong(DongGio::getGiam).sum();
    }

    public long getGiamMa() {
        return giamMa;
    }

    public long getTienGiam() {
        return getGiamSanPham() + giamMa;
    }

    public long getSauGiam() {
        return getTienHang() - getTienGiam();
    }

    public boolean isCoLapDat() {
        return isNoiThanh() && dong.stream().anyMatch(DongGio::isLapDat);
    }

    public boolean isCoMonCanLap() {
        return dong.stream().anyMatch(DongGio::isCanLap);
    }

    public long getPhiGiaoNiemYet() {
        return khuVuc == null || khuVuc.getPhiGiao() == null ? 0 : khuVuc.getPhiGiao();
    }

    public boolean isMienPhiGiaoTheoNguong() {
        return getPhiGiaoNiemYet() > 0 && khuVuc.getMienPhiTu() != null && getSauGiam() >= khuVuc.getMienPhiTu();
    }

    public long getPhiGiao() {
        return isMienPhiGiaoTheoNguong() ? 0 : getPhiGiaoNiemYet();
    }

    public long getPhiLapDat() {
        return GiaBUS.phiLapDat(isCoLapDat(), getSauGiam());
    }

    public long getTongTien() {
        return getSauGiam() + getPhiGiao() + getPhiLapDat();
    }

    public long getTienCoc() {
        return GiaBUS.tienCoc(getTongTien());
    }

    public boolean isCoLoi() {
        return dong.stream().anyMatch(d -> d.getLoi() != null);
    }

    public boolean isTrong() {
        return dong.isEmpty();
    }
}
