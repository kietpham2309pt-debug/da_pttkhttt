package vn.edu.huit.pttk.diengiadung.khodulieu.g4;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.LichSuDoiLich;

public interface LichSuDoiLichTruyVanG4 extends JpaRepository<LichSuDoiLich, Long> {

    @Query("select l from LichSuDoiLich l join fetch l.nguoiDoi left join fetch l.nhanVienGiaoCu left join fetch l.nhanVienDiCungCu "
            + "where l.phieuGiao.donHang.maDonHang = :ma order by l.thoiDiem desc, l.maLichSu desc")
    List<LichSuDoiLich> theoDon(@Param("ma") Long maDonHang);

    @Query("select l from LichSuDoiLich l join fetch l.nguoiDoi left join fetch l.nhanVienGiaoCu left join fetch l.nhanVienDiCungCu "
            + "where l.phieuGiao.maPhieuGiao = :ma order by l.thoiDiem desc, l.maLichSu desc")
    List<LichSuDoiLich> theoPhieu(@Param("ma") Long maPhieuGiao);
}
