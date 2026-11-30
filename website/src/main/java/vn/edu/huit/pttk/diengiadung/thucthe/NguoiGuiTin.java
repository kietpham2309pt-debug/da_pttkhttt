package vn.edu.huit.pttk.diengiadung.thucthe;

public enum NguoiGuiTin {
    KHACH("Khách"),
    NHAN_VIEN("Nhân viên"),
    TU_DONG("Trợ lý tự động"),
    HE_THONG("Hệ thống");

    private final String nhan;

    NguoiGuiTin(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
