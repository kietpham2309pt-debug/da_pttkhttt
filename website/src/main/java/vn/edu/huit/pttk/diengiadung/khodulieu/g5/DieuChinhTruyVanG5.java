package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietDieuChinh;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuDieuChinh;

public interface DieuChinhTruyVanG5 extends JpaRepository<PhieuDieuChinh, Long> {

    @Query("select p from PhieuDieuChinh p join fetch p.nguoiLap where p.phieuNhap.maPhieuNhap = :ma order by p.ngayLap asc")
    List<PhieuDieuChinh> theoPhieuNhap(@Param("ma") Long ma);

    @Query("select p from PhieuDieuChinh p join fetch p.nguoiLap where p.phien.maPhien = :ma order by p.ngayLap asc")
    List<PhieuDieuChinh> theoPhien(@Param("ma") Long ma);

    @Query("select c from ChiTietDieuChinh c join fetch c.serial s join fetch s.sanPham where c.phieuDieuChinh.maPhieuDieuChinh in :ds order by c.maChiTietDieuChinh asc")
    List<ChiTietDieuChinh> chiTietCua(@Param("ds") Collection<Long> ds);
}
