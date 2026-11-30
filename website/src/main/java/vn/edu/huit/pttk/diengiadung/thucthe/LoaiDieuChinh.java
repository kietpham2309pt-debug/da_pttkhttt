package vn.edu.huit.pttk.diengiadung.thucthe;

public enum LoaiDieuChinh {
    DIEU_CHINH_NHAP("Điều chỉnh phiếu nhập"),
    HAO_HUT("Biên bản hao hụt");

    private final String nhan;

    LoaiDieuChinh(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
