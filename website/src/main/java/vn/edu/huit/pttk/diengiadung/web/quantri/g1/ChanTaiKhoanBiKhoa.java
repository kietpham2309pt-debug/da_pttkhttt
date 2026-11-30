package vn.edu.huit.pttk.diengiadung.web.quantri.g1;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.PhienDangNhapBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.QuanTriTaiKhoanBUS;

@Component
public class ChanTaiKhoanBiKhoa extends OncePerRequestFilter {

    private final QuanTriTaiKhoanBUS quanTriBUS;
    private final TaiKhoanBUS taiKhoanBUS;
    private final PhienDangNhapBUS phienBUS;
    private final HttpSessionSecurityContextRepository khoNguCanh = new HttpSessionSecurityContextRepository();

    public ChanTaiKhoanBiKhoa(QuanTriTaiKhoanBUS quanTriBUS, TaiKhoanBUS taiKhoanBUS, PhienDangNhapBUS phienBUS) {
        this.quanTriBUS = quanTriBUS;
        this.taiKhoanBUS = taiKhoanBUS;
        this.phienBUS = phienBUS;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String uri = req.getRequestURI();
        return uri.startsWith("/assets/") || uri.startsWith("/css/") || uri.startsWith("/img/") || uri.startsWith("/js/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getName())) {
            chain.doFilter(req, res);
            return;
        }
        Optional<QuanTriTaiKhoanBUS.TrangThaiPhien> tt = quanTriBUS.trangThaiPhien(a.getName());
        if (tt.isEmpty() || tt.get().biKhoa()) {
            phienBUS.huyMoiPhien(a.getName());
            SecurityContextHolder.clearContext();
            HttpSession s = req.getSession(false);
            if (s != null) {
                s.invalidate();
            }
            res.sendRedirect("/dang-nhap?daKhoa");
            return;
        }
        HttpSession s = req.getSession(false);
        if (s != null) {
            phienBUS.ghiNhanPhien(s.getId(), a.getPrincipal());
        }
        Set<String> dangCo = a.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        Set<String> moi = tt.get().vai().stream().map(v -> "ROLE_" + v).collect(Collectors.toSet());
        if (!dangCo.equals(moi)) {
            lamMoiQuyen(a, req, res);
        }
        if (req.getRequestURI().startsWith("/quan-tri") && tt.get().phaiDoiMatKhau()) {
            res.sendRedirect("/doi-mat-khau?lanDau");
            return;
        }
        chain.doFilter(req, res);
    }

    private void lamMoiQuyen(Authentication cu, HttpServletRequest req, HttpServletResponse res) {
        UserDetails nd = taiKhoanBUS.loadUserByUsername(cu.getName());
        UsernamePasswordAuthenticationToken moi = UsernamePasswordAuthenticationToken.authenticated(nd, null, nd.getAuthorities());
        moi.setDetails(cu.getDetails());
        SecurityContext nc = SecurityContextHolder.createEmptyContext();
        nc.setAuthentication(moi);
        SecurityContextHolder.setContext(nc);
        if (req.getSession(false) != null) {
            khoNguCanh.saveContext(nc, req, res);
        }
    }
}
