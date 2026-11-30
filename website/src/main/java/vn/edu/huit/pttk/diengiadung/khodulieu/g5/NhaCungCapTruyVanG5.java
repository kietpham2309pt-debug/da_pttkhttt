package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.NhaCungCap;

public interface NhaCungCapTruyVanG5 extends JpaRepository<NhaCungCap, Long> {

    @EntityGraph(attributePaths = {"nguoiCapNhat"})
    Page<NhaCungCap> findAllByOrderByDangHopTacDescTenNhaCungCapAsc(Pageable trang);

    List<NhaCungCap> findByDangHopTacTrueOrderByTenNhaCungCapAsc();

    boolean existsByTenNhaCungCapIgnoreCase(String ten);

    boolean existsByTenNhaCungCapIgnoreCaseAndMaNhaCungCapNot(String ten, Long ma);

    @Query("select distinct n from NhaCungCap n left join fetch n.sanPham left join fetch n.nguoiCapNhat where n.maNhaCungCap = :ma")
    Optional<NhaCungCap> kemMauMay(@Param("ma") Long ma);

    @Query("select s.maSanPham, n.maNhaCungCap, n.tenNhaCungCap, n.dangHopTac from NhaCungCap n join n.sanPham s order by n.tenNhaCungCap asc")
    List<Object[]> nhaCungCapTheoMau();

    @Query("select count(p) from PhieuNhap p where p.nhaCungCap.maNhaCungCap = :ma")
    long demPhieuNhap(@Param("ma") Long ma);

    @Query("select count(d) from DonDatHangNCC d where d.nhaCungCap.maNhaCungCap = :ma")
    long demDonDat(@Param("ma") Long ma);
}
