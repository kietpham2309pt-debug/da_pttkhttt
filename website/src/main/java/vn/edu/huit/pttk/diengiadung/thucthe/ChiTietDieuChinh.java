package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "ChiTietDieuChinh")
public class ChiTietDieuChinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maChiTietDieuChinh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhieuDieuChinh")
    private PhieuDieuChinh phieuDieuChinh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soSerial")
    private SanPhamSerial serial;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ThaoTacDieuChinh thaoTac;

    public Long getMaChiTietDieuChinh() {
        return maChiTietDieuChinh;
    }

    public void setMaChiTietDieuChinh(Long maChiTietDieuChinh) {
        this.maChiTietDieuChinh = maChiTietDieuChinh;
    }

    public PhieuDieuChinh getPhieuDieuChinh() {
        return phieuDieuChinh;
    }

    public void setPhieuDieuChinh(PhieuDieuChinh phieuDieuChinh) {
        this.phieuDieuChinh = phieuDieuChinh;
    }

    public SanPhamSerial getSerial() {
        return serial;
    }

    public void setSerial(SanPhamSerial serial) {
        this.serial = serial;
    }

    public ThaoTacDieuChinh getThaoTac() {
        return thaoTac;
    }

    public void setThaoTac(ThaoTacDieuChinh thaoTac) {
        this.thaoTac = thaoTac;
    }

}
