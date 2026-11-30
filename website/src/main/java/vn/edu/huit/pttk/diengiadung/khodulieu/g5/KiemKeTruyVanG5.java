package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietKiemKe;
import vn.edu.huit.pttk.diengiadung.thucthe.PhienKiemKe;

public interface KiemKeTruyVanG5 extends JpaRepository<PhienKiemKe, Long> {

    @Query(value = "select p from PhienKiemKe p join fetch p.nguoiLap order by p.thoiDiem desc, p.maPhien desc",
            countQuery = "select count(p) from PhienKiemKe p")
    Page<PhienKiemKe> trang(Pageable trang);

    @Query("select p from PhienKiemKe p join fetch p.nguoiLap where p.maPhien = :ma")
    Optional<PhienKiemKe> chiTiet(@Param("ma") Long ma);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PhienKiemKe p where p.maPhien = :ma")
    Optional<PhienKiemKe> khoa(@Param("ma") Long ma);

    @Query("select c from ChiTietKiemKe c join fetch c.sanPham sp where c.phien.maPhien = :ma order by sp.tenSanPham asc")
    List<ChiTietKiemKe> dongCuaPhien(@Param("ma") Long ma);

    @Query("select c.phien.maPhien, count(c), sum(case when c.soThucTe <> c.soHeThong then 1 else 0 end) from ChiTietKiemKe c where c.phien.maPhien in :ds group by c.phien.maPhien")
    List<Object[]> tongTheoPhien(@Param("ds") Collection<Long> ds);
}
