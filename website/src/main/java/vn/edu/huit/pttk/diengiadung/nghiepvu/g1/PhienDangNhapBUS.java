package vn.edu.huit.pttk.diengiadung.nghiepvu.g1;

import java.security.Principal;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class PhienDangNhapBUS {

    private final SessionRegistry soPhien;

    public PhienDangNhapBUS(SessionRegistry soPhien) {
        this.soPhien = soPhien;
    }

    public int huyMoiPhien(String tenDangNhap) {
        return huy(tenDangNhap, null);
    }

    public int huyPhienKhac(String tenDangNhap, String giuPhien) {
        return huy(tenDangNhap, giuPhien);
    }

    public void ghiNhanPhien(String maPhien, Object nguoiDung) {
        if (maPhien != null && soPhien.getSessionInformation(maPhien) == null) {
            soPhien.registerNewSession(maPhien, nguoiDung);
        }
    }

    public int demPhienDangMo(String tenDangNhap) {
        int n = 0;
        for (Object p : soPhien.getAllPrincipals()) {
            if (tenDangNhap.equals(ten(p))) {
                n += soPhien.getAllSessions(p, false).size();
            }
        }
        return n;
    }

    public static String ten(Object nguoiDung) {
        if (nguoiDung instanceof UserDetails u) {
            return u.getUsername();
        }
        if (nguoiDung instanceof Principal p) {
            return p.getName();
        }
        return String.valueOf(nguoiDung);
    }

    private int huy(String tenDangNhap, String giuPhien) {
        int n = 0;
        if (tenDangNhap == null) {
            return 0;
        }
        for (Object p : soPhien.getAllPrincipals()) {
            if (!tenDangNhap.equals(ten(p))) {
                continue;
            }
            for (SessionInformation s : soPhien.getAllSessions(p, false)) {
                if (!s.getSessionId().equals(giuPhien)) {
                    s.expireNow();
                    n++;
                }
            }
        }
        return n;
    }
}
