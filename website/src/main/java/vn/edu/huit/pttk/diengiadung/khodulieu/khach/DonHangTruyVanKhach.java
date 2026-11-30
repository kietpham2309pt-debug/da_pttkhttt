package vn.edu.huit.pttk.diengiadung.khodulieu.khach;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.DonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.PhuongThucThanhToan;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiDonHang;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiThanhToan;

public interface DonHangTruyVanKhach extends JpaRepository<DonHang, Long> {

    @Query("select distinct d from DonHang d left join fetch d.chiTiet c left join fetch c.sanPham sp left join fetch sp.thuongHieu left join fetch d.khachHang where d.maDonHang = :ma")
    Optional<DonHang> layDayDu(@Param("ma") Long maDonHang);

    @Query("select d from DonHang d where d.khachHang.maKhachHang = :kh order by d.ngayDat desc")
    List<DonHang> cuaKhach(@Param("kh") Long maKhachHang);

    @Query("select distinct d from DonHang d join fetch d.chiTiet c join fetch c.sanPham where d.khachHang.maKhachHang = :kh and d.trangThai = :tt order by d.ngayDat desc")
    List<DonHang> cuaKhachTheoTrangThai(@Param("kh") Long maKhachHang, @Param("tt") TrangThaiDonHang trangThai);

    @Query("select d.maDonHang from DonHang d where d.trangThai = :tt and d.phuongThucThanhToan = :pt and d.trangThaiThanhToan = :ttt and d.ngayDat < :moc order by d.maDonHang")
    List<Long> quaHanThanhToan(@Param("tt") TrangThaiDonHang trangThai, @Param("pt") PhuongThucThanhToan phuongThuc,
                               @Param("ttt") TrangThaiThanhToan trangThaiThanhToan, @Param("moc") LocalDateTime moc);
}
