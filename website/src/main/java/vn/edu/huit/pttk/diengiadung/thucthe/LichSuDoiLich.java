package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "LichSuDoiLich")
public class LichSuDoiLich {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maLichSu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuGiao")
    private PhieuGiaoHang phieuGiao;

    private LocalDateTime thoiDiem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiDoi")
    private NhanVien nguoiDoi;

    private LocalDate ngayHenCu;

    private LocalTime gioBatDauCu;

    private LocalTime gioKetThucCu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhanVienGiaoCu")
    private NhanVien nhanVienGiaoCu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhanVienDiCungCu")
    private NhanVien nhanVienDiCungCu;

    private String donViVanChuyenCu;

    private String lyDo;

    public Long getMaLichSu() {
        return maLichSu;
    }

    public void setMaLichSu(Long maLichSu) {
        this.maLichSu = maLichSu;
    }

    public PhieuGiaoHang getPhieuGiao() {
        return phieuGiao;
    }

    public void setPhieuGiao(PhieuGiaoHang phieuGiao) {
        this.phieuGiao = phieuGiao;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    public NhanVien getNguoiDoi() {
        return nguoiDoi;
    }

    public void setNguoiDoi(NhanVien nguoiDoi) {
        this.nguoiDoi = nguoiDoi;
    }

    public LocalDate getNgayHenCu() {
        return ngayHenCu;
    }

    public void setNgayHenCu(LocalDate ngayHenCu) {
        this.ngayHenCu = ngayHenCu;
    }

    public LocalTime getGioBatDauCu() {
        return gioBatDauCu;
    }

    public void setGioBatDauCu(LocalTime gioBatDauCu) {
        this.gioBatDauCu = gioBatDauCu;
    }

    public LocalTime getGioKetThucCu() {
        return gioKetThucCu;
    }

    public void setGioKetThucCu(LocalTime gioKetThucCu) {
        this.gioKetThucCu = gioKetThucCu;
    }

    public NhanVien getNhanVienGiaoCu() {
        return nhanVienGiaoCu;
    }

    public void setNhanVienGiaoCu(NhanVien nhanVienGiaoCu) {
        this.nhanVienGiaoCu = nhanVienGiaoCu;
    }

    public NhanVien getNhanVienDiCungCu() {
        return nhanVienDiCungCu;
    }

    public void setNhanVienDiCungCu(NhanVien nhanVienDiCungCu) {
        this.nhanVienDiCungCu = nhanVienDiCungCu;
    }

    public String getDonViVanChuyenCu() {
        return donViVanChuyenCu;
    }

    public void setDonViVanChuyenCu(String donViVanChuyenCu) {
        this.donViVanChuyenCu = donViVanChuyenCu;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

}
