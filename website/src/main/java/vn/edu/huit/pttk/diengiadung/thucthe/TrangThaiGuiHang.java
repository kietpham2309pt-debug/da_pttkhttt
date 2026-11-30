package vn.edu.huit.pttk.diengiadung.thucthe;

public enum TrangThaiGuiHang {
    DANG_GUI("Đang ở hãng"),
    DA_NHAN_VE("Đã nhận về");

    private final String nhan;

    TrangThaiGuiHang(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
