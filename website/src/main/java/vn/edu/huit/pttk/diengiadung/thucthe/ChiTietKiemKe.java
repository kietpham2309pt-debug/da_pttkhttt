package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "ChiTietKiemKe")
@IdClass(ChiTietKiemKe.Khoa.class)
public class ChiTietKiemKe {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhien")
    private PhienKiemKe phien;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maSanPham")
    private SanPham sanPham;

    private Integer soHeThong;

    private Integer soThucTe;

    public PhienKiemKe getPhien() {
        return phien;
    }

    public void setPhien(PhienKiemKe phien) {
        this.phien = phien;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public Integer getSoHeThong() {
        return soHeThong;
    }

    public void setSoHeThong(Integer soHeThong) {
        this.soHeThong = soHeThong;
    }

    public Integer getSoThucTe() {
        return soThucTe;
    }

    public void setSoThucTe(Integer soThucTe) {
        this.soThucTe = soThucTe;
    }


    public static class Khoa implements Serializable {
        private Long phien;
        private Long sanPham;

        public Khoa() {
        }

        public Long getPhien() {
            return phien;
        }

        public void setPhien(Long phien) {
            this.phien = phien;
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
            return Objects.equals(phien, o.phien) && Objects.equals(sanPham, o.sanPham);
        }

        @Override
        public int hashCode() {
            return Objects.hash(phien, sanPham);
        }
    }
}
