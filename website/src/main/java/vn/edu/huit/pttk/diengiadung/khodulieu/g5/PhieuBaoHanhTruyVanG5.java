package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuBaoHanh;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiBaoHanh;

public interface PhieuBaoHanhTruyVanG5 extends JpaRepository<PhieuBaoHanh, Long> {

    @Query(value = "select p from PhieuBaoHanh p join fetch p.serial s join fetch s.sanPham join fetch p.nhanVien where p.trangThai <> :tt order by p.ngayHenTra asc, p.maPhieu asc",
            countQuery = "select count(p) from PhieuBaoHanh p where p.trangThai <> :tt")
    Page<PhieuBaoHanh> khacTrangThai(@Param("tt") TrangThaiBaoHanh tt, Pageable trang);

    @Query("select count(p) from PhieuBaoHanh p where p.trangThai <> :tt and p.ngayHenTra < :homNay")
    long demQuaHan(@Param("tt") TrangThaiBaoHanh tt, @Param("homNay") LocalDate homNay);

    @Query(value = "select p from PhieuBaoHanh p join fetch p.serial s join fetch s.sanPham join fetch p.nhanVien where p.trangThai = :tt order by p.ngayTraKhach desc, p.maPhieu desc",
            countQuery = "select count(p) from PhieuBaoHanh p where p.trangThai = :tt")
    Page<PhieuBaoHanh> theoTrangThai(@Param("tt") TrangThaiBaoHanh tt, Pageable trang);

    @Query("select p from PhieuBaoHanh p join fetch p.nhanVien where p.serial.soSerial = :so order by p.ngayNhan asc, p.maPhieu asc")
    List<PhieuBaoHanh> theoSerial(@Param("so") String so);

    @Query("select p from PhieuBaoHanh p join fetch p.serial s join fetch s.sanPham left join fetch s.donHangBan join fetch p.nhanVien where p.maPhieu = :ma")
    Optional<PhieuBaoHanh> chiTiet(@Param("ma") Long ma);
}
