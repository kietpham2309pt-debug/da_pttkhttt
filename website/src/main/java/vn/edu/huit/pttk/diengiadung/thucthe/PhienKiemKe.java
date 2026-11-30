package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PhienKiemKe")
public class PhienKiemKe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhien;

    private LocalDateTime thoiDiem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiLap")
    private NhanVien nguoiLap;

    private String ghiChu;

    @OneToMany(mappedBy = "phien", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietKiemKe> chiTiet = new ArrayList<>();

    public Long getMaPhien() {
        return maPhien;
    }

    public void setMaPhien(Long maPhien) {
        this.maPhien = maPhien;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    public NhanVien getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(NhanVien nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public List<ChiTietKiemKe> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<ChiTietKiemKe> chiTiet) {
        this.chiTiet = chiTiet;
    }

}
