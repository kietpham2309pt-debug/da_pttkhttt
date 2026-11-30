package vn.edu.huit.pttk.diengiadung.khodulieu;

import vn.edu.huit.pttk.diengiadung.thucthe.DongPhieuXuat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DongPhieuXuatDAO extends JpaRepository<DongPhieuXuat, DongPhieuXuat.Khoa> {
}
