package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "KhoanLechTienThu")
public class KhoanLechTienThu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maKhoanLech;

    private LocalDateTime thoiDiem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKeToan")
    private NhanVien keToan;

    private Long tongPhaiThu;

    private Long soTienNhan;

    private Long soTienLech;

    private String ghiChu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maQuanLyXem")
    private NhanVien quanLyXem;

    private LocalDateTime thoiDiemXem;

    private String ghiChuQuanLy;

    public Long getMaKhoanLech() {
        return maKhoanLech;
    }

    public void setMaKhoanLech(Long maKhoanLech) {
        this.maKhoanLech = maKhoanLech;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

    public NhanVien getKeToan() {
        return keToan;
    }

    public void setKeToan(NhanVien keToan) {
        this.keToan = keToan;
    }

    public Long getTongPhaiThu() {
        return tongPhaiThu;
    }

    public void setTongPhaiThu(Long tongPhaiThu) {
        this.tongPhaiThu = tongPhaiThu;
    }

    public Long getSoTienNhan() {
        return soTienNhan;
    }

    public void setSoTienNhan(Long soTienNhan) {
        this.soTienNhan = soTienNhan;
    }

    public Long getSoTienLech() {
        return soTienLech;
    }

    public void setSoTienLech(Long soTienLech) {
        this.soTienLech = soTienLech;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public NhanVien getQuanLyXem() {
        return quanLyXem;
    }

    public void setQuanLyXem(NhanVien quanLyXem) {
        this.quanLyXem = quanLyXem;
    }

    public LocalDateTime getThoiDiemXem() {
        return thoiDiemXem;
    }

    public void setThoiDiemXem(LocalDateTime thoiDiemXem) {
        this.thoiDiemXem = thoiDiemXem;
    }

    public String getGhiChuQuanLy() {
        return ghiChuQuanLy;
    }

    public void setGhiChuQuanLy(String ghiChuQuanLy) {
        this.ghiChuQuanLy = ghiChuQuanLy;
    }

}
