package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.DieuChinhTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.PhieuNhapTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SerialTruyVanG5;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.SerialBUS;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietPhieuNhap;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuNhap;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.ThaoTacDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

@Service
public class DieuChinhBUS {

    public static final Set<TrangThaiSerial> DA_RA_KHOI_SO = EnumSet.of(TrangThaiSerial.DA_LOAI_BO, TrangThaiSerial.DA_TRA_NCC);

    public record DieuChinhXem(PhieuDieuChinh phieu, List<ChiTietDieuChinh> chiTiet) {

        public long soThem() {
            return chiTiet.stream().filter(c -> c.getThaoTac() == ThaoTacDieuChinh.THEM).count();
        }

        public long soBo() {
            return chiTiet.stream().filter(c -> c.getThaoTac() == ThaoTacDieuChinh.BO).count();
        }
    }

    private final DieuChinhTruyVanG5 dieuChinhDAO;
    private final PhieuNhapTruyVanG5 phieuNhapDAO;
    private final SerialTruyVanG5 serialDAO;
    private final SerialBUS serialBUS;

    public DieuChinhBUS(DieuChinhTruyVanG5 dieuChinhDAO, PhieuNhapTruyVanG5 phieuNhapDAO, SerialTruyVanG5 serialDAO, SerialBUS serialBUS) {
        this.dieuChinhDAO = dieuChinhDAO;
        this.phieuNhapDAO = phieuNhapDAO;
        this.serialDAO = serialDAO;
        this.serialBUS = serialBUS;
    }

    @Transactional(readOnly = true)
    public List<DieuChinhXem> cuaPhieuNhap(Long maPhieuNhap) {
        return gom(dieuChinhDAO.theoPhieuNhap(maPhieuNhap));
    }

    @Transactional(readOnly = true)
    public List<DieuChinhXem> cuaPhien(Long maPhien) {
        return gom(dieuChinhDAO.theoPhien(maPhien));
    }

    private List<DieuChinhXem> gom(List<PhieuDieuChinh> ds) {
        if (ds.isEmpty()) {
            return List.of();
        }
        Map<Long, List<ChiTietDieuChinh>> nhom = new HashMap<>();
        for (ChiTietDieuChinh c : dieuChinhDAO.chiTietCua(ds.stream().map(PhieuDieuChinh::getMaPhieuDieuChinh).toList())) {
            nhom.computeIfAbsent(c.getPhieuDieuChinh().getMaPhieuDieuChinh(), k -> new ArrayList<>()).add(c);
        }
        List<DieuChinhXem> kq = new ArrayList<>();
        for (PhieuDieuChinh p : ds) {
            kq.add(new DieuChinhXem(p, nhom.getOrDefault(p.getMaPhieuDieuChinh(), List.of())));
        }
        return kq;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long lapDieuChinhNhap(Long maPhieuNhap, Map<Long, String> serialThem, List<String> serialBo, String lyDo, NhanVien nguoiLap) {
        String ld = lyDo == null ? "" : lyDo.trim();
        if (ld.isEmpty()) {
            throw new LoiNghiepVu("Ghi lý do điều chỉnh (ghi nhầm serial, đếm sai số thực nhập…).");
        }
        if (ld.length() > 255) {
            throw new LoiNghiepVu("Lý do dài quá 255 ký tự.");
        }
        Set<String> bo = new LinkedHashSet<>();
        for (String s : serialBo == null ? List.<String>of() : serialBo) {
            if (s != null && !s.isBlank()) {
                bo.add(s.trim().toUpperCase());
            }
        }
        List<SanPhamSerial> daKhoa = bo.isEmpty() ? List.of() : serialDAO.khoaNhieu(bo);
        PhieuNhap pn = phieuNhapDAO.chiTiet(maPhieuNhap).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy phiếu nhập #" + maPhieuNhap));
        Map<Long, ChiTietPhieuNhap> dong = new LinkedHashMap<>();
        for (ChiTietPhieuNhap c : pn.getChiTiet()) {
            dong.put(c.getMaChiTietNhap(), c);
        }
        Map<Long, Long> conLai = new HashMap<>();
        for (SanPhamSerial s : serialDAO.theoPhieuNhap(maPhieuNhap)) {
            if (!DA_RA_KHOI_SO.contains(s.getTrangThai())) {
                conLai.merge(s.getChiTietNhap().getMaChiTietNhap(), 1L, Long::sum);
            }
        }
        Map<String, SanPhamSerial> theoSo = new HashMap<>();
        for (SanPhamSerial s : daKhoa) {
            theoSo.put(s.getSoSerial().toUpperCase(), s);
        }
        PhieuDieuChinh p = new PhieuDieuChinh();
        p.setLoai(LoaiDieuChinh.DIEU_CHINH_NHAP);
        p.setPhieuNhap(pn);
        p.setLyDo(ld);
        p.setNgayLap(LocalDateTime.now());
        p.setNguoiLap(nguoiLap);
        for (String so : bo) {
            SanPhamSerial s = theoSo.get(so);
            if (s == null) {
                throw new LoiNghiepVu("Không tìm thấy máy có serial " + so + ".");
            }
            if (!s.getChiTietNhap().getPhieuNhap().getMaPhieuNhap().equals(maPhieuNhap)) {
                throw new LoiNghiepVu("Serial " + so + " không thuộc phiếu nhập này.");
            }
            if (s.getTrangThai() != TrangThaiSerial.TRONG_KHO) {
                throw new LoiNghiepVu("Serial " + so + " đang \"" + s.getTrangThai().getNhan() + "\", chỉ bỏ được máy còn Trong kho.");
            }
            conLai.merge(s.getChiTietNhap().getMaChiTietNhap(), -1L, Long::sum);
            serialBUS.doiTrangThai(s, TrangThaiSerial.DA_LOAI_BO);
            ChiTietDieuChinh c = new ChiTietDieuChinh();
            c.setPhieuDieuChinh(p);
            c.setSerial(s);
            c.setThaoTac(ThaoTacDieuChinh.BO);
            p.getChiTiet().add(c);
        }
        Set<String> tatCaThem = new LinkedHashSet<>();
        Map<Long, List<String>> themTheoDong = new LinkedHashMap<>();
        for (Map.Entry<Long, String> e : (serialThem == null ? Map.<Long, String>of() : serialThem).entrySet()) {
            List<String> ds = PhieuNhapBUS.tachSerial(e.getValue());
            if (ds.isEmpty()) {
                continue;
            }
            ChiTietPhieuNhap c = dong.get(e.getKey());
            if (c == null) {
                throw new LoiNghiepVu("Dòng phiếu nhập #" + e.getKey() + " không thuộc phiếu này.");
            }
            for (String s : ds) {
                String loi = PhieuNhapBUS.loiDinhDang(s);
                if (loi != null) {
                    throw new LoiNghiepVu(loi);
                }
                if (bo.contains(s) || !tatCaThem.add(s)) {
                    throw new LoiNghiepVu("Serial " + s + " đã tồn tại (gõ trùng trên phiếu điều chỉnh).");
                }
            }
            long sau = conLai.getOrDefault(c.getMaChiTietNhap(), 0L) + ds.size();
            if (sau > c.getSoLuongChungTu()) {
                throw new LoiNghiepVu("Mẫu " + c.getSanPham().getModel() + ": sau điều chỉnh có " + sau + " máy, vượt số theo chứng từ ("
                        + c.getSoLuongChungTu() + "). Hàng giao bù lập phiếu nhập mới theo đơn đặt hàng.");
            }
            conLai.put(c.getMaChiTietNhap(), sau);
            themTheoDong.put(c.getMaChiTietNhap(), ds);
        }
        if (p.getChiTiet().isEmpty() && tatCaThem.isEmpty()) {
            throw new LoiNghiepVu("Phiếu điều chỉnh phải bỏ hoặc thêm ít nhất một serial.");
        }
        if (!tatCaThem.isEmpty()) {
            for (Object[] r : serialDAO.phieuNhapCuaSerial(tatCaThem)) {
                throw new LoiNghiepVu("Serial " + r[0] + " đã tồn tại (phiếu nhập #" + r[1] + ").");
            }
        }
        LocalDateTime bayGio = LocalDateTime.now();
        try {
            for (Map.Entry<Long, List<String>> e : themTheoDong.entrySet()) {
                ChiTietPhieuNhap c = dong.get(e.getKey());
                for (String so : e.getValue()) {
                    SanPhamSerial s = new SanPhamSerial();
                    s.setSoSerial(so);
                    s.setSanPham(c.getSanPham());
                    s.setChiTietNhap(c);
                    s.setNgayNhap(bayGio);
                    s.setTrangThai(TrangThaiSerial.TRONG_KHO);
                    serialDAO.themMoi(s);
                    ChiTietDieuChinh ct = new ChiTietDieuChinh();
                    ct.setPhieuDieuChinh(p);
                    ct.setSerial(s);
                    ct.setThaoTac(ThaoTacDieuChinh.THEM);
                    p.getChiTiet().add(ct);
                }
            }
            Long ma = dieuChinhDAO.save(p).getMaPhieuDieuChinh();
            dieuChinhDAO.flush();
            return ma;
        } catch (DataIntegrityViolationException ex) {
            throw new LoiNghiepVu("Chưa lưu được, thử lại: có serial vừa được người khác nhập vào hệ thống.");
        }
    }
}
