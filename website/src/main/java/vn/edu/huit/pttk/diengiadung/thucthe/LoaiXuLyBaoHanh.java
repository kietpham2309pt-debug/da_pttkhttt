package vn.edu.huit.pttk.diengiadung.thucthe;

public enum LoaiXuLyBaoHanh {
    GUI_HANG("Gửi hãng"),
    LAP_DAT("Lỗi do lắp đặt"),
    TAI_NHA("Bảo hành tại nhà");

    private final String nhan;

    LoaiXuLyBaoHanh(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
