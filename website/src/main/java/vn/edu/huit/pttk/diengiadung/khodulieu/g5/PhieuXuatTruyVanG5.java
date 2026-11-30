package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.DongPhieuXuat;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuXuat;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSerial;

public interface PhieuXuatTruyVanG5 extends JpaRepository<PhieuXuat, Long> {

    @Query(value = "select p from PhieuXuat p join fetch p.donHang join fetch p.thuKho order by p.ngayXuat desc, p.maPhieuXuat desc",
            countQuery = "select count(p) from PhieuXuat p")
    Page<PhieuXuat> trang(Pageable trang);

    @Query("select p.maPhieuXuat, count(s) from PhieuXuat p join p.serial s where p.maPhieuXuat in :ds group by p.maPhieuXuat")
    List<Object[]> demSerialTheoPhieu(@Param("ds") Collection<Long> ds);

    @Query("select distinct p from PhieuXuat p join fetch p.donHang join fetch p.thuKho left join fetch p.serial s left join fetch s.sanPham where p.maPhieuXuat = :ma")
    Optional<PhieuXuat> chiTiet(@Param("ma") Long ma);

    @Query("select d from DongPhieuXuat d join fetch d.sanPham where d.phieuXuat.maPhieuXuat = :ma")
    List<DongPhieuXuat> dongSoLuong(@Param("ma") Long ma);

    boolean existsByLyDoXuat(String lyDoXuat);

    @Query("select s.soSerial, d.maDonHang, p.maPhieuXuat from PhieuXuat p join p.serial s join p.donHang d where s.trangThai = :ts and d.trangThai = :td"
            + " and not exists (select p2.maPhieuXuat from PhieuXuat p2 join p2.serial s2 where s2 = s and p2.maPhieuXuat > p.maPhieuXuat) order by p.ngayXuat asc")
    List<Object[]> serialCuaDonTheoTrangThai(@Param("ts") TrangThaiSerial ts, @Param("td") TrangThaiDonHang td);
}
