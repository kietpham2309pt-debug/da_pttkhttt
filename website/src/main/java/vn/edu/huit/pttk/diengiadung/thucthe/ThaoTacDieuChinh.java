package vn.edu.huit.pttk.diengiadung.thucthe;

public enum ThaoTacDieuChinh {
    THEM("Thêm serial"),
    BO("Bỏ serial");

    private final String nhan;

    ThaoTacDieuChinh(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
