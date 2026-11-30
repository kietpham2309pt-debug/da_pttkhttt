package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "NhaCungCap")
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maNhaCungCap;

    private String tenNhaCungCap;

    private String soDienThoai;

    private String email;

    private String diaChi;

    private Boolean dangHopTac;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiCapNhat")
    private NhanVien nguoiCapNhat;

    private LocalDateTime ngayCapNhat;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "NhaCungCapSanPham", joinColumns = @JoinColumn(name = "maNhaCungCap"), inverseJoinColumns = @JoinColumn(name = "maSanPham"))
    private Set<SanPham> sanPham = new LinkedHashSet<>();

    public Long getMaNhaCungCap() {
        return maNhaCungCap;
    }

    public void setMaNhaCungCap(Long maNhaCungCap) {
        this.maNhaCungCap = maNhaCungCap;
    }

    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public Boolean getDangHopTac() {
        return dangHopTac;
    }

    public void setDangHopTac(Boolean dangHopTac) {
        this.dangHopTac = dangHopTac;
    }

    public NhanVien getNguoiCapNhat() {
        return nguoiCapNhat;
    }

    public void setNguoiCapNhat(NhanVien nguoiCapNhat) {
        this.nguoiCapNhat = nguoiCapNhat;
    }

    public LocalDateTime getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDateTime ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }

    public Set<SanPham> getSanPham() {
        return sanPham;
    }

    public void setSanPham(Set<SanPham> sanPham) {
        this.sanPham = sanPham;
    }

}
