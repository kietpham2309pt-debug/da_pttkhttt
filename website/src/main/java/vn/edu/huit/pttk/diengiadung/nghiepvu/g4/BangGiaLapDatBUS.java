package vn.edu.huit.pttk.diengiadung.nghiepvu.g4;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g4.BangGiaLapDatTruyVanG4;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.BangGiaLapDat;
import vn.edu.huit.pttk.diengiadung.thucthe.LoaiMucLapDat;

@Service
public class BangGiaLapDatBUS {

    public static final long DON_GIA_TOI_DA = 100_000_000L;

    private final BangGiaLapDatTruyVanG4 bangGiaDAO;

    public BangGiaLapDatBUS(BangGiaLapDatTruyVanG4 bangGiaDAO) {
        this.bangGiaDAO = bangGiaDAO;
    }

    @Transactional(readOnly = true)
    public List<BangGiaLapDat> tatCa() {
        return bangGiaDAO.tatCa();
    }

    @Transactional
    public String luu(Long maMuc, String tenMuc, LoaiMucLapDat loai, String donVi, Long donGia, boolean dangDung) {
        String ten = G4Chung.gioiHan(G4Chung.batBuoc(tenMuc, "Nhập tên mục công lắp hoặc vật tư"), 120, "Tên mục");
        String dv = G4Chung.gioiHan(G4Chung.batBuoc(donVi, "Nhập đơn vị tính (lần, máy, mét, cái…)"), 20, "Đơn vị tính");
        if (loai == null) {
            throw new LoiNghiepVu("Chọn loại mục: công lắp hay vật tư");
        }
        if (donGia == null || donGia < 0) {
            throw new LoiNghiepVu("Đơn giá không được để trống hoặc âm");
        }
        if (donGia > DON_GIA_TOI_DA) {
            throw new LoiNghiepVu("Đơn giá quá lớn (tối đa " + G4Chung.tien(DON_GIA_TOI_DA) + ")");
        }
        BangGiaLapDat b;
        if (maMuc == null) {
            if (bangGiaDAO.existsByTenMucIgnoreCase(ten)) {
                throw new LoiNghiepVu("Đã có mục \"" + ten + "\" trong bảng giá");
            }
            b = new BangGiaLapDat();
        } else {
            b = bangGiaDAO.findById(maMuc).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy mục #" + maMuc));
            if (bangGiaDAO.existsByTenMucIgnoreCaseAndMaMucNot(ten, maMuc)) {
                throw new LoiNghiepVu("Đã có mục \"" + ten + "\" trong bảng giá");
            }
        }
        b.setTenMuc(ten);
        b.setLoai(loai);
        b.setDonVi(dv);
        b.setDonGia(donGia);
        b.setDangDung(dangDung);
        bangGiaDAO.save(b);
        return (maMuc == null ? "Đã thêm mục \"" : "Đã lưu mục \"") + ten + "\"" + (dangDung ? "." : " (ngừng dùng, không hiện trên biên bản mới).");
    }
}
