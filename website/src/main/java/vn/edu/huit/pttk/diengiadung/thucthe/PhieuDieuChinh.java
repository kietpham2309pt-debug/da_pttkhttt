package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "PhieuDieuChinh")
public class PhieuDieuChinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhieuDieuChinh;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private LoaiDieuChinh loai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuNhap")
    private PhieuNhap phieuNhap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhien")
    private PhienKiemKe phien;

    private String lyDo;

    private LocalDateTime ngayLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiLap")
    private NhanVien nguoiLap;

    @OneToMany(mappedBy = "phieuDieuChinh", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietDieuChinh> chiTiet = new ArrayList<>();

    public Long getMaPhieuDieuChinh() {
        return maPhieuDieuChinh;
    }

    public void setMaPhieuDieuChinh(Long maPhieuDieuChinh) {
        this.maPhieuDieuChinh = maPhieuDieuChinh;
    }

    public LoaiDieuChinh getLoai() {
        return loai;
    }

    public void setLoai(LoaiDieuChinh loai) {
        this.loai = loai;
    }

    public PhieuNhap getPhieuNhap() {
        return phieuNhap;
    }

    public void setPhieuNhap(PhieuNhap phieuNhap) {
        this.phieuNhap = phieuNhap;
    }

    public PhienKiemKe getPhien() {
        return phien;
    }

    public void setPhien(PhienKiemKe phien) {
        this.phien = phien;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public NhanVien getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(NhanVien nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public List<ChiTietDieuChinh> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<ChiTietDieuChinh> chiTiet) {
        this.chiTiet = chiTiet;
    }

}
