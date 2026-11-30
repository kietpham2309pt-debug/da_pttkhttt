package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "PhienTuVan")
public class PhienTuVan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhachHang")
    private KhachHang khachHang;

    private String maPhienKhach;

    private String hoTenKhach;

    private String soDienThoai;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private TrangThaiPhienTuVan trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhanVien")
    private NhanVien nhanVien;

    private Integer soChuaDocNhanVien;

    private Integer soChuaDocKhach;

    private LocalDateTime ngayTao;

    private LocalDateTime capNhatLuc;

    public Long getMaPhien() {
        return maPhien;
    }

    public void setMaPhien(Long maPhien) {
        this.maPhien = maPhien;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public String getMaPhienKhach() {
        return maPhienKhach;
    }

    public void setMaPhienKhach(String maPhienKhach) {
        this.maPhienKhach = maPhienKhach;
    }

    public String getHoTenKhach() {
        return hoTenKhach;
    }

    public void setHoTenKhach(String hoTenKhach) {
        this.hoTenKhach = hoTenKhach;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public TrangThaiPhienTuVan getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiPhienTuVan trangThai) {
        this.trangThai = trangThai;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public Integer getSoChuaDocNhanVien() {
        return soChuaDocNhanVien;
    }

    public void setSoChuaDocNhanVien(Integer soChuaDocNhanVien) {
        this.soChuaDocNhanVien = soChuaDocNhanVien;
    }

    public Integer getSoChuaDocKhach() {
        return soChuaDocKhach;
    }

    public void setSoChuaDocKhach(Integer soChuaDocKhach) {
        this.soChuaDocKhach = soChuaDocKhach;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getCapNhatLuc() {
        return capNhatLuc;
    }

    public void setCapNhatLuc(LocalDateTime capNhatLuc) {
        this.capNhatLuc = capNhatLuc;
    }

}
