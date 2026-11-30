package vn.edu.huit.pttk.diengiadung.khodulieu;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.TinNhanTuVan;

public interface TinNhanTuVanDAO extends JpaRepository<TinNhanTuVan, Long> {

    @Query("select t from TinNhanTuVan t left join fetch t.nhanVien where t.phien.maPhien = :ma order by t.maTinNhan desc")
    List<TinNhanTuVan> moiNhatCuaPhien(@Param("ma") Long maPhien, Pageable trang);

    Optional<TinNhanTuVan> findFirstByPhien_MaPhienOrderByMaTinNhanDesc(Long maPhien);

    @Query("select count(t) from TinNhanTuVan t where t.phien.maPhien = :ma and t.nguoiGui = vn.edu.huit.pttk.diengiadung.thucthe.NguoiGuiTin.KHACH "
            + "and t.thoiDiem >= :tu")
    long demTinKhachTu(@Param("ma") Long maPhien, @Param("tu") LocalDateTime tu);
}
