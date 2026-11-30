package vn.edu.huit.pttk.diengiadung.khodulieu.g4;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.huit.pttk.diengiadung.thucthe.KhoanLechTienThu;

public interface KhoanLechTruyVanG4 extends JpaRepository<KhoanLechTienThu, Long> {

    @Query("select k from KhoanLechTienThu k join fetch k.keToan left join fetch k.quanLyXem order by k.thoiDiem desc, k.maKhoanLech desc")
    List<KhoanLechTienThu> tatCa();

    @Query("select count(k) from KhoanLechTienThu k where k.quanLyXem is null")
    long demChuaXem();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from KhoanLechTienThu k where k.maKhoanLech = :ma")
    Optional<KhoanLechTienThu> khoa(@Param("ma") Long ma);
}
