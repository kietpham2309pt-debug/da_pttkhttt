package vn.edu.huit.pttk.diengiadung.thucthe;

public enum TrangThaiSerial {
    TRONG_KHO("Trong kho"),
    DA_XUAT("Đã xuất"),
    DA_BAN("Đã bán"),
    DANG_BAO_HANH("Đang bảo hành"),
    TRA_VE_KHO("Trả về kho"),
    LOI_CHO_GUI_HANG("Lỗi chờ gửi hãng"),
    DANG_GUI_HANG("Đang gửi hãng"),
    DA_TRA_NCC("Đã trả nhà cung cấp"),
    DA_LOAI_BO("Đã loại khỏi kho");

    private final String nhan;

    TrangThaiSerial(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
