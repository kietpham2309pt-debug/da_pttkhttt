package vn.edu.huit.pttk.diengiadung.nghiepvu.g4;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.BangGiaLapDatTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.DonHangTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.GiaoDichTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.LichSuDoiLichTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.NhanVienTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.PhieuGiaoTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.PhieuLapDatTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.PhieuXuatTruyVanG4;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.YeuCauDoiTraTruyVanG4;
import vn.edu.huit.pttk.diengiadung.nghiepvu.DonHangBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.SerialBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.BangGiaLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.GiaoDichThanhToan;
import vn.edu.huit.pttk.diengiadung.thucthe.LichSuDoiLich;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiGiaoDich;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiMucLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiViecGiao;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuGiaoHang;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuXuat;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiGiaoDich;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiPhieuGiao;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiThanhToan;
import vn.edu.huit.pttk.diengiadung.thucthe.YeuCauDoiTra;

@Service
public class GiaoHangBUS {

    public static final LocalTime GIO_MO_CUA = LocalTime.of(8, 0);
    public static final LocalTime GIO_DONG_CUA = LocalTime.of(20, 0);
    public static final int SO_NGAY_VIEC_DA_XONG = 7;
    public static final long NGUONG_MIEN_PHI_LAP = 5_000_000L;
    public static final int SO_LUONG_MUC_TOI_DA = 999;

    public record DonCho(DonHang don, List<String> mayCanLap, List<PhieuGiaoHang> phieuCu, boolean giaoLai) {
    }

    public record KetQuaPhanCong(boolean daLuu, List<String> trung, List<String> nguoiTrong, String khungTrong, Long maPhieu) {
    }

    public record ChiTietPhieu(PhieuGiaoHang phieu, DonHang don, List<PhieuXuat> phieuXuat, PhieuLapDat bienBan,
                               long conPhaiThu, long goiYThu, boolean canBienBan, boolean duocCapNhat, boolean laNguoiDiCung,
                               List<SanPhamSerial> mayDangGiao, Set<String> serialTrenBienBan, List<BangGiaLapDat> bangGia,
                               Map<Long, Integer> soLuongMuc, boolean mienPhiLap, List<LichSuDoiLich> lichSuDoiLich,
                               List<YeuCauDoiTra> yeuCauLoiChayThu) {
    }

    private final DonHangTruyVanG4 donDAO;
    private final PhieuGiaoTruyVanG4 phieuDAO;
    private final PhieuXuatTruyVanG4 phieuXuatDAO;
    private final PhieuLapDatTruyVanG4 bienBanDAO;
    private final GiaoDichTruyVanG4 giaoDichDAO;
    private final NhanVienTruyVanG4 nhanVienDAO;
    private final LichSuDoiLichTruyVanG4 doiLichDAO;
    private final BangGiaLapDatTruyVanG4 bangGiaDAO;
    private final YeuCauDoiTraTruyVanG4 yeuCauDAO;
    private final DonHangBUS donHangBUS;
    private final SerialBUS serialBUS;
    private final TaiKhoanBUS taiKhoanBUS;
    private final DoiTraBUS doiTraBUS;

    public GiaoHangBUS(DonHangTruyVanG4 donDAO, PhieuGiaoTruyVanG4 phieuDAO, PhieuXuatTruyVanG4 phieuXuatDAO,
                       PhieuLapDatTruyVanG4 bienBanDAO, GiaoDichTruyVanG4 giaoDichDAO, NhanVienTruyVanG4 nhanVienDAO,
                       LichSuDoiLichTruyVanG4 doiLichDAO, BangGiaLapDatTruyVanG4 bangGiaDAO, YeuCauDoiTraTruyVanG4 yeuCauDAO,
                       DonHangBUS donHangBUS, SerialBUS serialBUS, TaiKhoanBUS taiKhoanBUS, DoiTraBUS doiTraBUS) {
        this.donDAO = donDAO;
        this.phieuDAO = phieuDAO;
        this.phieuXuatDAO = phieuXuatDAO;
        this.bienBanDAO = bienBanDAO;
        this.giaoDichDAO = giaoDichDAO;
        this.nhanVienDAO = nhanVienDAO;
        this.doiLichDAO = doiLichDAO;
        this.bangGiaDAO = bangGiaDAO;
        this.yeuCauDAO = yeuCauDAO;
        this.donHangBUS = donHangBUS;
        this.serialBUS = serialBUS;
        this.taiKhoanBUS = taiKhoanBUS;
        this.doiTraBUS = doiTraBUS;
    }

    private static boolean laPhieuGiao(PhieuGiaoHang p) {
        return p.getLoaiViec() != LoaiViecGiao.KHAO_SAT;
    }

    private static boolean conHieuLuc(PhieuGiaoHang p) {
        return p.getTrangThai() != TrangThaiPhieuGiao.KHONG_THANH_CONG;
    }

    private static boolean laGiaoLai(DonHang d, List<PhieuGiaoHang> phieu) {
        return d.getTrangThai() == TrangThaiDonHang.DANG_GIAO
                && phieu.stream().anyMatch(p -> laPhieuGiao(p) && p.getTrangThai() == TrangThaiPhieuGiao.KHONG_THANH_CONG)
                && phieu.stream().noneMatch(p -> laPhieuGiao(p) && conHieuLuc(p));
    }

    private static List<String> mayCanLap(DonHang don) {
        List<String> kq = new ArrayList<>();
        if (!Boolean.TRUE.equals(don.getCanLapDat())) {
            return kq;
        }
        for (ChiTietDonHang ct : don.getChiTiet()) {
            if (Boolean.TRUE.equals(ct.getSanPham().getCanLapDat())) {
                kq.add(ct.getTenSanPhamLucBan() + " × " + ct.getSoLuong());
            }
        }
        return kq;
    }

    private static String nguoiGiao(PhieuGiaoHang p) {
        if (p.getNhanVienGiao() == null) {
            return p.getDonViVanChuyen();
        }
        return p.getNhanVienGiao().getHoTen() + (p.getNhanVienDiCung() != null ? " + " + p.getNhanVienDiCung().getHoTen() : "");
    }

    @Transactional(readOnly = true)
    public List<DonCho> donChoPhanCong() {
        List<DonCho> kq = new ArrayList<>();
        for (DonHang d : donDAO.theoCacTrangThai(List.of(TrangThaiDonHang.DA_XAC_NHAN, TrangThaiDonHang.DANG_GIAO))) {
            List<PhieuGiaoHang> phieu = phieuDAO.theoDon(d);
            boolean daCo = phieu.stream().anyMatch(p -> laPhieuGiao(p) && conHieuLuc(p));
            boolean giaoLai = laGiaoLai(d, phieu);
            if (d.getTrangThai() == TrangThaiDonHang.DA_XAC_NHAN ? !daCo : giaoLai) {
                d.getChiTiet().forEach(ct -> Hibernate.initialize(ct.getSanPham()));
                kq.add(new DonCho(d, mayCanLap(d), phieu, giaoLai));
            }
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<NhanVien> nhanVienGiaoHang() {
        return nhanVienDAO.theoVai("NV_GIAO_HANG");
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> lich(LocalDate ngay, Long maNhanVien) {
        return phieuDAO.lichNgay(ngay, maNhanVien);
    }

    @Transactional(readOnly = true)
    public DonHang donDayDu(Long maDon) {
        DonHang d = donDAO.layDayDu(maDon).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy đơn " + G4Chung.maDon(maDon)));
        d.getChiTiet().forEach(ct -> Hibernate.initialize(ct.getSanPham()));
        return d;
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> phieuCuaDon(Long maDon) {
        return phieuDAO.theoDon(donDayDu(maDon));
    }

    @Transactional(readOnly = true)
    public PhanCongForm formMoi(Long maDon) {
        DonHang d = donDayDu(maDon);
        List<PhieuGiaoHang> phieu = phieuDAO.theoDon(d);
        if (d.getTrangThai() != TrangThaiDonHang.DA_XAC_NHAN && !laGiaoLai(d, phieu)) {
            throw new LoiNghiepVu(lyDoKhongPhanCong(d));
        }
        PhanCongForm f = new PhanCongForm();
        f.setMaDon(maDon);
        boolean noiThanh = !Boolean.FALSE.equals(d.getNoiThanh());
        f.setCachGiao(noiThanh ? PhanCongForm.NHAN_VIEN : PhanCongForm.VAN_CHUYEN);
        f.setLoaiViec(noiThanh && Boolean.TRUE.equals(d.getCanLapDat()) ? LoaiViecGiao.GIAO_LAP : LoaiViecGiao.GIAO);
        f.setNgayHen(LocalDate.now().plusDays(1));
        f.setGioBatDau(LocalTime.of(8, 0));
        f.setGioKetThuc(LocalTime.of(10, 0));
        return f;
    }

    private static String lyDoKhongPhanCong(DonHang d) {
        if (d.getTrangThai() == TrangThaiDonHang.DANG_GIAO) {
            return "Đơn " + G4Chung.maDon(d.getMaDonHang()) + " đang giao theo phiếu đã xếp: chỉ xếp lại khi lần giao trước "
                    + "không thành công (khách hẹn giao lại); muốn đổi giờ thì dùng \"Đổi lịch\" trên phiếu";
        }
        return "Đơn " + G4Chung.maDon(d.getMaDonHang()) + " đang \"" + d.getTrangThai().getNhan()
                + "\": chỉ phân công giao lắp cho đơn Đã xác nhận";
    }

    @Transactional(readOnly = true)
    public PhanCongForm formSua(Long maPhieu) {
        PhieuGiaoHang p = layPhieu(maPhieu);
        if (p.getTrangThai() != TrangThaiPhieuGiao.DA_PHAN_CONG) {
            throw new LoiNghiepVu("Phiếu đã \"" + p.getTrangThai().getNhan() + "\", không đổi lịch được");
        }
        PhanCongForm f = new PhanCongForm();
        f.setMaDon(p.getDonHang().getMaDonHang());
        f.setMaPhieu(maPhieu);
        f.setLoaiViec(p.getLoaiViec());
        f.setCachGiao(p.getNhanVienGiao() != null ? PhanCongForm.NHAN_VIEN : PhanCongForm.VAN_CHUYEN);
        f.setMaNhanVien(p.getNhanVienGiao() == null ? null : p.getNhanVienGiao().getMaNhanVien());
        f.setMaNhanVienDiCung(p.getNhanVienDiCung() == null ? null : p.getNhanVienDiCung().getMaNhanVien());
        f.setDonViVanChuyen(p.getDonViVanChuyen());
        f.setMaVanDon(p.getMaVanDon());
        f.setNgayHen(p.getNgayHen());
        f.setGioBatDau(p.getGioBatDau());
        f.setGioKetThuc(p.getGioKetThuc());
        return f;
    }

    @Transactional(readOnly = true)
    public List<LichSuDoiLich> lichSuDoiLich(Long maPhieu) {
        return maPhieu == null ? List.of() : doiLichDAO.theoPhieu(maPhieu);
    }

    private PhieuGiaoHang layPhieu(Long ma) {
        return phieuDAO.layDayDu(ma).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiếu giao PG" + ma));
    }

    private List<PhieuGiaoHang> trungLich(Long maNhanVien, LocalDate ngay, LocalTime bd, LocalTime kt, Long boQua) {
        List<PhieuGiaoHang> kq = new ArrayList<>();
        for (PhieuGiaoHang p : phieuDAO.lichNgay(ngay, maNhanVien)) {
            if (conHieuLuc(p) && !p.getMaPhieuGiao().equals(boQua) && p.getGioBatDau().isBefore(kt) && bd.isBefore(p.getGioKetThuc())) {
                kq.add(p);
            }
        }
        return kq;
    }

    private String khungTrongGanNhat(Long maNhanVien, LocalDate ngay, LocalTime bd, LocalTime kt, Long boQua) {
        long phut = Duration.between(bd, kt).toMinutes();
        LocalTime tot = null;
        long lech = Long.MAX_VALUE;
        for (LocalTime t = GIO_MO_CUA; !t.plusMinutes(phut).isAfter(GIO_DONG_CUA); t = t.plusMinutes(30)) {
            if (LocalDateTime.of(ngay, t).isBefore(LocalDateTime.now())) {
                continue;
            }
            if (trungLich(maNhanVien, ngay, t, t.plusMinutes(phut), boQua).isEmpty()) {
                long l = Math.abs(Duration.between(bd, t).toMinutes());
                if (l < lech) {
                    lech = l;
                    tot = t;
                }
            }
            if (t.plusMinutes(30).isBefore(t)) {
                break;
            }
        }
        return tot == null ? "không còn khung trống trong ngày" : tot + "–" + tot.plusMinutes(phut);
    }

    private void moTaTrung(NhanVien n, PhanCongForm f, List<String> trung) {
        for (PhieuGiaoHang p : trungLich(n.getMaNhanVien(), f.getNgayHen(), f.getGioBatDau(), f.getGioKetThuc(), f.getMaPhieu())) {
            trung.add("Nhân viên " + n.getHoTen() + " đã có đơn " + G4Chung.maDon(p.getDonHang().getMaDonHang())
                    + " lúc " + p.getGioBatDau() + "–" + p.getGioKetThuc() + ", địa chỉ " + p.getDonHang().getDiaChiGiao());
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public KetQuaPhanCong phanCong(PhanCongForm f) {
        NhanVien nguoiXep = taiKhoanBUS.batBuocNhanVien();
        donHangBUS.khoa(f.getMaDon());
        if (f.getMaPhieu() != null) {
            phieuDAO.khoa(List.of(f.getMaPhieu()));
        }
        DonHang don = donDayDu(f.getMaDon());
        List<PhieuGiaoHang> phieuCuaDon = phieuDAO.theoDon(don);
        PhieuGiaoHang phieu = f.getMaPhieu() == null ? new PhieuGiaoHang() : layPhieu(f.getMaPhieu());
        boolean doiLich = f.getMaPhieu() != null;
        if (doiLich) {
            if (!phieu.getDonHang().getMaDonHang().equals(don.getMaDonHang())) {
                throw new LoiNghiepVu("Phiếu không thuộc đơn này");
            }
            if (phieu.getTrangThai() != TrangThaiPhieuGiao.DA_PHAN_CONG) {
                throw new LoiNghiepVu("Phiếu đã \"" + phieu.getTrangThai().getNhan() + "\", không đổi lịch được");
            }
            if (don.getTrangThai() != TrangThaiDonHang.DA_XAC_NHAN && don.getTrangThai() != TrangThaiDonHang.DANG_GIAO) {
                throw new LoiNghiepVu("Đơn " + G4Chung.maDon(don.getMaDonHang()) + " đang \"" + don.getTrangThai().getNhan()
                        + "\", không đổi lịch được");
            }
        } else if (don.getTrangThai() != TrangThaiDonHang.DA_XAC_NHAN && !laGiaoLai(don, phieuCuaDon)) {
            throw new LoiNghiepVu(lyDoKhongPhanCong(don));
        }
        if (f.getLoaiViec() == null) {
            throw new LoiNghiepVu("Chọn loại việc");
        }
        if (f.getNgayHen() == null || f.getGioBatDau() == null || f.getGioKetThuc() == null) {
            throw new LoiNghiepVu("Nhập đủ ngày hẹn, giờ bắt đầu và giờ kết thúc");
        }
        if (!f.getGioKetThuc().isAfter(f.getGioBatDau())) {
            throw new LoiNghiepVu("Giờ kết thúc phải sau giờ bắt đầu");
        }
        if (LocalDateTime.of(f.getNgayHen(), f.getGioBatDau()).isBefore(LocalDateTime.now())) {
            throw new LoiNghiepVu("Chọn ngày giờ sau thời điểm hiện tại");
        }
        String lyDoDoi = null;
        if (doiLich) {
            lyDoDoi = G4Chung.gioiHan(G4Chung.batBuoc(f.getLyDoDoiLich(), "Nhập lý do đổi lịch (khách xin đổi giờ, chỗ lắp chưa sẵn sàng…)"),
                    255, "Lý do đổi lịch");
        }
        boolean noiThanh = !Boolean.FALSE.equals(don.getNoiThanh());
        boolean coLap = Boolean.TRUE.equals(don.getCanLapDat());
        boolean vanChuyen = PhanCongForm.VAN_CHUYEN.equals(f.getCachGiao());
        if (!noiThanh && !vanChuyen) {
            throw new LoiNghiepVu("Đơn giao tỉnh phải gửi đơn vị vận chuyển (QĐ2)");
        }
        if (noiThanh && vanChuyen) {
            throw new LoiNghiepVu("Đơn nội thành do nhân viên giao hàng – kỹ thuật của cửa hàng tự giao (QĐ2)");
        }
        if (vanChuyen && f.getLoaiViec() != LoaiViecGiao.GIAO) {
            throw new LoiNghiepVu("Đơn gửi đơn vị vận chuyển chỉ có loại việc Giao hàng, cửa hàng không lắp đặt");
        }
        if (!vanChuyen && coLap && f.getLoaiViec() == LoaiViecGiao.GIAO) {
            throw new LoiNghiepVu("Khách đã chọn lắp đặt: chọn Giao kèm lắp đặt, hoặc Khảo sát lắp đặt trước");
        }
        if (!coLap && f.getLoaiViec() != LoaiViecGiao.GIAO) {
            throw new LoiNghiepVu("Khách không chọn lắp đặt cho đơn này, chọn loại việc Giao hàng");
        }
        if (f.getLoaiViec() != LoaiViecGiao.KHAO_SAT && (!doiLich || phieu.getLoaiViec() == LoaiViecGiao.KHAO_SAT)) {
            boolean daCo = phieuCuaDon.stream()
                    .anyMatch(p -> laPhieuGiao(p) && conHieuLuc(p) && !p.getMaPhieuGiao().equals(f.getMaPhieu()));
            if (daCo) {
                throw new LoiNghiepVu("Đơn đã có phiếu giao còn hiệu lực, dùng \"Đổi lịch\" trên phiếu đó");
            }
        }
        NhanVien nguoiGiao = null;
        NhanVien diCung = null;
        String dvvc = null;
        List<String> trung = new ArrayList<>();
        List<String> nguoiTrong = new ArrayList<>();
        String khungTrong = null;
        if (vanChuyen) {
            dvvc = G4Chung.gioiHan(G4Chung.batBuoc(f.getDonViVanChuyen(), "Nhập tên đơn vị vận chuyển"), 80, "Đơn vị vận chuyển");
            if (f.getMaNhanVienDiCung() != null) {
                throw new LoiNghiepVu("Đơn gửi đơn vị vận chuyển không có người đi cùng");
            }
        } else {
            if (f.getMaNhanVien() == null) {
                throw new LoiNghiepVu("Chọn nhân viên giao hàng – kỹ thuật phụ trách");
            }
            List<NhanVien> dsGiao = nhanVienDAO.theoVai("NV_GIAO_HANG");
            nguoiGiao = dsGiao.stream().filter(n -> n.getMaNhanVien().equals(f.getMaNhanVien())).findFirst()
                    .orElseThrow(() -> new LoiNghiepVu("Người được chọn không phải nhân viên giao hàng – kỹ thuật"));
            if (f.getMaNhanVienDiCung() != null) {
                if (f.getMaNhanVienDiCung().equals(f.getMaNhanVien())) {
                    throw new LoiNghiepVu("Người đi cùng phải khác người phụ trách");
                }
                diCung = dsGiao.stream().filter(n -> n.getMaNhanVien().equals(f.getMaNhanVienDiCung())).findFirst()
                        .orElseThrow(() -> new LoiNghiepVu("Người đi cùng không phải nhân viên giao hàng – kỹ thuật"));
            }
            List<Long> canKhoa = new ArrayList<>(new TreeSet<>(diCung == null ? List.of(nguoiGiao.getMaNhanVien())
                    : List.of(nguoiGiao.getMaNhanVien(), diCung.getMaNhanVien())));
            nhanVienDAO.khoa(canKhoa);
            moTaTrung(nguoiGiao, f, trung);
            if (diCung != null) {
                moTaTrung(diCung, f, trung);
            }
            if (!trung.isEmpty()) {
                for (NhanVien n : dsGiao) {
                    if (!n.getMaNhanVien().equals(nguoiGiao.getMaNhanVien()) && (diCung == null || !n.getMaNhanVien().equals(diCung.getMaNhanVien()))
                            && trungLich(n.getMaNhanVien(), f.getNgayHen(), f.getGioBatDau(), f.getGioKetThuc(), f.getMaPhieu()).isEmpty()) {
                        nguoiTrong.add(n.getHoTen());
                    }
                }
                khungTrong = khungTrongGanNhat(nguoiGiao.getMaNhanVien(), f.getNgayHen(), f.getGioBatDau(), f.getGioKetThuc(), f.getMaPhieu());
                if (G4Chung.rong(f.getLyDoTrungLich()) == null) {
                    return new KetQuaPhanCong(false, trung, nguoiTrong, khungTrong, null);
                }
            }
        }
        if (doiLich) {
            boolean doi = !phieu.getNgayHen().equals(f.getNgayHen()) || !phieu.getGioBatDau().equals(f.getGioBatDau())
                    || !phieu.getGioKetThuc().equals(f.getGioKetThuc()) || !Objects.equals(phieu.getNhanVienGiao(), nguoiGiao)
                    || !Objects.equals(phieu.getNhanVienDiCung(), diCung) || !Objects.equals(phieu.getDonViVanChuyen(), dvvc)
                    || phieu.getLoaiViec() != f.getLoaiViec();
            if (!doi) {
                throw new LoiNghiepVu("Lịch mới giống lịch cũ, không có gì để đổi");
            }
            LichSuDoiLich ls = new LichSuDoiLich();
            ls.setPhieuGiao(phieu);
            ls.setThoiDiem(LocalDateTime.now());
            ls.setNguoiDoi(nguoiXep);
            ls.setNgayHenCu(phieu.getNgayHen());
            ls.setGioBatDauCu(phieu.getGioBatDau());
            ls.setGioKetThucCu(phieu.getGioKetThuc());
            ls.setNhanVienGiaoCu(phieu.getNhanVienGiao());
            ls.setNhanVienDiCungCu(phieu.getNhanVienDiCung());
            ls.setDonViVanChuyenCu(phieu.getDonViVanChuyen());
            ls.setLyDo(lyDoDoi);
            doiLichDAO.save(ls);
        }
        phieu.setDonHang(don);
        phieu.setLoaiViec(f.getLoaiViec());
        phieu.setNhanVienGiao(nguoiGiao);
        phieu.setNhanVienDiCung(diCung);
        phieu.setDonViVanChuyen(dvvc);
        phieu.setMaVanDon(vanChuyen ? G4Chung.gioiHan(G4Chung.rong(f.getMaVanDon()), 40, "Mã vận đơn") : null);
        phieu.setNgayHen(f.getNgayHen());
        phieu.setGioBatDau(f.getGioBatDau());
        phieu.setGioKetThuc(f.getGioKetThuc());
        phieu.setLyDoTrungLich(trung.isEmpty() ? null : G4Chung.gioiHan(G4Chung.rong(f.getLyDoTrungLich()), 255, "Lý do lưu khi trùng lịch"));
        phieu.setNguoiPhanCong(nguoiXep);
        if (phieu.getTrangThai() == null) {
            phieu.setTrangThai(TrangThaiPhieuGiao.DA_PHAN_CONG);
            phieu.setTienThuKhiGiao(0L);
        }
        phieuDAO.save(phieu);
        return new KetQuaPhanCong(true, trung, nguoiTrong, khungTrong, phieu.getMaPhieuGiao());
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> viecCuaToi() {
        NhanVien nv = taiKhoanBUS.batBuocNhanVien();
        return phieuDAO.viecDangCho(nv.getMaNhanVien());
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> viecDaXongCuaToi() {
        NhanVien nv = taiKhoanBUS.batBuocNhanVien();
        return phieuDAO.viecDaXong(nv.getMaNhanVien(), LocalDate.now().minusDays(SO_NGAY_VIEC_DA_XONG));
    }

    @Transactional(readOnly = true)
    public List<PhieuGiaoHang> vanChuyenDangCho() {
        return phieuDAO.vanChuyenDangCho();
    }

    private boolean duocCapNhat(PhieuGiaoHang p) {
        NhanVien nv = taiKhoanBUS.nhanVienHienTai().orElse(null);
        if (nv == null || p.getTrangThai() != TrangThaiPhieuGiao.DA_PHAN_CONG) {
            return false;
        }
        if (p.getNhanVienGiao() != null) {
            return taiKhoanBUS.coVai("NV_GIAO_HANG") && p.getNhanVienGiao().getMaNhanVien().equals(nv.getMaNhanVien());
        }
        return taiKhoanBUS.coVai("NV_BAN_HANG");
    }

    private long daTra(DonHang don) {
        long tra = 0;
        for (GiaoDichThanhToan g : giaoDichDAO.theoDon(don)) {
            if (g.getTrangThai() == TrangThaiGiaoDich.THANH_CONG && g.getLoai() != LoaiGiaoDich.HOAN_TIEN) {
                tra += g.getSoTien();
            }
        }
        return tra;
    }

    private boolean canBienBan(PhieuGiaoHang p, DonHang don) {
        return p.getLoaiViec() == LoaiViecGiao.GIAO_LAP
                || (p.getNhanVienGiao() != null && p.getLoaiViec() == LoaiViecGiao.GIAO && Boolean.TRUE.equals(don.getCanLapDat()));
    }

    public static boolean mienPhiLap(DonHang don) {
        return !Boolean.FALSE.equals(don.getNoiThanh()) && don.getTienHang() != null && don.getTienHang() > NGUONG_MIEN_PHI_LAP;
    }

    private List<SanPhamSerial> mayDangGiao(DonHang don) {
        Map<String, SanPhamSerial> kq = new LinkedHashMap<>();
        for (PhieuXuat x : phieuXuatDAO.theoDon(don)) {
            for (SanPhamSerial s : x.getSerial()) {
                if (s.getTrangThai() == TrangThaiSerial.DA_XUAT) {
                    kq.putIfAbsent(s.getSoSerial(), s);
                }
            }
        }
        return new ArrayList<>(kq.values());
    }

    @Transactional(readOnly = true)
    public ChiTietPhieu chiTietPhieu(Long maPhieu) {
        PhieuGiaoHang p = layPhieu(maPhieu);
        DonHang don = donDayDu(p.getDonHang().getMaDonHang());
        List<PhieuXuat> px = phieuXuatDAO.theoDon(don);
        PhieuLapDat bb = bienBanDAO.theoPhieuGiao(maPhieu).orElse(null);
        Map<Long, Integer> soLuong = new HashMap<>();
        Set<String> serialBb = new LinkedHashSet<>();
        List<BangGiaLapDat> bangGia = new ArrayList<>(bangGiaDAO.dangDung());
        if (bb != null) {
            for (ChiTietLapDat c : bb.getChiTiet()) {
                Hibernate.initialize(c.getMucLapDat());
                soLuong.put(c.getMucLapDat().getMaMuc(), c.getSoLuong());
                if (bangGia.stream().noneMatch(b -> b.getMaMuc().equals(c.getMucLapDat().getMaMuc()))) {
                    bangGia.add(c.getMucLapDat());
                }
            }
            bb.getMay().forEach(s -> serialBb.add(s.getSoSerial()));
        }
        long con = Math.max(0, (don.getTongTien() == null ? 0 : don.getTongTien()) - daTra(don));
        long goiY = con;
        if (bb != null) {
            goiY += bb.getPhiVatTu() + Math.max(0, bb.getPhiLapDat() - (don.getPhiLapDat() == null ? 0 : don.getPhiLapDat()));
        }
        if (p.getLoaiViec() == LoaiViecGiao.KHAO_SAT) {
            goiY = 0;
        }
        NhanVien nv = taiKhoanBUS.nhanVienHienTai().orElse(null);
        boolean diCung = nv != null && p.getNhanVienDiCung() != null && p.getNhanVienDiCung().getMaNhanVien().equals(nv.getMaNhanVien());
        return new ChiTietPhieu(p, don, px, bb, con, goiY, canBienBan(p, don), duocCapNhat(p), diCung, mayDangGiao(don), serialBb,
                bangGia, soLuong, mienPhiLap(don), doiLichDAO.theoPhieu(maPhieu), yeuCauDAO.loiChayThuDangMo(don));
    }

    private PhieuGiaoHang khoaPhieuDuocCapNhat(Long maPhieu) {
        Long maDon = phieuDAO.maDonCuaPhieu(maPhieu).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiếu giao PG" + maPhieu));
        donHangBUS.khoa(maDon);
        phieuDAO.khoa(List.of(maPhieu));
        PhieuGiaoHang p = layPhieu(maPhieu);
        if (p.getTrangThai() != TrangThaiPhieuGiao.DA_PHAN_CONG) {
            throw new LoiNghiepVu("Phiếu PG" + maPhieu + " đã \"" + p.getTrangThai().getNhan() + "\", không cập nhật lại được");
        }
        if (!duocCapNhat(p)) {
            throw new LoiNghiepVu(p.getNhanVienGiao() != null
                    ? "Phiếu này phân công cho " + p.getNhanVienGiao().getHoTen() + ", chỉ người đó cập nhật được"
                    : "Đơn gửi đơn vị vận chuyển do nhân viên bán hàng cập nhật");
        }
        return p;
    }

    @Transactional
    public void luuBienBan(Long maPhieu, String ketQuaChayThu, String tinhTrangCongTrinh, String phatSinh,
                           Map<Long, Integer> soLuongMuc, List<String> serialLap, Long phiPhatSinh, boolean khachDaKy) {
        PhieuGiaoHang p = khoaPhieuDuocCapNhat(maPhieu);
        DonHang don = donDayDu(p.getDonHang().getMaDonHang());
        if (!canBienBan(p, don)) {
            throw new LoiNghiepVu("Phiếu này không có việc lắp đặt");
        }
        if (p.getNhanVienGiao() == null) {
            throw new LoiNghiepVu("Đơn gửi đơn vị vận chuyển, cửa hàng không lắp đặt");
        }
        String ketQua = G4Chung.gioiHan(G4Chung.batBuoc(ketQuaChayThu, "Ghi kết quả chạy thử"), 255, "Kết quả chạy thử");
        long phatSinhTien = phiPhatSinh == null ? 0 : phiPhatSinh;
        if (phatSinhTien < 0) {
            throw new LoiNghiepVu("Phí lắp và phí vật tư không được âm");
        }
        String ps = G4Chung.gioiHan(G4Chung.rong(phatSinh), 255, "Phát sinh");
        if (phatSinhTien > 0 && ps == null) {
            throw new LoiNghiepVu("Có tiền phát sinh: ghi rõ việc, vật tư ngoài bảng giá đã báo giá khách");
        }
        Map<String, SanPhamSerial> mayCo = new LinkedHashMap<>();
        mayDangGiao(don).forEach(s -> mayCo.put(s.getSoSerial().toUpperCase(), s));
        Set<SanPhamSerial> mayLap = new LinkedHashSet<>();
        for (String so : serialLap == null ? List.<String>of() : serialLap) {
            String t = so == null ? "" : so.trim().toUpperCase();
            if (t.isEmpty()) {
                continue;
            }
            SanPhamSerial s = mayCo.get(t);
            if (s == null) {
                throw new LoiNghiepVu("Serial " + t + " không phải máy đang giao của đơn này");
            }
            mayLap.add(s);
        }
        if (mayLap.isEmpty()) {
            throw new LoiNghiepVu(mayCo.isEmpty() ? "Thủ kho chưa xuất máy cho đơn, chưa lập biên bản được"
                    : "Đánh dấu các máy đã lắp (đối chiếu serial trên máy)");
        }
        PhieuLapDat bb = bienBanDAO.theoPhieuGiao(maPhieu).orElseGet(PhieuLapDat::new);
        Map<Long, ChiTietLapDat> cu = new HashMap<>();
        for (ChiTietLapDat c : bb.getChiTiet()) {
            cu.put(c.getMucLapDat().getMaMuc(), c);
        }
        Map<Long, BangGiaLapDat> mucDuocChon = new HashMap<>();
        bangGiaDAO.dangDung().forEach(b -> mucDuocChon.put(b.getMaMuc(), b));
        cu.values().forEach(c -> mucDuocChon.putIfAbsent(c.getMucLapDat().getMaMuc(), c.getMucLapDat()));
        long congLap = 0;
        long vatTu = 0;
        Set<Long> giuLai = new java.util.HashSet<>();
        for (Map.Entry<Long, Integer> e : (soLuongMuc == null ? Map.<Long, Integer>of() : soLuongMuc).entrySet()) {
            int sl = e.getValue() == null ? 0 : e.getValue();
            if (sl < 0) {
                throw new LoiNghiepVu("Số lượng công lắp, vật tư không được âm");
            }
            if (sl == 0) {
                continue;
            }
            if (sl > SO_LUONG_MUC_TOI_DA) {
                throw new LoiNghiepVu("Số lượng mỗi mục tối đa " + SO_LUONG_MUC_TOI_DA);
            }
            BangGiaLapDat muc = mucDuocChon.get(e.getKey());
            if (muc == null) {
                throw new LoiNghiepVu("Mục công lắp, vật tư #" + e.getKey() + " không có trong bảng giá đang dùng");
            }
            ChiTietLapDat c = cu.get(muc.getMaMuc());
            if (c == null) {
                c = new ChiTietLapDat();
                c.setPhieuLapDat(bb);
                c.setMucLapDat(muc);
                c.setDonGia(muc.getDonGia());
                bb.getChiTiet().add(c);
            }
            c.setSoLuong(sl);
            giuLai.add(muc.getMaMuc());
            long thanhTien = c.getDonGia() * sl;
            if (muc.getLoai() == LoaiMucLapDat.CONG_LAP) {
                congLap += thanhTien;
            } else {
                vatTu += thanhTien;
            }
        }
        bb.getChiTiet().removeIf(c -> !giuLai.contains(c.getMucLapDat().getMaMuc()));
        bb.setPhieuGiao(p);
        bb.setKetQuaChayThu(ketQua);
        bb.setTinhTrangCongTrinh(G4Chung.gioiHan(G4Chung.rong(tinhTrangCongTrinh), 255, "Tình trạng công trình"));
        bb.setPhatSinh(ps);
        bb.setPhiLapDat(mienPhiLap(don) ? 0 : congLap);
        bb.setPhiPhatSinh(phatSinhTien);
        bb.setPhiVatTu(vatTu + phatSinhTien);
        bb.setKhachDaKy(khachDaKy);
        bb.setNgayLap(LocalDateTime.now());
        bb.getMay().clear();
        bb.getMay().addAll(mayLap);
        bienBanDAO.save(bb);
    }

    @Transactional
    public String mayLoiKhiChayThu(Long maPhieu, String soSerial, String moTaLoi) {
        NhanVien nv = taiKhoanBUS.batBuocNhanVien();
        PhieuGiaoHang p = khoaPhieuDuocCapNhat(maPhieu);
        DonHang don = donDayDu(p.getDonHang().getMaDonHang());
        if (!canBienBan(p, don) || p.getNhanVienGiao() == null) {
            throw new LoiNghiepVu("Phiếu này không có việc lắp đặt");
        }
        if (don.getTrangThai() != TrangThaiDonHang.DANG_GIAO) {
            throw new LoiNghiepVu("Đơn chưa xuất kho, chưa có máy để chạy thử");
        }
        String moTa = G4Chung.gioiHan(G4Chung.batBuoc(moTaLoi, "Ghi lỗi máy khi chạy thử"), 200, "Mô tả lỗi");
        String so = G4Chung.batBuoc(soSerial, "Chọn máy bị lỗi").toUpperCase();
        SanPhamSerial may = mayDangGiao(don).stream().filter(s -> s.getSoSerial().equalsIgnoreCase(so)).findFirst()
                .orElseThrow(() -> new LoiNghiepVu("Serial " + so + " không phải máy đang giao của đơn này"));
        PhieuLapDat bb = bienBanDAO.theoPhieuGiao(maPhieu).orElseGet(PhieuLapDat::new);
        String ketQua = "Máy lỗi khi chạy thử (serial " + may.getSoSerial() + "): " + moTa;
        bb.setPhieuGiao(p);
        bb.setKetQuaChayThu(G4Chung.gioiHan(ketQua, 255, "Kết quả chạy thử"));
        if (bb.getPhiLapDat() == null) {
            bb.setPhiLapDat(0L);
            bb.setPhiVatTu(0L);
            bb.setPhiPhatSinh(0L);
        }
        bb.setKhachDaKy(false);
        bb.setNgayLap(LocalDateTime.now());
        bb.getMay().add(may);
        bienBanDAO.save(bb);
        Long maYeuCau = doiTraBUS.ghiLoiChayThu(don, may, moTa, nv);
        String lyDo = "Máy lỗi khi chạy thử (serial " + may.getSoSerial() + "), đổi máy cùng mẫu theo yêu cầu #" + maYeuCau + ", hẹn lắp lại";
        p.setTrangThai(TrangThaiPhieuGiao.KHONG_THANH_CONG);
        p.setLyDoKhongThanhCong(G4Chung.gioiHan(lyDo, 255, "Lý do"));
        phieuDAO.save(p);
        G4Chung.noiGhiChu(don, "Hẹn lắp lại (phiếu PG" + maPhieu + "): " + lyDo);
        donDAO.save(don);
        return "Đã ghi máy " + may.getSoSerial() + " lỗi khi chạy thử: máy chuyển Trả về kho, tạo yêu cầu đổi máy #" + maYeuCau
                + " cho thủ kho xuất máy cùng mẫu. Đơn giữ Đang giao, quay về danh sách chờ phân công để hẹn lắp lại.";
    }

    @Transactional
    public String ketQuaKhaoSat(Long maPhieu, Boolean sanSangLap, String ketQua) {
        PhieuGiaoHang p = khoaPhieuDuocCapNhat(maPhieu);
        if (p.getLoaiViec() != LoaiViecGiao.KHAO_SAT) {
            throw new LoiNghiepVu("Phiếu này không phải buổi khảo sát lắp đặt");
        }
        if (sanSangLap == null) {
            throw new LoiNghiepVu("Chọn kết quả: chỗ lắp đã sẵn sàng hay chưa");
        }
        String kq = G4Chung.gioiHan(G4Chung.batBuoc(ketQua, "Ghi kết quả khảo sát (số đo tủ, khoét đá, điện, nước)"), 255, "Kết quả khảo sát");
        p.setKetQuaKhaoSat(kq);
        p.setSanSangLap(sanSangLap);
        p.setTrangThai(TrangThaiPhieuGiao.DA_KHAO_SAT);
        phieuDAO.save(p);
        String maDon = G4Chung.maDon(p.getDonHang().getMaDonHang());
        return sanSangLap
                ? "Đã ghi kết quả khảo sát đơn " + maDon + ": chỗ lắp sẵn sàng. Quản lý xếp buổi giao kèm lắp."
                : "Đã ghi kết quả khảo sát đơn " + maDon + ": chỗ lắp chưa sẵn sàng. Quản lý hẹn lại với khách khi công trình xong.";
    }

    @Transactional
    public String daGiao(Long maPhieu, Long tienThu) {
        NhanVien nv = taiKhoanBUS.batBuocNhanVien();
        PhieuGiaoHang p = khoaPhieuDuocCapNhat(maPhieu);
        DonHang don = donDayDu(p.getDonHang().getMaDonHang());
        if (p.getLoaiViec() == LoaiViecGiao.KHAO_SAT) {
            throw new LoiNghiepVu("Buổi khảo sát lắp đặt ghi bằng \"Ghi kết quả khảo sát\", không dùng nút Đã giao");
        }
        if (don.getTrangThai() != TrangThaiDonHang.DANG_GIAO) {
            throw new LoiNghiepVu("Đơn " + G4Chung.maDon(don.getMaDonHang()) + " đang \"" + don.getTrangThai().getNhan()
                    + "\": thủ kho chưa xuất kho nên chưa báo đã giao được");
        }
        long thu = tienThu == null ? 0 : tienThu;
        if (thu < 0) {
            throw new LoiNghiepVu("Tiền thu khi giao không được âm");
        }
        if (canBienBan(p, don)) {
            PhieuLapDat bb = bienBanDAO.theoPhieuGiao(maPhieu).orElse(null);
            if (bb == null || !Boolean.TRUE.equals(bb.getKhachDaKy())) {
                throw new LoiNghiepVu("Đơn có lắp đặt: lập biên bản lắp đặt và có chữ ký khách trước khi báo hoàn thành");
            }
        }
        List<String> chuaXuatMayDoi = doiTraBUS.hoanTatLoiChayThu(don);
        if (!chuaXuatMayDoi.isEmpty()) {
            throw new LoiNghiepVu("Thủ kho chưa xuất máy đổi cho yêu cầu " + String.join(", ", chuaXuatMayDoi)
                    + " (máy lỗi khi chạy thử), chưa báo đã giao được");
        }
        long con = Math.max(0, (don.getTongTien() == null ? 0 : don.getTongTien()) - daTra(don));
        p.setTienThuKhiGiao(thu);
        p.setTrangThai(TrangThaiPhieuGiao.DA_GIAO);
        phieuDAO.save(p);
        if (thu > 0) {
            GiaoDichThanhToan g = new GiaoDichThanhToan();
            g.setDonHang(don);
            g.setLoai(LoaiGiaoDich.THANH_TOAN);
            g.setSoTien(thu);
            g.setPhuongThuc(p.getDonViVanChuyen() != null ? "Thu hộ qua vận chuyển" : "Tiền mặt khi giao");
            g.setTrangThai(TrangThaiGiaoDich.THANH_CONG);
            g.setThoiDiem(LocalDateTime.now());
            giaoDichDAO.save(g);
        }
        if (thu >= con) {
            don.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
        }
        if (don.getSoHoaDon() == null) {
            don.setSoHoaDon(String.format("HD%07d", don.getMaDonHang()));
        }
        int soMay = 0;
        LocalDateTime bayGio = LocalDateTime.now();
        for (SanPhamSerial s : mayDangGiao(don)) {
            s.setNgayBan(bayGio);
            s.setDonHangBan(don);
            serialBUS.doiTrangThai(s, TrangThaiSerial.DA_BAN);
            soMay++;
        }
        donHangBUS.doiTrangThai(don, TrangThaiDonHang.HOAN_THANH, nv,
                "Đã giao" + (thu > 0 ? ", thu khi giao " + G4Chung.tien(thu) : ""));
        String kq = "Đã ghi giao xong đơn " + G4Chung.maDon(don.getMaDonHang()) + ", " + soMay + " máy chuyển sang Đã bán.";
        if (thu < con) {
            kq += " Còn thiếu " + G4Chung.tien(con - thu) + " so với số phải thu, trạng thái thanh toán giữ nguyên.";
        }
        return kq;
    }

    @Transactional
    public String khongThanhCong(Long maPhieu, String lyDo, boolean henGiaoLai) {
        NhanVien nv = taiKhoanBUS.batBuocNhanVien();
        PhieuGiaoHang p = khoaPhieuDuocCapNhat(maPhieu);
        String ld = G4Chung.gioiHan(G4Chung.batBuoc(lyDo, "Ghi lý do không thành công"), 255, "Lý do");
        DonHang don = p.getDonHang();
        p.setTrangThai(TrangThaiPhieuGiao.KHONG_THANH_CONG);
        p.setLyDoKhongThanhCong(ld);
        phieuDAO.save(p);
        if (p.getLoaiViec() == LoaiViecGiao.KHAO_SAT) {
            return "Đã ghi buổi khảo sát không thành công. Quản lý xếp lại lịch.";
        }
        if (henGiaoLai || don.getTrangThai() != TrangThaiDonHang.DANG_GIAO) {
            G4Chung.noiGhiChu(don, (henGiaoLai ? "Hẹn giao lại (phiếu PG" + maPhieu + "): " : "Phiếu PG" + maPhieu + " không thành công: ") + ld);
            donDAO.save(don);
            return "Đã ghi phiếu không thành công, đơn " + G4Chung.maDon(don.getMaDonHang()) + " giữ \""
                    + don.getTrangThai().getNhan() + "\" và quay về danh sách chờ phân công.";
        }
        donHangBUS.doiTrangThai(don, TrangThaiDonHang.GIAO_KHONG_THANH_CONG, nv, "Giao không thành công: " + ld);
        return "Đơn " + G4Chung.maDon(don.getMaDonHang()) + " chuyển sang Giao không thành công; máy chờ thủ kho nhận lại về kho.";
    }

    @Transactional(readOnly = true)
    public PhieuIn phieuIn(Long maPhieu) {
        PhieuGiaoHang p = layPhieu(maPhieu);
        DonHang don = donDayDu(p.getDonHang().getMaDonHang());
        if (p.getLoaiViec() == LoaiViecGiao.KHAO_SAT) {
            throw new LoiNghiepVu("Buổi khảo sát không in phiếu giao hàng");
        }
        Map<Long, List<String>> serialTheoMau = new LinkedHashMap<>();
        for (SanPhamSerial s : mayDangGiao(don)) {
            serialTheoMau.computeIfAbsent(s.getSanPham().getMaSanPham(), k -> new ArrayList<>()).add(s.getSoSerial());
        }
        if (p.getTrangThai() == TrangThaiPhieuGiao.DA_GIAO) {
            for (PhieuXuat x : phieuXuatDAO.theoDon(don)) {
                for (SanPhamSerial s : x.getSerial()) {
                    if (s.getTrangThai() == TrangThaiSerial.DA_BAN && !serialTheoMau.computeIfAbsent(s.getSanPham().getMaSanPham(),
                            k -> new ArrayList<>()).contains(s.getSoSerial())) {
                        serialTheoMau.get(s.getSanPham().getMaSanPham()).add(s.getSoSerial());
                    }
                }
            }
        }
        List<DongPhieuIn> dong = new ArrayList<>();
        for (ChiTietDonHang ct : don.getChiTiet()) {
            dong.add(new DongPhieuIn(ct, serialTheoMau.getOrDefault(ct.getSanPham().getMaSanPham(), List.of())));
        }
        long con = Math.max(0, (don.getTongTien() == null ? 0 : don.getTongTien()) - daTra(don));
        return new PhieuIn(p, don, dong, con, nguoiGiao(p));
    }

    public record DongPhieuIn(ChiTietDonHang ct, List<String> serial) {
    }

    public record PhieuIn(PhieuGiaoHang phieu, DonHang don, List<DongPhieuIn> dong, long conPhaiThu, String nguoiGiao) {
    }
}
