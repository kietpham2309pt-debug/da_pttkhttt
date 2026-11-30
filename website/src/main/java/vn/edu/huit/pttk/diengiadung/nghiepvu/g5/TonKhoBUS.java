package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SanPhamTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SerialTruyVanG5;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

@Service
public class TonKhoBUS {

    public static final int TON_TOI_THIEU_MAC_DINH = 2;
    public static final int TON_TOI_THIEU_LON_NHAT = 999;

    public record DongTon(Long maSanPham, String tenSanPham, String model, String danhMuc, int tonToiThieu,
                          Map<TrangThaiSerial, Long> dem) {

        public long so(TrangThaiSerial tt) {
            return dem.getOrDefault(tt, 0L);
        }

        public long trongKho() {
            return so(TrangThaiSerial.TRONG_KHO);
        }

        public boolean duoiToiThieu() {
            return tonToiThieu > 0 && trongKho() <= tonToiThieu;
        }

        public long soLuongGoiY() {
            return Math.max(1, 2L * tonToiThieu - trongKho());
        }

        public long tong() {
            return dem.values().stream().mapToLong(Long::longValue).sum();
        }
    }

    private final SanPhamTruyVanG5 sanPhamDAO;
    private final SerialTruyVanG5 serialDAO;

    public TonKhoBUS(SanPhamTruyVanG5 sanPhamDAO, SerialTruyVanG5 serialDAO) {
        this.sanPhamDAO = sanPhamDAO;
        this.serialDAO = serialDAO;
    }

    public static int tonToiThieu(SanPham sp) {
        return sp.getTonToiThieu() == null ? TON_TOI_THIEU_MAC_DINH : sp.getTonToiThieu();
    }

    @Transactional(readOnly = true)
    public List<DongTon> tonTheoMau() {
        Map<Long, Map<TrangThaiSerial, Long>> dem = new HashMap<>();
        for (Object[] r : serialDAO.demTheoMauVaTrangThai()) {
            dem.computeIfAbsent((Long) r[0], k -> new EnumMap<>(TrangThaiSerial.class)).put((TrangThaiSerial) r[1], (Long) r[2]);
        }
        List<DongTon> kq = new ArrayList<>();
        for (SanPham sp : sanPhamDAO.tatCaTheoDanhMuc()) {
            kq.add(new DongTon(sp.getMaSanPham(), sp.getTenSanPham(), sp.getModel(), sp.getDanhMuc().getTenDanhMuc(), tonToiThieu(sp),
                    dem.getOrDefault(sp.getMaSanPham(), new EnumMap<>(TrangThaiSerial.class))));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> trongKhoTheoMau() {
        Map<Long, Long> kq = new HashMap<>();
        for (Object[] r : serialDAO.demTheoMauVaTrangThai()) {
            if (r[1] == TrangThaiSerial.TRONG_KHO) {
                kq.put((Long) r[0], (Long) r[2]);
            }
        }
        return kq;
    }

    @Transactional(rollbackFor = Exception.class)
    public int capNhatToiThieu(Map<Long, String> mucMoi) {
        Map<Long, Integer> doc = new HashMap<>();
        Map<Long, SanPham> theoMa = new HashMap<>();
        for (SanPham sp : sanPhamDAO.tatCaTheoDanhMuc()) {
            theoMa.put(sp.getMaSanPham(), sp);
        }
        for (Map.Entry<Long, String> e : mucMoi.entrySet()) {
            SanPham sp = theoMa.get(e.getKey());
            if (sp == null) {
                throw new LoiNghiepVu("Không tìm thấy mẫu máy #" + e.getKey() + ".");
            }
            String s = e.getValue() == null ? "" : e.getValue().trim();
            if (s.isEmpty()) {
                throw new LoiNghiepVu("Chưa nhập mức tồn tối thiểu của mẫu " + sp.getModel() + ".");
            }
            int muc;
            try {
                muc = Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                throw new LoiNghiepVu("Mức tồn tối thiểu của mẫu " + sp.getModel() + " phải là số nguyên.");
            }
            if (muc < 0 || muc > TON_TOI_THIEU_LON_NHAT) {
                throw new LoiNghiepVu("Mức tồn tối thiểu của mẫu " + sp.getModel() + " phải từ 0 đến " + TON_TOI_THIEU_LON_NHAT + ".");
            }
            doc.put(sp.getMaSanPham(), muc);
        }
        int doi = 0;
        for (Map.Entry<Long, Integer> e : doc.entrySet()) {
            SanPham sp = theoMa.get(e.getKey());
            if (tonToiThieu(sp) != e.getValue()) {
                sp.setTonToiThieu(e.getValue());
                sanPhamDAO.save(sp);
                doi++;
            }
        }
        return doi;
    }
}
