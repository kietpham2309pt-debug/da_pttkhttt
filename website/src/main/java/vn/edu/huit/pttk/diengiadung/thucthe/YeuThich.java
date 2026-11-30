package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "YeuThich")
@IdClass(YeuThich.Khoa.class)
public class YeuThich {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhachHang")
    private KhachHang khachHang;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham")
    private SanPham sanPham;

    private LocalDateTime ngayThem;

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public LocalDateTime getNgayThem() {
        return ngayThem;
    }

    public void setNgayThem(LocalDateTime ngayThem) {
        this.ngayThem = ngayThem;
    }


    public static class Khoa implements Serializable {
        private Long khachHang;
        private Long sanPham;

        public Khoa() {
        }

        public Long getKhachHang() {
            return khachHang;
        }

        public void setKhachHang(Long khachHang) {
            this.khachHang = khachHang;
        }

        public Long getSanPham() {
            return sanPham;
        }

        public void setSanPham(Long sanPham) {
            this.sanPham = sanPham;
        }

        @Override
        public boolean equals(Object x) {
            if (this == x) return true;
            if (!(x instanceof Khoa o)) return false;
            return Objects.equals(khachHang, o.khachHang) && Objects.equals(sanPham, o.sanPham);
        }

        @Override
        public int hashCode() {
            return Objects.hash(khachHang, sanPham);
        }
    }
}
