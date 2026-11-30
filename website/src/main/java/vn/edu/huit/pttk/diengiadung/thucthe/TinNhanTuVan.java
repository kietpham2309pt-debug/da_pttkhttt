package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "TinNhanTuVan")
public class TinNhanTuVan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maTinNhan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhien")
    private PhienTuVan phien;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private NguoiGuiTin nguoiGui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhanVien")
    private NhanVien nhanVien;

    private String noiDung;

    private LocalDateTime thoiDiem;

    public Long getMaTinNhan() {
        return maTinNhan;
    }

    public void setMaTinNhan(Long maTinNhan) {
        this.maTinNhan = maTinNhan;
    }

    public PhienTuVan getPhien() {
        return phien;
    }

    public void setPhien(PhienTuVan phien) {
        this.phien = phien;
    }

    public NguoiGuiTin getNguoiGui() {
        return nguoiGui;
    }

    public void setNguoiGui(NguoiGuiTin nguoiGui) {
        this.nguoiGui = nguoiGui;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

}
