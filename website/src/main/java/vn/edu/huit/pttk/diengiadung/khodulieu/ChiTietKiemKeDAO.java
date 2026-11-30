package vn.edu.huit.pttk.diengiadung.khodulieu;

import vn.edu.huit.pttk.diengiadung.thucthe.ChiTietKiemKe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChiTietKiemKeDAO extends JpaRepository<ChiTietKiemKe, ChiTietKiemKe.Khoa> {
}
