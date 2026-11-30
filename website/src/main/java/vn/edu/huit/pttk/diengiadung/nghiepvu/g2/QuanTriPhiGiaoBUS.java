package vn.edu.huit.pttk.diengiadung.nghiepvu.g2;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.KhuVucGiaoDAO;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.LoiNhapLieu;
import vn.edu.huit.pttk.diengiadung.thucthe.KhuVucGiao;

@Service
public class QuanTriPhiGiaoBUS {

    public static final long PHI_TOI_DA = 5_000_000L;

    private final KhuVucGiaoDAO khuVucDAO;

    public QuanTriPhiGiaoBUS(KhuVucGiaoDAO khuVucDAO) {
        this.khuVucDAO = khuVucDAO;
    }

    @Transactional(readOnly = true)
    public List<KhuVucGiao> danhSach() {
        return khuVucDAO.findAll(Sort.by("thuTu"));
    }

    @Transactional
    public int luu(Map<String, String> phiGiao, Map<String, String> mienPhiTu) {
        Map<String, String> loi = new LinkedHashMap<>();
        List<KhuVucGiao> ds = danhSach();
        for (KhuVucGiao kv : ds) {
            String ma = kv.getMaKhuVuc();
            Long phi = docSo(phiGiao.get(ma));
            String chuMien = mienPhiTu.get(ma);
            Long mien = chuMien == null || chuMien.isBlank() ? null : docSo(chuMien);
            if (phi == null || phi < 0 || phi > PHI_TOI_DA) {
                loi.put("phi-" + ma, "Phí giao là số từ 0 tới " + QuanTriSanPhamBUS.tien(PHI_TOI_DA) + ".");
            }
            if (chuMien != null && !chuMien.isBlank() && (mien == null || mien <= 0)) {
                loi.put("mien-" + ma, "Ngưỡng miễn phí là số lớn hơn 0, hoặc để trống nếu không miễn phí.");
            }
            if (loi.isEmpty()) {
                kv.setPhiGiao(phi);
                kv.setMienPhiTu(mien);
            }
        }
        if (!loi.isEmpty()) {
            throw new LoiNhapLieu(loi);
        }
        khuVucDAO.saveAll(ds);
        return ds.size();
    }

    private static Long docSo(String s) {
        if (s == null) {
            return null;
        }
        try {
            return Long.parseLong(s.trim().replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
