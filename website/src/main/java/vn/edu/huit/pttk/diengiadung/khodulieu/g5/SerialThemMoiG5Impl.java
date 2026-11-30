package vn.edu.huit.pttk.diengiadung.khodulieu.g5;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import vn.edu.huit.pttk.diengiadung.thucthe.SanPhamSerial;

public class SerialThemMoiG5Impl implements SerialThemMoiG5 {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void themMoi(SanPhamSerial serial) {
        em.persist(serial);
    }
}
