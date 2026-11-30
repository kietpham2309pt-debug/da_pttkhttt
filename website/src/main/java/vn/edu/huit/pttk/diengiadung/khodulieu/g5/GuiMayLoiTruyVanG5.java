package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.PhieuGuiMayLoi;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiGuiHang;

public interface GuiMayLoiTruyVanG5 extends JpaRepository<PhieuGuiMayLoi, Long> {

    @Query("select p from PhieuGuiMayLoi p join fetch p.serial s join fetch s.sanPham join fetch p.nguoiGui left join fetch p.nhaCungCap where p.trangThai = :tt order by p.ngayGui asc")
    List<PhieuGuiMayLoi> theoTrangThai(@Param("tt") TrangThaiGuiHang tt);

    @Query("select p from PhieuGuiMayLoi p join fetch p.serial s join fetch s.sanPham join fetch p.nguoiGui left join fetch p.nhaCungCap left join fetch p.serialMoi left join fetch p.nguoiNhan where p.trangThai = :tt order by p.ngayNhanVe desc limit 10")
    List<PhieuGuiMayLoi> ganDay(@Param("tt") TrangThaiGuiHang tt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PhieuGuiMayLoi p where p.maPhieuGui = :ma")
    Optional<PhieuGuiMayLoi> khoa(@Param("ma") Long ma);

    @Query("select p from PhieuGuiMayLoi p left join fetch p.nhaCungCap where p.serial.soSerial = :so order by p.ngayGui asc")
    List<PhieuGuiMayLoi> theoSerial(@Param("so") String so);
}
