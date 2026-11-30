package vn.edu.huit.pttk.diengiadung.khodulieu.khach;

import java.util.Collection;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPham;
import vn.edu.huit.pttk.diengiadung.thucthe.TrangThaiSanPham;

public interface SanPhamTruyVanKhach extends JpaRepository<SanPham, Long>, JpaSpecificationExecutor<SanPham> {

    @Query("select s from SanPham s join fetch s.thuongHieu join fetch s.danhMuc where s.trangThai = :tt and s.giaBan is not null order by s.ngayTao desc, s.maSanPham desc")
    List<SanPham> moiNhat(@Param("tt") TrangThaiSanPham trangThai, Pageable trang);

    @Query("select s from SanPham s join fetch s.thuongHieu join fetch s.danhMuc where s.maSanPham in :ma")
    List<SanPham> theoMa(@Param("ma") Collection<Long> ma);

    @Query("select s from SanPham s join fetch s.thuongHieu join fetch s.danhMuc where s.danhMuc.maDanhMuc = :dm and s.maSanPham <> :bo and s.trangThai = :tt and s.giaBan is not null order by s.ngayTao desc")
    List<SanPham> cungNhom(@Param("dm") String maDanhMuc, @Param("bo") Long boMa, @Param("tt") TrangThaiSanPham trangThai, Pageable trang);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SanPham s where s.maSanPham in :ma order by s.maSanPham asc")
    List<SanPham> khoaTheoThuTu(@Param("ma") Collection<Long> ma);

    @Query("select t.tenThongSo, t.giaTri, count(distinct s.maSanPham) from ThongSoKyThuat t join t.sanPham s where s.danhMuc.maDanhMuc = :dm"
            + " and s.trangThai = :tt and s.giaBan is not null group by t.tenThongSo, t.giaTri order by t.tenThongSo, t.giaTri")
    List<Object[]> thongSoCuaDanhMuc(@Param("dm") String maDanhMuc, @Param("tt") TrangThaiSanPham trangThai);
}
