package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "PhieuLapDat")
public class PhieuLapDat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhieuLapDat;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuGiao")
    private PhieuGiaoHang phieuGiao;

    private String ketQuaChayThu;

    private String tinhTrangCongTrinh;

    private String phatSinh;

    private Long phiLapDat;

    private Long phiVatTu;

    private Boolean khachDaKy;

    private LocalDateTime ngayLap;

    private Long phiPhatSinh;

    @OneToMany(mappedBy = "phieuLapDat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietLapDat> chiTiet = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "MayLapDat", joinColumns = @JoinColumn(name = "maPhieuLapDat"), inverseJoinColumns = @JoinColumn(name = "soSerial"))
    private Set<SanPhamSerial> may = new LinkedHashSet<>();

    public Long getMaPhieuLapDat() {
        return maPhieuLapDat;
    }

    public void setMaPhieuLapDat(Long maPhieuLapDat) {
        this.maPhieuLapDat = maPhieuLapDat;
    }

    public PhieuGiaoHang getPhieuGiao() {
        return phieuGiao;
    }

    public void setPhieuGiao(PhieuGiaoHang phieuGiao) {
        this.phieuGiao = phieuGiao;
    }

    public String getKetQuaChayThu() {
        return ketQuaChayThu;
    }

    public void setKetQuaChayThu(String ketQuaChayThu) {
        this.ketQuaChayThu = ketQuaChayThu;
    }

    public String getTinhTrangCongTrinh() {
        return tinhTrangCongTrinh;
    }

    public void setTinhTrangCongTrinh(String tinhTrangCongTrinh) {
        this.tinhTrangCongTrinh = tinhTrangCongTrinh;
    }

    public String getPhatSinh() {
        return phatSinh;
    }

    public void setPhatSinh(String phatSinh) {
        this.phatSinh = phatSinh;
    }

    public Long getPhiLapDat() {
        return phiLapDat;
    }

    public void setPhiLapDat(Long phiLapDat) {
        this.phiLapDat = phiLapDat;
    }

    public Long getPhiVatTu() {
        return phiVatTu;
    }

    public void setPhiVatTu(Long phiVatTu) {
        this.phiVatTu = phiVatTu;
    }

    public Boolean getKhachDaKy() {
        return khachDaKy;
    }

    public void setKhachDaKy(Boolean khachDaKy) {
        this.khachDaKy = khachDaKy;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public Long getPhiPhatSinh() {
        return phiPhatSinh;
    }

    public void setPhiPhatSinh(Long phiPhatSinh) {
        this.phiPhatSinh = phiPhatSinh;
    }

    public List<ChiTietLapDat> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<ChiTietLapDat> chiTiet) {
        this.chiTiet = chiTiet;
    }

    public Set<SanPhamSerial> getMay() {
        return may;
    }

    public void setMay(Set<SanPhamSerial> may) {
        this.may = may;
    }

}
