package vn.edu.huit.pttk.diengiadung.khodulieu.khach;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.LanDongY;

public interface DongYTruyVanKhach extends JpaRepository<LanDongY, Long> {

    @Query("select d from LanDongY d left join fetch d.donHang where d.khachHang.maKhachHang = :kh order by d.thoiDiem desc, d.maLanDongY desc")
    List<LanDongY> cuaKhach(@Param("kh") Long maKhachHang);
}
