package vn.edu.huit.pttk.diengiadung.khodulieu.khach;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.YeuThich;

public interface YeuThichTruyVanKhach extends JpaRepository<YeuThich, YeuThich.Khoa> {

    @Query("select y.sanPham.maSanPham from YeuThich y where y.khachHang.maKhachHang = :kh")
    List<Long> maSanPhamCuaKhach(@Param("kh") Long maKhachHang);

    @Query("select s from YeuThich y join y.sanPham s join fetch s.thuongHieu join fetch s.danhMuc where y.khachHang.maKhachHang = :kh order by y.ngayThem desc")
    List<SanPham> sanPhamCuaKhach(@Param("kh") Long maKhachHang);

    @Query("select count(y) > 0 from YeuThich y where y.khachHang.maKhachHang = :kh and y.sanPham.maSanPham = :sp")
    boolean daCo(@Param("kh") Long maKhachHang, @Param("sp") Long maSanPham);

    @Modifying
    @Query("delete from YeuThich y where y.khachHang.maKhachHang = :kh and y.sanPham.maSanPham = :sp")
    int bo(@Param("kh") Long maKhachHang, @Param("sp") Long maSanPham);
}
