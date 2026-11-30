package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;

@Entity
@Table(name = "KhuVucGiao")
public class KhuVucGiao {

    @Id
    private String maKhuVuc;

    private String tenKhuVuc;

    private String moTa;

    private Boolean noiThanh;

    private Long phiGiao;

    private Long mienPhiTu;

    private Integer thuTu;

    public String getMaKhuVuc() {
        return maKhuVuc;
    }

    public void setMaKhuVuc(String maKhuVuc) {
        this.maKhuVuc = maKhuVuc;
    }

    public String getTenKhuVuc() {
        return tenKhuVuc;
    }

    public void setTenKhuVuc(String tenKhuVuc) {
        this.tenKhuVuc = tenKhuVuc;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Boolean getNoiThanh() {
        return noiThanh;
    }

    public void setNoiThanh(Boolean noiThanh) {
        this.noiThanh = noiThanh;
    }

    public Long getPhiGiao() {
        return phiGiao;
    }

    public void setPhiGiao(Long phiGiao) {
        this.phiGiao = phiGiao;
    }

    public Long getMienPhiTu() {
        return mienPhiTu;
    }

    public void setMienPhiTu(Long mienPhiTu) {
        this.mienPhiTu = mienPhiTu;
    }

    public Integer getThuTu() {
        return thuTu;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }

}
