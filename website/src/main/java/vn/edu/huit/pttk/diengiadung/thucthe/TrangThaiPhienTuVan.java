package vn.edu.huit.pttk.diengiadung.thucthe;

public enum TrangThaiPhienTuVan {
    TU_DONG("Trợ lý tự động"),
    CHO_NHAN_VIEN("Chờ nhân viên"),
    DANG_TU_VAN("Đang tư vấn");

    private final String nhan;

    TrangThaiPhienTuVan(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
