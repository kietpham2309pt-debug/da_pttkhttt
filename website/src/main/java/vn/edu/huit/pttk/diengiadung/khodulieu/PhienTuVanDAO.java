package vn.edu.huit.pttk.diengiadung.khodulieu;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.PhienTuVan;

public interface PhienTuVanDAO extends JpaRepository<PhienTuVan, Long> {

    Optional<PhienTuVan> findFirstByKhachHang_MaKhachHangOrderByMaPhienDesc(Long maKhachHang);

    Optional<PhienTuVan> findByMaPhienKhach(String maPhienKhach);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PhienTuVan p where p.maPhien = :ma")
    Optional<PhienTuVan> khoaTheoMa(@Param("ma") Long ma);

    @Query("select p from PhienTuVan p left join fetch p.khachHang left join fetch p.nhanVien order by p.capNhatLuc desc, p.maPhien desc")
    List<PhienTuVan> moiNhat(Pageable trang);

    @Query("select p from PhienTuVan p left join fetch p.khachHang left join fetch p.nhanVien where p.maPhien = :ma")
    Optional<PhienTuVan> dayDu(@Param("ma") Long ma);

    @Query("select coalesce(sum(p.soChuaDocNhanVien), 0) from PhienTuVan p")
    long tongChuaDocNhanVien();
}
