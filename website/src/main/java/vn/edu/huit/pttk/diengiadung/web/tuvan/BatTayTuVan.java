package vn.edu.huit.pttk.diengiadung.web.tuvan;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;

public class BatTayTuVan implements HandshakeInterceptor {

    public static final String COOKIE_KHACH = "ma-tu-van";
    public static final String KHOA_PHIEN = "maPhienTuVan";
    public static final String KHOA_NHAN_VIEN = "tenNhanVienTuVan";

    private final TuVanBUS bus;
    private final boolean choNhanVien;

    public BatTayTuVan(TuVanBUS bus, boolean choNhanVien) {
        this.bus = bus;
        this.choNhanVien = choNhanVien;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest yeuCau, ServerHttpResponse phanHoi, WebSocketHandler xuLy, Map<String, Object> thuocTinh) {
        if (!(yeuCau instanceof ServletServerHttpRequest servlet)) {
            return false;
        }
        HttpServletRequest http = servlet.getServletRequest();
        String ten = tenDangNhap(http);
        if (choNhanVien) {
            if (ten == null || !bus.coQuyenTuVan(ten)) {
                phanHoi.setStatusCode(HttpStatus.FORBIDDEN);
                return false;
            }
            thuocTinh.put(KHOA_NHAN_VIEN, ten);
            return true;
        }
        if (ten != null && !bus.laKhachDangDung(ten)) {
            phanHoi.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }
        Optional<Long> phien = bus.timPhienKhach(ten, ten == null ? docCookie(http) : null);
        if (phien.isEmpty()) {
            phanHoi.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }
        thuocTinh.put(KHOA_PHIEN, phien.get());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest yeuCau, ServerHttpResponse phanHoi, WebSocketHandler xuLy, Exception loi) {
    }

    public static String tenDangNhap(HttpServletRequest http) {
        if (http.getUserPrincipal() instanceof Authentication a && a.isAuthenticated() && !"anonymousUser".equals(a.getName())) {
            return a.getName();
        }
        return null;
    }

    public static String docCookie(HttpServletRequest http) {
        if (http.getCookies() == null) {
            return null;
        }
        for (Cookie c : http.getCookies()) {
            if (COOKIE_KHACH.equals(c.getName()) && c.getValue().matches("[a-f0-9-]{36}")) {
                return c.getValue();
            }
        }
        return null;
    }
}
