package vn.edu.huit.pttk.diengiadung.thucthe;

public enum LoaiMucLapDat {
    CONG_LAP("Công lắp"),
    VAT_TU("Vật tư");

    private final String nhan;

    LoaiMucLapDat(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }
}
