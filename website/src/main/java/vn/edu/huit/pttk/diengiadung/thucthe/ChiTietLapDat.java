package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;

@Entity
@Table(name = "ChiTietLapDat")
public class ChiTietLapDat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maChiTiet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuLapDat")
    private PhieuLapDat phieuLapDat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maMuc")
    private BangGiaLapDat mucLapDat;

    private Integer soLuong;

    private Long donGia;

    public Long getMaChiTiet() {
        return maChiTiet;
    }

    public void setMaChiTiet(Long maChiTiet) {
        this.maChiTiet = maChiTiet;
    }

    public PhieuLapDat getPhieuLapDat() {
        return phieuLapDat;
    }

    public void setPhieuLapDat(PhieuLapDat phieuLapDat) {
        this.phieuLapDat = phieuLapDat;
    }

    public BangGiaLapDat getMucLapDat() {
        return mucLapDat;
    }

    public void setMucLapDat(BangGiaLapDat mucLapDat) {
        this.mucLapDat = mucLapDat;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public Long getDonGia() {
        return donGia;
    }

    public void setDonGia(Long donGia) {
        this.donGia = donGia;
    }

}
