package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "BangGiaLapDat")
public class BangGiaLapDat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maMuc;

    private String tenMuc;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private LoaiMucLapDat loai;

    private String donVi;

    private Long donGia;

    private Boolean dangDung;

    public Long getMaMuc() {
        return maMuc;
    }

    public void setMaMuc(Long maMuc) {
        this.maMuc = maMuc;
    }

    public String getTenMuc() {
        return tenMuc;
    }

    public void setTenMuc(String tenMuc) {
        this.tenMuc = tenMuc;
    }

    public LoaiMucLapDat getLoai() {
        return loai;
    }

    public void setLoai(LoaiMucLapDat loai) {
        this.loai = loai;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public Long getDonGia() {
        return donGia;
    }

    public void setDonGia(Long donGia) {
        this.donGia = donGia;
    }

    public Boolean getDangDung() {
        return dangDung;
    }

    public void setDangDung(Boolean dangDung) {
        this.dangDung = dangDung;
    }

}
