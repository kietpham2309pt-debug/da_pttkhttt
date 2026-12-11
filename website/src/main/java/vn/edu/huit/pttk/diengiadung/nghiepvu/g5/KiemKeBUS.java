package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.DieuChinhTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.KiemKeTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.PhieuNhapTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SanPhamTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SerialTruyVanG5;
import vn.edu.huit.pttk.diengiadung.nghiepvu.KetQuaPhanTrang;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.SerialBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietKiemKe;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietPhieuNhap;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhienKiemKe;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.ThaoTacDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

@Service
public class KiemKeBUS {

    public record PhienDong(PhienKiemKe phien, long soMau, long soMauLech) {
    }

    public record DongKiemKeXem(ChiTietKiemKe dong, long daXuLy, List<SanPhamSerial> trongKho, List<ChiTietPhieuNhap> phieuNhapGanDay) {

        public int chenhLech() {
            return dong.getSoThucTe() - dong.getSoHeThong();
        }

        public long conPhaiXuLy() {
            return chenhLech() < 0 ? Math.max(0, -chenhLech() - daXuLy) : 0;
        }
    }

    public record PhienXem(PhienKiemKe phien, List<DongKiemKeXem> dong, List<DieuChinhBUS.DieuChinhXem> bienBan) {

        public long soMauLech() {
            return dong.stream().filter(d -> d.chenhLech() != 0).count();
        }
    }

    private final KiemKeTruyVanG5 kiemKeDAO;
    private final DieuChinhTruyVanG5 dieuChinhDAO;
    private final SanPhamTruyVanG5 sanPhamDAO;
    private final SerialTruyVanG5 serialDAO;
    private final PhieuNhapTruyVanG5 phieuNhapDAO;
    private final TonKhoBUS tonKhoBUS;
    private final DieuChinhBUS dieuChinhBUS;
    private final SerialBUS serialBUS;

    public KiemKeBUS(KiemKeTruyVanG5 kiemKeDAO, DieuChinhTruyVanG5 dieuChinhDAO, SanPhamTruyVanG5 sanPhamDAO, SerialTruyVanG5 serialDAO,
                     PhieuNhapTruyVanG5 phieuNhapDAO, TonKhoBUS tonKhoBUS, DieuChinhBUS dieuChinhBUS, SerialBUS serialBUS) {
        this.kiemKeDAO = kiemKeDAO;
        this.dieuChinhDAO = dieuChinhDAO;
        this.sanPhamDAO = sanPhamDAO;
        this.serialDAO = serialDAO;
        this.phieuNhapDAO = phieuNhapDAO;
        this.tonKhoBUS = tonKhoBUS;
        this.dieuChinhBUS = dieuChinhBUS;
        this.serialBUS = serialBUS;
    }

    @Transactional(readOnly = true)
    public KetQuaPhanTrang<PhienDong> trang(Integer trang) {
        return KetQuaPhanTrang.tu(kiemKeDAO.trang(KetQuaPhanTrang.yeuCau(trang, 5)), ds -> {
            Map<Long, Object[]> tong = new HashMap<>();
            if (!ds.isEmpty()) {
                for (Object[] r : kiemKeDAO.tongTheoPhien(ds.stream().map(PhienKiemKe::getMaPhien).toList())) {
                    tong.put((Long) r[0], r);
                }
            }
            List<PhienDong> kq = new ArrayList<>();
            for (PhienKiemKe p : ds) {
                Object[] r = tong.get(p.getMaPhien());
                kq.add(new PhienDong(p, r == null ? 0 : ((Number) r[1]).longValue(), r == null ? 0 : ((Number) r[2]).longValue()));
            }
            return kq;
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public Long lapPhien(Map<Long, String> soDem, String ghiChu, NhanVien nguoiLap) {
        String gc = ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim();
        if (gc != null && gc.length() > 255) {
            throw new LoiNghiepVu("Ghi chú kiểm kê dài quá 255 ký tự.");
        }
        PhienKiemKe p = new PhienKiemKe();
        p.setThoiDiem(LocalDateTime.now());
        p.setNguoiLap(nguoiLap);
        p.setGhiChu(gc);
        for (TonKhoBUS.DongTon d : tonKhoBUS.tonTheoMau()) {
            String s = soDem.get(d.maSanPham());
            if (s == null || s.isBlank()) {
                continue;
            }
            int thucTe;
            try {
                thucTe = Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                throw new LoiNghiepVu("Số đếm của mẫu " + d.model() + " không phải số nguyên.");
            }
            if (thucTe < 0) {
                throw new LoiNghiepVu("Số đếm của mẫu " + d.model() + " không được âm.");
            }
            ChiTietKiemKe c = new ChiTietKiemKe();
            c.setPhien(p);
            c.setSanPham(sanPhamDAO.getReferenceById(d.maSanPham()));
            c.setSoHeThong((int) d.trongKho());
            c.setSoThucTe(thucTe);
            p.getChiTiet().add(c);
        }
        if (p.getChiTiet().isEmpty()) {
            throw new LoiNghiepVu("Chưa nhập số đếm thực tế của mẫu máy nào.");
        }
        return kiemKeDAO.save(p).getMaPhien();
    }

    @Transactional(readOnly = true)
    public PhienXem xem(Long ma) {
        PhienKiemKe p = kiemKeDAO.chiTiet(ma).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiên kiểm kê #" + ma));
        List<DieuChinhBUS.DieuChinhXem> bienBan = dieuChinhBUS.cuaPhien(ma);
        Map<Long, Long> daXuLy = new HashMap<>();
        for (DieuChinhBUS.DieuChinhXem b : bienBan) {
            for (ChiTietDieuChinh c : b.chiTiet()) {
                if (c.getThaoTac() == ThaoTacDieuChinh.BO) {
                    daXuLy.merge(c.getSerial().getSanPham().getMaSanPham(), 1L, Long::sum);
                }
            }
        }
        List<DongKiemKeXem> dong = new ArrayList<>();
        for (ChiTietKiemKe c : kiemKeDAO.dongCuaPhien(ma)) {
            Long maSp = c.getSanPham().getMaSanPham();
            int lech = c.getSoThucTe() - c.getSoHeThong();
            List<SanPhamSerial> trongKho = lech < 0 ? serialDAO.theoMauVaTrangThai(maSp, TrangThaiSerial.TRONG_KHO) : List.of();
            List<ChiTietPhieuNhap> pn = lech > 0 ? phieuNhapDAO.dongGanNhatCuaMau(maSp) : List.of();
            dong.add(new DongKiemKeXem(c, daXuLy.getOrDefault(maSp, 0L), trongKho, pn));
        }
        return new PhienXem(p, dong, bienBan);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long lapBienBanHaoHut(Long maPhien, Long maSanPham, List<String> serial, String lyDo, NhanVien nguoiLap) {
        kiemKeDAO.khoa(maPhien).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiên kiểm kê #" + maPhien));
        Set<String> chon = new LinkedHashSet<>();
        for (String s : serial == null ? List.<String>of() : serial) {
            if (s != null && !s.isBlank()) {
                chon.add(s.trim().toUpperCase());
            }
        }
        List<SanPhamSerial> khoa = chon.isEmpty() ? List.of() : serialDAO.khoaNhieu(chon);
        PhienXem x = xem(maPhien);
        DongKiemKeXem d = x.dong().stream().filter(r -> r.dong().getSanPham().getMaSanPham().equals(maSanPham)).findFirst()
                .orElseThrow(() -> new LoiNghiepVu("Phiên kiểm kê #" + maPhien + " không có mẫu máy này."));
        SanPham sp = d.dong().getSanPham();
        if (d.chenhLech() >= 0) {
            throw new LoiNghiepVu("Mẫu " + sp.getModel() + " không thiếu so với hệ thống, không lập biên bản hao hụt.");
        }
        String ld = lyDo == null ? "" : lyDo.trim();
        if (ld.isEmpty()) {
            throw new LoiNghiepVu("Ghi lý do hao hụt (đã kiểm lại serial, phiếu nhập, phiếu xuất trong kỳ mà không tìm ra).");
        }
        if (ld.length() > 255) {
            throw new LoiNghiepVu("Lý do dài quá 255 ký tự.");
        }
        if (chon.isEmpty()) {
            throw new LoiNghiepVu("Chọn serial của những chiếc máy bị mất.");
        }
        if (chon.size() > d.conPhaiXuLy()) {
            throw new LoiNghiepVu("Mẫu " + sp.getModel() + " chỉ thiếu " + d.conPhaiXuLy() + " máy chưa xử lý, đã chọn " + chon.size() + ".");
        }
        Map<String, SanPhamSerial> theoSo = new HashMap<>();
        for (SanPhamSerial s : khoa) {
            theoSo.put(s.getSoSerial().toUpperCase(), s);
        }
        PhieuDieuChinh p = new PhieuDieuChinh();
        p.setLoai(LoaiDieuChinh.HAO_HUT);
        p.setPhien(x.phien());
        p.setLyDo(ld);
        p.setNgayLap(LocalDateTime.now());
        p.setNguoiLap(nguoiLap);
        for (String so : chon) {
            SanPhamSerial s = theoSo.get(so);
            if (s == null) {
                throw new LoiNghiepVu("Không tìm thấy máy có serial " + so + ".");
            }
            if (!s.getSanPham().getMaSanPham().equals(maSanPham)) {
                throw new LoiNghiepVu("Serial " + so + " không thuộc mẫu " + sp.getModel() + ".");
            }
            if (s.getTrangThai() != TrangThaiSerial.TRONG_KHO) {
                throw new LoiNghiepVu("Serial " + so + " đang \"" + s.getTrangThai().getNhan() + "\", chỉ ghi hao hụt máy đang Trong kho.");
            }
            serialBUS.doiTrangThai(s, TrangThaiSerial.DA_LOAI_BO);
            ChiTietDieuChinh c = new ChiTietDieuChinh();
            c.setPhieuDieuChinh(p);
            c.setSerial(s);
            c.setThaoTac(ThaoTacDieuChinh.BO);
            p.getChiTiet().add(c);
        }
        return dieuChinhDAO.save(p).getMaPhieuDieuChinh();
    }
}
