package vn.edu.huit.pttk.diengiadung.thucthe;

public enum MucDichDongY {
    DIEU_KHOAN_BAO_MAT("Điều khoản sử dụng và Chính sách bảo mật"),
    DIEU_KIEN_GIAO_DICH("Điều kiện giao dịch"),
    XU_LY_DU_LIEU("Dùng dữ liệu để giao hàng, lắp đặt, bảo hành"),
    NHAN_TIN_KHUYEN_MAI("Nhận tin khuyến mãi");

    private final String nhan;

    MucDichDongY(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
