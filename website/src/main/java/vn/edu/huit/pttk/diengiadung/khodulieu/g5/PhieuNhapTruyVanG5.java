package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietPhieuNhap;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuNhap;

public interface PhieuNhapTruyVanG5 extends JpaRepository<PhieuNhap, Long> {

    @Query(value = "select p from PhieuNhap p join fetch p.nhaCungCap join fetch p.thuKho left join fetch p.donDat order by p.ngayNhap desc, p.maPhieuNhap desc",
            countQuery = "select count(p) from PhieuNhap p")
    Page<PhieuNhap> trang(Pageable trang);

    @Query("select c.phieuNhap.maPhieuNhap, sum(c.soLuongChungTu), sum(c.soLuongThucNhap), sum(c.soLuongThucNhap * c.donGiaNhap) from ChiTietPhieuNhap c where c.phieuNhap.maPhieuNhap in :ds group by c.phieuNhap.maPhieuNhap")
    List<Object[]> tongTheoPhieu(@Param("ds") Collection<Long> ds);

    @Query("select distinct p from PhieuNhap p join fetch p.nhaCungCap join fetch p.thuKho left join fetch p.donDat left join fetch p.chiTiet c left join fetch c.sanPham where p.maPhieuNhap = :ma")
    Optional<PhieuNhap> chiTiet(@Param("ma") Long ma);

    @Query("select c.donGiaNhap from ChiTietPhieuNhap c where c.sanPham.maSanPham = :ma order by c.maChiTietNhap desc limit 1")
    List<Long> donGiaGanNhat(@Param("ma") Long ma);

    @Query("select c from ChiTietPhieuNhap c join fetch c.phieuNhap p join fetch p.nhaCungCap where c.sanPham.maSanPham = :ma order by p.ngayNhap desc limit 5")
    List<ChiTietPhieuNhap> dongGanNhatCuaMau(@Param("ma") Long ma);
}
