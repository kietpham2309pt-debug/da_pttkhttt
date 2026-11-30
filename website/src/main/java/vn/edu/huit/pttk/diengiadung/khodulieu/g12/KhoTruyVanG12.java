package vn.edu.huit.pttk.diengiadung.khodulieu.g12;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuBaoHanh;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

public interface KhoTruyVanG12 extends JpaRepository<SanPhamSerial, String> {

    @Query("select s.sanPham.maSanPham, s.trangThai, count(s) from SanPhamSerial s group by s.sanPham.maSanPham, s.trangThai")
    List<Object[]> demSerialTheoTrangThai();

    @Query("select p from PhieuBaoHanh p left join fetch p.serial s left join fetch s.sanPham "
            + "where p.trangThai <> vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiBaoHanh.DA_TRA_KHACH order by p.ngayNhan")
    List<PhieuBaoHanh> phieuBaoHanhDangMo();

    @Query("select count(p) from PhieuBaoHanh p where p.trangThai <> vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiBaoHanh.DA_TRA_KHACH")
    long demPhieuBaoHanhDangMo();

    @Query("select count(y) from YeuCauDoiTra y where y.trangThai = vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDoiTra.CHO_DUYET")
    long demDoiTraChoDuyet();

    @Query("select s.sanPham.maSanPham, sum(case when s.ngayNhap < :tu then 1 else 0 end), "
            + "sum(case when s.ngayNhap >= :tu and s.ngayNhap < :den then 1 else 0 end) "
            + "from SanPhamSerial s where s.ngayNhap < :den group by s.sanPham.maSanPham")
    List<Object[]> demNhapTheoKy(@Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den);

    @Query("select l.serial.sanPham.maSanPham, "
            + "sum(case when l.thoiDiem < :tu and l.trangThaiMoi = :kho then 1 else 0 end), "
            + "sum(case when l.thoiDiem < :tu and l.trangThaiCu = :kho then 1 else 0 end), "
            + "sum(case when l.thoiDiem >= :tu and l.trangThaiMoi = :kho then 1 else 0 end), "
            + "sum(case when l.thoiDiem >= :tu and l.trangThaiCu = :kho then 1 else 0 end) "
            + "from LichSuSerial l where l.thoiDiem < :den and (l.trangThaiMoi = :kho or l.trangThaiCu = :kho) "
            + "group by l.serial.sanPham.maSanPham")
    List<Object[]> demRaVaoKhoTheoKy(@Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, @Param("kho") TrangThaiSerial kho);
}
