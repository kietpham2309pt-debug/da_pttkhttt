package vn.edu.huit.pttk.diengiadung.thucthe;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "PhieuGuiMayLoi")
public class PhieuGuiMayLoi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhieuGui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soSerial")
    private SanPhamSerial serial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNhaCungCap")
    private NhaCungCap nhaCungCap;

    private String noiNhan;

    private LocalDateTime ngayGui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiGui")
    private NhanVien nguoiGui;

    private LocalDateTime ngayNhanVe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiNhan")
    private NhanVien nguoiNhan;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private KetQuaGuiHang ketQua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soSerialMoi")
    private SanPhamSerial serialMoi;

    private String ghiChu;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private TrangThaiGuiHang trangThai;

    public Long getMaPhieuGui() {
        return maPhieuGui;
    }

    public void setMaPhieuGui(Long maPhieuGui) {
        this.maPhieuGui = maPhieuGui;
    }

    public SanPhamSerial getSerial() {
        return serial;
    }

    public void setSerial(SanPhamSerial serial) {
        this.serial = serial;
    }

    public NhaCungCap getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(NhaCungCap nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public String getNoiNhan() {
        return noiNhan;
    }

    public void setNoiNhan(String noiNhan) {
        this.noiNhan = noiNhan;
    }

    public LocalDateTime getNgayGui() {
        return ngayGui;
    }

    public void setNgayGui(LocalDateTime ngayGui) {
        this.ngayGui = ngayGui;
    }

    public NhanVien getNguoiGui() {
        return nguoiGui;
    }

    public void setNguoiGui(NhanVien nguoiGui) {
        this.nguoiGui = nguoiGui;
    }

    public LocalDateTime getNgayNhanVe() {
        return ngayNhanVe;
    }

    public void setNgayNhanVe(LocalDateTime ngayNhanVe) {
        this.ngayNhanVe = ngayNhanVe;
    }

    public NhanVien getNguoiNhan() {
        return nguoiNhan;
    }

    public void setNguoiNhan(NhanVien nguoiNhan) {
        this.nguoiNhan = nguoiNhan;
    }

    public KetQuaGuiHang getKetQua() {
        return ketQua;
    }

    public void setKetQua(KetQuaGuiHang ketQua) {
        this.ketQua = ketQua;
    }

    public SanPhamSerial getSerialMoi() {
        return serialMoi;
    }

    public void setSerialMoi(SanPhamSerial serialMoi) {
        this.serialMoi = serialMoi;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public TrangThaiGuiHang getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiGuiHang trangThai) {
        this.trangThai = trangThai;
    }

}
