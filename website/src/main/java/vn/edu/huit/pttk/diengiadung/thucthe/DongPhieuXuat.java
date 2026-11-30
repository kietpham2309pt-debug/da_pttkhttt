package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "DongPhieuXuat")
@IdClass(DongPhieuXuat.Khoa.class)
public class DongPhieuXuat {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuXuat")
    private PhieuXuat phieuXuat;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham")
    private SanPham sanPham;

    private Integer soLuongYeuCau;

    private Integer soLuongThucXuat;

    public PhieuXuat getPhieuXuat() {
        return phieuXuat;
    }

    public void setPhieuXuat(PhieuXuat phieuXuat) {
        this.phieuXuat = phieuXuat;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public Integer getSoLuongYeuCau() {
        return soLuongYeuCau;
    }

    public void setSoLuongYeuCau(Integer soLuongYeuCau) {
        this.soLuongYeuCau = soLuongYeuCau;
    }

    public Integer getSoLuongThucXuat() {
        return soLuongThucXuat;
    }

    public void setSoLuongThucXuat(Integer soLuongThucXuat) {
        this.soLuongThucXuat = soLuongThucXuat;
    }


    public static class Khoa implements Serializable {
        private Long phieuXuat;
        private Long sanPham;

        public Khoa() {
        }

        public Long getPhieuXuat() {
            return phieuXuat;
        }

        public void setPhieuXuat(Long phieuXuat) {
            this.phieuXuat = phieuXuat;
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
            return Objects.equals(phieuXuat, o.phieuXuat) && Objects.equals(sanPham, o.sanPham);
        }

        @Override
        public int hashCode() {
            return Objects.hash(phieuXuat, sanPham);
        }
    }
}
