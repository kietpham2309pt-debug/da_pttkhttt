package vn.edu.huit.pttk.diengiadung.khodulieu.g4;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.edu.huit.pttk.diengiadung.thucthe.BangGiaLapDat;

public interface BangGiaLapDatTruyVanG4 extends JpaRepository<BangGiaLapDat, Long> {

    @Query("select b from BangGiaLapDat b order by b.loai, b.dangDung desc, b.tenMuc")
    List<BangGiaLapDat> tatCa();

    @Query("select b from BangGiaLapDat b where b.dangDung = true order by b.loai, b.tenMuc")
    List<BangGiaLapDat> dangDung();

    boolean existsByTenMucIgnoreCase(String tenMuc);

    boolean existsByTenMucIgnoreCaseAndMaMucNot(String tenMuc, Long maMuc);
}
