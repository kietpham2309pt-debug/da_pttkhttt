package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "LanDongY")
public class LanDongY {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maLanDongY;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private MucDichDongY mucDich;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maKhachHang")
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maDonHang")
    private DonHang donHang;

    private LocalDateTime thoiDiem;

    public Long getMaLanDongY() {
        return maLanDongY;
    }

    public void setMaLanDongY(Long maLanDongY) {
        this.maLanDongY = maLanDongY;
    }

    public MucDichDongY getMucDich() {
        return mucDich;
    }

    public void setMucDich(MucDichDongY mucDich) {
        this.mucDich = mucDich;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public DonHang getDonHang() {
        return donHang;
    }

    public void setDonHang(DonHang donHang) {
        this.donHang = donHang;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

}
