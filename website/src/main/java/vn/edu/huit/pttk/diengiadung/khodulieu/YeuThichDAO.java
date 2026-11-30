package vn.edu.huit.pttk.diengiadung.khodulieu;

import vn.edu.huit.pttk.diengiadung.thucthe.YeuThich;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YeuThichDAO extends JpaRepository<YeuThich, YeuThich.Khoa> {
}
