package vn.edu.huit.pttk.diengiadung.thucthe;

public enum KetQuaGuiHang {
    SUA_XONG("Đã sửa xong"),
    DOI_MAY_MOI("Đổi máy mới"),
    KHONG_SUA_DUOC("Không sửa được");

    private final String nhan;

    KetQuaGuiHang(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
