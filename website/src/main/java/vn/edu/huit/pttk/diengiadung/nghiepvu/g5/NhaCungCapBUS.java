package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.NhaCungCapTruyVanG5;
import vn.edu.huit.pttk.diengiadung.khodulieu.g5.SanPhamTruyVanG5;
import vn.edu.huit.pttk.diengiadung.nghiepvu.KetQuaPhanTrang;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.thucthe.NhaCungCap;
import vn.edu.huit.pttk.diengiadung.thucthe.NhanVien;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;

@Service
public class NhaCungCapBUS {

    public static final int SO_NCC_TOI_DA_MOI_MAU = 2;

    public record NccNgan(Long ma, String ten, boolean dangHopTac) {
    }

    public record NccDong(NhaCungCap ncc, List<String> mauMay) {
    }

    private final NhaCungCapTruyVanG5 nhaCungCapDAO;
    private final SanPhamTruyVanG5 sanPhamDAO;

    public NhaCungCapBUS(NhaCungCapTruyVanG5 nhaCungCapDAO, SanPhamTruyVanG5 sanPhamDAO) {
        this.nhaCungCapDAO = nhaCungCapDAO;
        this.sanPhamDAO = sanPhamDAO;
    }

    @Transactional(readOnly = true)
    public KetQuaPhanTrang<NccDong> trang(Integer trang) {
        Map<Long, List<String>> mau = new HashMap<>();
        Map<Long, String> model = new HashMap<>();
        for (SanPham sp : sanPhamDAO.findAll()) {
            model.put(sp.getMaSanPham(), sp.getModel());
        }
        for (Object[] r : nhaCungCapDAO.nhaCungCapTheoMau()) {
            mau.computeIfAbsent((Long) r[1], k -> new ArrayList<>()).add(model.get((Long) r[0]));
        }
        return KetQuaPhanTrang.tu(nhaCungCapDAO.findAllByOrderByDangHopTacDescTenNhaCungCapAsc(KetQuaPhanTrang.yeuCau(trang)),
                ds -> ds.stream().map(n -> new NccDong(n, mau.getOrDefault(n.getMaNhaCungCap(), List.of()).stream().sorted().toList())).toList());
    }

    @Transactional(readOnly = true)
    public List<NhaCungCap> dangHopTac() {
        return nhaCungCapDAO.findByDangHopTacTrueOrderByTenNhaCungCapAsc();
    }

    @Transactional(readOnly = true)
    public NhaCungCap tim(Long ma) {
        return nhaCungCapDAO.findById(ma).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy nhà cung cấp #" + ma));
    }

    @Transactional(readOnly = true)
    public NhaCungCap kemMauMay(Long ma) {
        return nhaCungCapDAO.kemMauMay(ma).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy nhà cung cấp #" + ma));
    }

    @Transactional(readOnly = true)
    public Map<Long, List<NccNgan>> nccTheoMau() {
        Map<Long, List<NccNgan>> kq = new HashMap<>();
        for (Object[] r : nhaCungCapDAO.nhaCungCapTheoMau()) {
            kq.computeIfAbsent((Long) r[0], k -> new ArrayList<>()).add(new NccNgan((Long) r[1], (String) r[2], Boolean.TRUE.equals(r[3])));
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public List<SanPham> tatCaMau() {
        return sanPhamDAO.tatCaTheoDanhMuc();
    }

    @Transactional(readOnly = true)
    public long soChungTu(Long ma) {
        return nhaCungCapDAO.demPhieuNhap(ma) + nhaCungCapDAO.demDonDat(ma);
    }

    public void kiemCungCap(NhaCungCap ncc, Collection<SanPham> mau) {
        Map<Long, List<NccNgan>> theoMau = nccTheoMau();
        List<String> sai = new ArrayList<>();
        for (SanPham sp : mau) {
            boolean co = theoMau.getOrDefault(sp.getMaSanPham(), List.of()).stream().anyMatch(n -> n.ma().equals(ncc.getMaNhaCungCap()));
            if (!co) {
                sai.add(sp.getModel());
            }
        }
        if (!sai.isEmpty()) {
            throw new LoiNghiepVu("Nhà cung cấp \"" + ncc.getTenNhaCungCap() + "\" không cung cấp mẫu " + String.join(", ", sai)
                    + ". Mỗi mẫu máy chỉ đặt từ nhà cung cấp đã gắn với mẫu đó (QĐ2); chọn nhà cung cấp khác hoặc gắn mẫu ở trang Nhà cung cấp.");
        }
    }

    @Transactional
    public NhaCungCap luu(Long ma, String ten, String soDienThoai, String email, String diaChi, Collection<Long> maSanPham, NhanVien nguoiSua) {
        String t = ten == null ? "" : ten.trim().replaceAll("\\s+", " ");
        String sdt = soDienThoai == null ? "" : soDienThoai.replaceAll("[\\s.]", "");
        String mail = email == null || email.isBlank() ? null : email.trim();
        String dc = diaChi == null || diaChi.isBlank() ? null : diaChi.trim();
        if (t.isEmpty()) {
            throw new LoiNghiepVu("Chưa nhập tên nhà cung cấp.");
        }
        if (t.length() > 150) {
            throw new LoiNghiepVu("Tên nhà cung cấp dài quá 150 ký tự.");
        }
        if (!sdt.matches("0\\d{8,13}")) {
            throw new LoiNghiepVu("Số điện thoại phải bắt đầu bằng 0 và có 9–14 chữ số.");
        }
        if (mail != null && (mail.length() > 100 || !mail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))) {
            throw new LoiNghiepVu("Email không đúng định dạng.");
        }
        if (dc != null && dc.length() > 255) {
            throw new LoiNghiepVu("Địa chỉ dài quá 255 ký tự.");
        }
        boolean trung = ma == null ? nhaCungCapDAO.existsByTenNhaCungCapIgnoreCase(t)
                : nhaCungCapDAO.existsByTenNhaCungCapIgnoreCaseAndMaNhaCungCapNot(t, ma);
        if (trung) {
            throw new LoiNghiepVu("Đã có nhà cung cấp tên \"" + t + "\".");
        }
        Set<Long> chon = new LinkedHashSet<>(maSanPham == null ? List.of() : maSanPham);
        List<SanPham> mauChon = sanPhamDAO.findAllById(chon);
        if (mauChon.size() != chon.size()) {
            throw new LoiNghiepVu("Có mẫu máy không còn trong danh mục, tải lại trang rồi chọn lại.");
        }
        NhaCungCap n = ma == null ? new NhaCungCap() : kemMauMay(ma);
        Map<Long, List<NccNgan>> theoMau = nccTheoMau();
        List<String> qua = new ArrayList<>();
        for (SanPham sp : mauChon) {
            List<NccNgan> khac = theoMau.getOrDefault(sp.getMaSanPham(), List.of()).stream()
                    .filter(x -> ma == null || !x.ma().equals(ma)).toList();
            if (khac.size() >= SO_NCC_TOI_DA_MOI_MAU) {
                qua.add(sp.getModel() + " (" + khac.stream().map(NccNgan::ten).collect(Collectors.joining(", ")) + ")");
            }
        }
        if (!qua.isEmpty()) {
            throw new LoiNghiepVu("Mỗi mẫu máy chỉ đặt từ 1–2 nhà cung cấp (QĐ2); mẫu đã đủ 2 nhà cung cấp: " + String.join("; ", qua) + ".");
        }
        if (ma != null) {
            List<String> mo = new ArrayList<>();
            for (SanPham sp : n.getSanPham()) {
                if (chon.contains(sp.getMaSanPham())) {
                    continue;
                }
                long conLai = theoMau.getOrDefault(sp.getMaSanPham(), List.of()).stream().filter(x -> !x.ma().equals(ma)).count();
                if (conLai == 0) {
                    mo.add(sp.getModel());
                }
            }
            if (!mo.isEmpty()) {
                throw new LoiNghiepVu("Bỏ gắn thì mẫu " + String.join(", ", mo)
                        + " không còn nhà cung cấp nào; mỗi mẫu cần ít nhất 1 nhà cung cấp (QĐ2). Gắn mẫu đó cho nhà cung cấp khác trước.");
            }
        }
        if (ma == null) {
            n.setDangHopTac(true);
        }
        n.setTenNhaCungCap(t);
        n.setSoDienThoai(sdt);
        n.setEmail(mail);
        n.setDiaChi(dc);
        n.getSanPham().clear();
        n.getSanPham().addAll(mauChon);
        n.setNguoiCapNhat(nguoiSua);
        n.setNgayCapNhat(LocalDateTime.now());
        return nhaCungCapDAO.save(n);
    }

    @Transactional
    public void doiHopTac(Long ma, boolean dangHopTac, NhanVien nguoiSua) {
        NhaCungCap n = tim(ma);
        n.setDangHopTac(dangHopTac);
        n.setNguoiCapNhat(nguoiSua);
        n.setNgayCapNhat(LocalDateTime.now());
        nhaCungCapDAO.save(n);
    }

    @Transactional
    public void xoa(Long ma) {
        NhaCungCap n = kemMauMay(ma);
        if (soChungTu(ma) > 0) {
            throw new LoiNghiepVu("Nhà cung cấp \"" + n.getTenNhaCungCap()
                    + "\" đã có đơn đặt hàng hoặc phiếu nhập nên không xoá được; hãy chọn \"Ngừng hợp tác\".");
        }
        n.getSanPham().clear();
        nhaCungCapDAO.delete(n);
    }
}
