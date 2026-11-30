package vn.edu.huit.pttk.diengiadung.nghiepvu.khach;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.DiaChiGiaoHangDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.KhuVucGiaoDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.LanDongYDAO;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.KhachHangTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.KhuyenMaiTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.DonHangTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.khodulieu.khach.SanPhamTruyVanKhach;
import vn.edu.huit.pttk.diengiadung.nghiepvu.DonHangBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.GioHang;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.DiaChiGiaoHang;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.KhachHang;
import vn.edu.huit.pttk.diengiadung.thucthe.KhuVucGiao;
import vn.edu.huit.pttk.diengiadung.thucthe.KhuyenMai;
import vn.edu.huit.pttk.diengiadung.thucthe.LanDongY;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiKhuyenMai;
import vn.edu.huit.pttk.diengiadung.thucthe.MucDichDongY;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiThanhToan;

@Service
public class DatHangBUS {

    public static final int SO_LUONG_TOI_DA_MOT_DONG = 20;

    private final SanPhamTruyVanKhach sanPhamTV;
    private final KhuyenMaiTruyVanKhach khuyenMaiTV;
    private final KhachHangTruyVanKhach khachTV;
    private final DonHangTruyVanKhach donHangTV;
    private final DiaChiGiaoHangDAO diaChiDAO;
    private final KhuVucGiaoDAO khuVucDAO;
    private final LanDongYDAO dongYDAO;
    private final DonHangBUS donHangBUS;
    private final GiaBUS giaBUS;

    @PersistenceContext
    private EntityManager em;

    public DatHangBUS(SanPhamTruyVanKhach sanPhamTV, KhuyenMaiTruyVanKhach khuyenMaiTV, KhachHangTruyVanKhach khachTV,
                      DonHangTruyVanKhach donHangTV, DiaChiGiaoHangDAO diaChiDAO, KhuVucGiaoDAO khuVucDAO, LanDongYDAO dongYDAO,
                      DonHangBUS donHangBUS, GiaBUS giaBUS) {
        this.sanPhamTV = sanPhamTV;
        this.khuyenMaiTV = khuyenMaiTV;
        this.khachTV = khachTV;
        this.donHangTV = donHangTV;
        this.diaChiDAO = diaChiDAO;
        this.khuVucDAO = khuVucDAO;
        this.dongYDAO = dongYDAO;
        this.donHangBUS = donHangBUS;
        this.giaBUS = giaBUS;
    }

    @Transactional(readOnly = true)
    public void themVaoGio(GioHang gio, Long maSanPham, int soLuong, boolean lapDat) {
        if (soLuong < 1) {
            throw new LoiNghiepVu("Số lượng phải từ 1 trở lên.");
        }
        SanPham sp = sanPhamTV.findById(maSanPham).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy sản phẩm."));
        if (sp.getTrangThai() != TrangThaiSanPham.DANG_BAN || sp.getGiaBan() == null) {
            throw new LoiNghiepVu("Sản phẩm " + sp.getTenSanPham() + " hiện không bán.");
        }
        int ton = giaBUS.tonKhaDung(List.of(maSanPham)).getOrDefault(maSanPham, 0);
        int daCo = gio.getDong().getOrDefault(maSanPham, 0);
        if (ton <= 0) {
            throw new LoiNghiepVu("Sản phẩm " + sp.getTenSanPham() + " đang tạm hết hàng.");
        }
        int tong = daCo + soLuong;
        if (tong > ton) {
            throw new LoiNghiepVu("Sản phẩm " + sp.getTenSanPham() + " chỉ còn " + ton + " chiếc, giỏ của bạn đã có " + daCo + ".");
        }
        if (tong > SO_LUONG_TOI_DA_MOT_DONG) {
            throw new LoiNghiepVu("Mỗi mẫu máy đặt tối đa " + SO_LUONG_TOI_DA_MOT_DONG + " chiếc trên một đơn.");
        }
        gio.them(maSanPham, soLuong, lapDat && Boolean.TRUE.equals(sp.getCanLapDat()));
    }

    @Transactional(readOnly = true)
    public void suaSoLuong(GioHang gio, Long maSanPham, int soLuong) {
        if (soLuong <= 0) {
            gio.xoa(maSanPham);
            return;
        }
        if (soLuong > SO_LUONG_TOI_DA_MOT_DONG) {
            throw new LoiNghiepVu("Mỗi mẫu máy đặt tối đa " + SO_LUONG_TOI_DA_MOT_DONG + " chiếc trên một đơn.");
        }
        int ton = giaBUS.tonKhaDung(List.of(maSanPham)).getOrDefault(maSanPham, 0);
        int cu = gio.getDong().getOrDefault(maSanPham, 0);
        if (soLuong > cu && soLuong > ton) {
            throw new LoiNghiepVu("Mẫu máy này chỉ còn " + ton + " chiếc.");
        }
        gio.datSoLuong(maSanPham, soLuong);
    }

    @Transactional(readOnly = true)
    public MuaLai muaLai(GioHang gio, KhachHang kh, Long maDon) {
        DonHang don = donHangTV.layDayDu(maDon).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy đơn hàng."));
        if (kh == null || don.getKhachHang() == null || !don.getKhachHang().getMaKhachHang().equals(kh.getMaKhachHang())) {
            throw new LoiNghiepVu("Đơn này không thuộc tài khoản của bạn.");
        }
        if (don.getTrangThai() != TrangThaiDonHang.HOAN_THANH) {
            throw new LoiNghiepVu("Chỉ mua lại được từ đơn đã hoàn thành.");
        }
        Map<Long, Integer> canMua = new LinkedHashMap<>();
        Map<Long, String> tenLucBan = new LinkedHashMap<>();
        for (ChiTietDonHang ct : don.getChiTiet()) {
            canMua.merge(ct.getSanPham().getMaSanPham(), ct.getSoLuong(), Integer::sum);
            tenLucBan.putIfAbsent(ct.getSanPham().getMaSanPham(), ct.getTenSanPhamLucBan());
        }
        Map<Long, SanPham> theoMa = new LinkedHashMap<>();
        for (SanPham sp : sanPhamTV.theoMa(canMua.keySet())) {
            theoMa.put(sp.getMaSanPham(), sp);
        }
        Map<Long, Integer> ton = giaBUS.tonKhaDung(canMua.keySet());
        Map<Long, Integer> trongGio = gio.getDong();
        List<String> daThem = new ArrayList<>();
        List<String> boQua = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : canMua.entrySet()) {
            SanPham sp = theoMa.get(e.getKey());
            String ten = sp == null ? tenLucBan.get(e.getKey()) : sp.getTenSanPham();
            if (sp == null || sp.getTrangThai() != TrangThaiSanPham.DANG_BAN || sp.getGiaBan() == null) {
                boQua.add(ten + " (ngừng bán)");
                continue;
            }
            int daCo = trongGio.getOrDefault(sp.getMaSanPham(), 0);
            int conThem = Math.min(ton.getOrDefault(sp.getMaSanPham(), 0), SO_LUONG_TOI_DA_MOT_DONG) - daCo;
            if (ton.getOrDefault(sp.getMaSanPham(), 0) <= 0) {
                boQua.add(ten + " (tạm hết hàng)");
                continue;
            }
            if (conThem <= 0) {
                boQua.add(ten + " (giỏ đã có đủ số còn bán)");
                continue;
            }
            int so = Math.min(e.getValue(), conThem);
            gio.them(sp.getMaSanPham(), so, Boolean.TRUE.equals(sp.getCanLapDat()));
            daThem.add(ten + " × " + so);
            if (so < e.getValue()) {
                boQua.add(ten + " (chỉ thêm được " + so + " trên " + e.getValue() + " chiếc)");
            }
        }
        return new MuaLai(don.getMaDonHang(), daThem, boQua);
    }

    @Transactional(readOnly = true)
    public List<KhuVucGiao> dsKhuVuc() {
        return khuVucDAO.findAll(Sort.by("thuTu"));
    }

    @Transactional(readOnly = true)
    public BangTinh tinh(GioHang gio, String maKhuVuc, String maGiamGia) {
        Map<Long, Integer> dongGio = gio.getDong();
        List<DongGio> dong = new ArrayList<>();
        if (!dongGio.isEmpty()) {
            Map<Long, SanPham> theoMa = new LinkedHashMap<>();
            for (SanPham sp : sanPhamTV.theoMa(dongGio.keySet())) {
                theoMa.put(sp.getMaSanPham(), sp);
            }
            List<SanPham> coThuTu = new ArrayList<>();
            for (Long ma : dongGio.keySet()) {
                if (theoMa.containsKey(ma)) {
                    coThuTu.add(theoMa.get(ma));
                } else {
                    gio.xoa(ma);
                }
            }
            for (TheSanPham the : giaBUS.dongThe(coThuTu)) {
                dong.add(new DongGio(the, dongGio.get(the.getMa()), gio.coLapDat(the.getMa())));
            }
        }
        String ma = maKhuVuc == null || maKhuVuc.isBlank() ? PhieuDatHang.KHU_VUC_NOI_THANH : maKhuVuc.trim();
        KhuVucGiao khuVuc = khuVucDAO.findById(ma).orElse(null);
        long tienHang = dong.stream().mapToLong(DongGio::getThanhTien).sum();
        long giamSp = dong.stream().mapToLong(DongGio::getGiam).sum();
        KhuyenMai maDung = null;
        long giamMa = 0;
        String loiMa = null;
        String ghiChu = null;
        if (maGiamGia != null && !maGiamGia.isBlank() && !dong.isEmpty()) {
            try {
                KhuyenMai km = giaBUS.kiemMaGiamGia(maGiamGia, tienHang - giamSp);
                long nen = dong.stream().filter(d -> GiaBUS.maApChoSanPham(km, d.getThe().getSanPham())).mapToLong(DongGio::getThanhTien).sum();
                if (nen <= 0) {
                    throw new LoiNghiepVu("Mã " + km.getMaCode() + " chỉ áp cho " + GiaBUS.phamViMa(km)
                            + ", giỏ của bạn chưa có mẫu máy nào thuộc phạm vi này.");
                }
                long giam = GiaBUS.giamMoiChiec(km, nen);
                if (giam > giamSp) {
                    maDung = km;
                    giamMa = giam;
                    if (giamSp > 0) {
                        ghiChu = "Mã " + km.getMaCode() + " giảm " + DinhDangTien.tien(giam) + ", lợi hơn khuyến mãi theo mẫu máy ("
                                + DinhDangTien.tien(giamSp) + ") nên đơn dùng mã và bỏ khuyến mãi theo mẫu máy. Mỗi đơn chỉ nhận một khuyến mãi giảm giá.";
                        dong = dong.stream().map(DongGio::boKhuyenMaiMau).collect(Collectors.toList());
                    }
                } else {
                    ghiChu = "Khuyến mãi theo mẫu máy đang giảm " + DinhDangTien.tien(giamSp) + ", lợi hơn mã " + km.getMaCode()
                            + " (giảm " + DinhDangTien.tien(giam) + ") nên đơn giữ khuyến mãi theo mẫu máy và không dùng mã. Mỗi đơn chỉ nhận một khuyến mãi giảm giá.";
                }
            } catch (LoiNghiepVu e) {
                loiMa = e.getMessage();
            }
        }
        return new BangTinh(dong, khuVuc, maDung, giamMa, loiMa, ghiChu);
    }

    @Transactional(readOnly = true)
    public List<DiaChiGiaoHang> soDiaChi(KhachHang kh) {
        return kh == null ? List.of() : khachTV.soDiaChi(kh.getMaKhachHang());
    }

    @Transactional(readOnly = true)
    public void dienTuDiaChiDaLuu(PhieuDatHang phieu, KhachHang kh) {
        if (phieu.getMaDiaChi() == null) {
            return;
        }
        DiaChiGiaoHang dc = diaChiDAO.findById(phieu.getMaDiaChi()).orElse(null);
        if (kh == null || dc == null || !dc.getKhachHang().getMaKhachHang().equals(kh.getMaKhachHang())) {
            phieu.setMaDiaChi(null);
            return;
        }
        phieu.setHoTen(dc.getHoTenNguoiNhan());
        phieu.setSoDienThoai(dc.getSoDienThoai());
        phieu.setDiaChi(dc.getDiaChi());
        phieu.setTinhThanh(dc.getTinhThanh());
        phieu.setQuanHuyen(dc.getQuanHuyen());
        if (dc.getKhuVuc() != null) {
            phieu.setKhuVuc(dc.getKhuVuc().getMaKhuVuc());
        } else if (Boolean.TRUE.equals(dc.getNoiThanh())) {
            phieu.setKhuVuc(PhieuDatHang.KHU_VUC_NOI_THANH);
        } else if (PhieuDatHang.KHU_VUC_NOI_THANH.equals(phieu.getKhuVuc())) {
            phieu.setKhuVuc(null);
        }
    }

    @Transactional(readOnly = true)
    public void dienMacDinh(PhieuDatHang phieu, KhachHang kh) {
        if (kh == null) {
            return;
        }
        phieu.setHoTen(kh.getHoTen());
        phieu.setSoDienThoai(kh.getSoDienThoai());
        phieu.setEmail(kh.getEmail());
        List<DiaChiGiaoHang> ds = khachTV.soDiaChi(kh.getMaKhachHang());
        if (!ds.isEmpty()) {
            phieu.setMaDiaChi(ds.get(0).getMaDiaChi());
            dienTuDiaChiDaLuu(phieu, kh);
        }
    }

    public void apLapDat(GioHang gio, PhieuDatHang phieu) {
        for (Long ma : gio.getDong().keySet()) {
            gio.datLapDat(ma, phieu.getLapDat().contains(ma));
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DonHang datHang(PhieuDatHang phieu, GioHang gio, KhachHang kh, boolean dongYDieuKien, boolean dongYXuLyDuLieu,
                           boolean dongYQuangCao, Long tongDaXem) {
        if (!dongYDieuKien || !dongYXuLyDuLieu) {
            throw new LoiNghiepVu("Bạn cần đồng ý điều kiện giao dịch và đồng ý cho cửa hàng dùng dữ liệu để giao hàng, bảo hành mới đặt được đơn.");
        }
        Map<String, String> loi = phieu.kiemTra();
        if (!loi.isEmpty()) {
            throw new LoiNghiepVu(loi.values().iterator().next());
        }
        if (gio.isTrong()) {
            throw new LoiNghiepVu("Giỏ hàng đang trống.");
        }
        sanPhamTV.khoaTheoThuTu(new TreeSet<>(gio.getDong().keySet()));
        if (phieu.getMaGiamGia() != null && !phieu.getMaGiamGia().isBlank()) {
            khuyenMaiTV.findFirstByMaCodeIgnoreCaseAndLoai(phieu.getMaGiamGia().trim(), LoaiKhuyenMai.MA_GIAM_GIA)
                    .filter(km -> km.getSoLuotToiDa() != null)
                    .ifPresent(km -> em.refresh(km, LockModeType.PESSIMISTIC_WRITE));
        }
        BangTinh bang = tinh(gio, phieu.getKhuVuc(), phieu.getMaGiamGia());
        if (bang.isTrong()) {
            throw new LoiNghiepVu("Giỏ hàng đang trống.");
        }
        if (bang.getKhuVuc() == null) {
            throw new LoiNghiepVu("Khu vực giao hàng không hợp lệ, bạn chọn lại khu vực.");
        }
        if (bang.isCoLoi()) {
            String ds = bang.getDong().stream().filter(d -> d.getLoi() != null)
                    .map(d -> d.getThe().getTen() + " (" + d.getLoi().toLowerCase() + ")").collect(Collectors.joining(", "));
            throw new LoiNghiepVu("Có mẫu máy không đặt được: " + ds + ". Bạn bỏ khỏi đơn hoặc sửa số lượng ở giỏ hàng.");
        }
        if (bang.getLoiMa() != null) {
            throw new LoiNghiepVu(bang.getLoiMa());
        }
        if (tongDaXem == null || tongDaXem != bang.getTongTien()) {
            throw new LoiNghiepVu("Giá hoặc khuyến mãi vừa thay đổi, tổng tiền mới là " + DinhDangTien.tien(bang.getTongTien()) + ". Bạn xem lại đơn rồi đặt lại.");
        }
        DonHang don = new DonHang();
        don.setKhachHang(kh);
        don.setHoTenNguoiNhan(phieu.getHoTen().trim());
        don.setSoDienThoaiNhan(phieu.getSoDienThoai().trim());
        don.setEmail(phieu.getEmail() == null || phieu.getEmail().isBlank() ? null : phieu.getEmail().trim());
        don.setDiaChiGiao(phieu.diaChiDayDu());
        don.setNoiThanh(bang.isNoiThanh());
        don.setCanLapDat(bang.isCoLapDat());
        LocalDateTime bayGio = LocalDateTime.now();
        don.setNgayDat(bayGio);
        don.setTienHang(bang.getTienHang());
        don.setTienGiam(bang.getTienGiam());
        don.setPhiGiao(bang.getPhiGiao());
        don.setPhiLapDat(bang.getPhiLapDat());
        don.setTongTien(bang.getTongTien());
        don.setTienCoc(bang.getTienCoc());
        don.setPhuongThucThanhToan(phieu.phuongThucEnum());
        don.setTrangThaiThanhToan(TrangThaiThanhToan.CHUA_THANH_TOAN);
        don.setTrangThai(TrangThaiDonHang.CHO_XAC_NHAN);
        KhuyenMai km = bang.getMaGiam();
        if (km == null) {
            km = bang.getDong().stream().filter(d -> d.getGiam() > 0).map(d -> d.getThe().getKhuyenMai()).findFirst().orElse(null);
        }
        don.setKhuyenMai(km);
        don.setGhiChu(ghiChu(phieu, bang));
        don.setDongYXuLyDuLieu(true);
        don.setDongYQuangCao(dongYQuangCao);
        for (DongGio d : bang.getDong()) {
            ChiTietDonHang ct = new ChiTietDonHang();
            ct.setDonHang(don);
            ct.setSanPham(d.getThe().getSanPham());
            ct.setTenSanPhamLucBan(d.getThe().getTen());
            ct.setSoLuong(d.getSoLuong());
            ct.setDonGia(d.getDonGia());
            don.getChiTiet().add(ct);
        }
        donHangTV.save(don);
        donHangBUS.ghiTaoMoi(don, null);
        if (bang.getMaGiam() != null) {
            khuyenMaiTV.congLuot(bang.getMaGiam().getMaKhuyenMai());
        }
        ghiDongY(MucDichDongY.DIEU_KIEN_GIAO_DICH, kh, don, bayGio);
        ghiDongY(MucDichDongY.XU_LY_DU_LIEU, kh, don, bayGio);
        if (dongYQuangCao) {
            ghiDongY(MucDichDongY.NHAN_TIN_KHUYEN_MAI, kh, don, bayGio);
        }
        if (kh != null && phieu.getMaDiaChi() == null && phieu.isLuuDiaChi()) {
            DiaChiGiaoHang dc = new DiaChiGiaoHang();
            dc.setKhachHang(kh);
            dc.setHoTenNguoiNhan(don.getHoTenNguoiNhan());
            dc.setSoDienThoai(don.getSoDienThoaiNhan());
            dc.setDiaChi(phieu.getDiaChi().trim());
            dc.setQuanHuyen(phieu.getQuanHuyen().trim());
            dc.setTinhThanh(phieu.getTinhThanh().trim());
            dc.setKhuVuc(bang.getKhuVuc());
            dc.setNoiThanh(don.getNoiThanh());
            dc.setMacDinh(khachTV.soDiaChi(kh.getMaKhachHang()).isEmpty());
            diaChiDAO.save(dc);
        }
        gio.xoaHet();
        return don;
    }

    private void ghiDongY(MucDichDongY mucDich, KhachHang kh, DonHang don, LocalDateTime luc) {
        LanDongY dy = new LanDongY();
        dy.setMucDich(mucDich);
        dy.setKhachHang(kh);
        dy.setDonHang(don);
        dy.setThoiDiem(luc);
        dongYDAO.save(dy);
    }

    private String ghiChu(PhieuDatHang phieu, BangTinh bang) {
        StringBuilder sb = new StringBuilder();
        if (phieu.getGhiChu() != null && !phieu.getGhiChu().isBlank()) {
            sb.append(phieu.getGhiChu().trim());
        }
        if (!bang.isNoiThanh()) {
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append("Khu vực giao: ").append(bang.getKhuVuc().getTenKhuVuc());
        }
        if (bang.isCoLapDat()) {
            String lap = bang.getDong().stream().filter(DongGio::isLapDat).map(d -> d.getThe().getTen()).collect(Collectors.joining(", "));
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append("Cần lắp: ").append(lap);
        }
        String kq = sb.toString();
        if (kq.length() > 500) {
            kq = kq.substring(0, 500);
        }
        return kq.isEmpty() ? null : kq;
    }

    public static class MuaLai {

        private final Long maDon;
        private final List<String> daThem;
        private final List<String> boQua;

        public MuaLai(Long maDon, List<String> daThem, List<String> boQua) {
            this.maDon = maDon;
            this.daThem = daThem;
            this.boQua = boQua;
        }

        public Long getMaDon() {
            return maDon;
        }

        public List<String> getDaThem() {
            return daThem;
        }

        public List<String> getBoQua() {
            return boQua;
        }
    }
}
