package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "LichSuSerial")
public class LichSuSerial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maLichSu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soSerial")
    private SanPhamSerial serial;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private TrangThaiSerial trangThaiCu;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private TrangThaiSerial trangThaiMoi;

    private LocalDateTime thoiDiem;

    public Long getMaLichSu() {
        return maLichSu;
    }

    public void setMaLichSu(Long maLichSu) {
        this.maLichSu = maLichSu;
    }

    public SanPhamSerial getSerial() {
        return serial;
    }

    public void setSerial(SanPhamSerial serial) {
        this.serial = serial;
    }

    public TrangThaiSerial getTrangThaiCu() {
        return trangThaiCu;
    }

    public void setTrangThaiCu(TrangThaiSerial trangThaiCu) {
        this.trangThaiCu = trangThaiCu;
    }

    public TrangThaiSerial getTrangThaiMoi() {
        return trangThaiMoi;
    }

    public void setTrangThaiMoi(TrangThaiSerial trangThaiMoi) {
        this.trangThaiMoi = trangThaiMoi;
    }

    public LocalDateTime getThoiDiem() {
        return thoiDiem;
    }

    public void setThoiDiem(LocalDateTime thoiDiem) {
        this.thoiDiem = thoiDiem;
    }

}
