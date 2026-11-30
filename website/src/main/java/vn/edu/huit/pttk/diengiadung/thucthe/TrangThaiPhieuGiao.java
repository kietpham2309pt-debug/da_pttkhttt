package vn.edu.huit.pttk.diengiadung.thucthe;

public enum TrangThaiPhieuGiao {
    DA_PHAN_CONG("Đã phân công"),
    DA_GIAO("Đã giao"),
    DA_KHAO_SAT("Đã khảo sát"),
    KHONG_THANH_CONG("Không thành công");

    private final String nhan;

    TrangThaiPhieuGiao(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
