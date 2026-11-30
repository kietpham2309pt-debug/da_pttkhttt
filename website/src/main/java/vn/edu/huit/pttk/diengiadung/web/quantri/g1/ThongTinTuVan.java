package vn.edu.huit.pttk.diengiadung.web.quantri.g1;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;

@ControllerAdvice(annotations = Controller.class)
public class ThongTinTuVan {

    private final TuVanBUS bus;

    public ThongTinTuVan(TuVanBUS bus) {
        this.bus = bus;
    }

    @ModelAttribute("soTinChoTuVan")
    public long soTinChoTuVan() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || a.getAuthorities().stream().noneMatch(x -> TuVanBUS.VAI_TU_VAN.contains(x.getAuthority().replace("ROLE_", "")))) {
            return 0;
        }
        try {
            return bus.tongChuaDoc();
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
