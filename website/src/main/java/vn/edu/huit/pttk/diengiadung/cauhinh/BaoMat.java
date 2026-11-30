package vn.edu.huit.pttk.diengiadung.cauhinh;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import vn.edu.huit.pttk.diengiadung.nghiepvu.TaiKhoanBUS;
import vn.edu.huit.pttk.diengiadung.nghiepvu.XuLyDangNhap;
import vn.edu.huit.pttk.diengiadung.web.quantri.g1.ChanTaiKhoanBiKhoa;

@Configuration
public class BaoMat {

    public static final String[] NHAN_VIEN = {"QUAN_TRI", "QUAN_LY", "NV_BAN_HANG", "THU_KHO", "NV_GIAO_HANG", "KE_TOAN"};
    public static final String COOKIE_GHI_NHO = "ghi-nho-dang-nhap";
    public static final int NGAY_GHI_NHO = 14;

    @Bean
    public PasswordEncoder maHoaMatKhau() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry soPhienDangNhap() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher baoSuKienPhien() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public FilterRegistrationBean<ChanTaiKhoanBiKhoa> khongDangKyChanRieng(ChanTaiKhoanBiKhoa chan) {
        FilterRegistrationBean<ChanTaiKhoanBiKhoa> dk = new FilterRegistrationBean<>(chan);
        dk.setEnabled(false);
        return dk;
    }

    @Bean
    public SecurityFilterChain chuoiLoc(HttpSecurity http, XuLyDangNhap xuLy, TaiKhoanBUS taiKhoanBUS, SessionRegistry soPhien,
                                        ChanTaiKhoanBiKhoa chan, @Value("${GHI_NHO_KHOA:}") String khoaGhiNho) throws Exception {
        http.authorizeHttpRequests(q -> q
                        .requestMatchers("/quan-tri/tai-khoan/**").hasRole("QUAN_TRI")
                        .requestMatchers("/quan-tri/danh-muc/**", "/quan-tri/thuong-hieu/**", "/quan-tri/khuyen-mai/**").hasRole("QUAN_LY")
                        .requestMatchers("/quan-tri/san-pham/**").hasAnyRole("NV_BAN_HANG", "QUAN_LY")
                        .requestMatchers("/quan-tri/don-hang/**").hasAnyRole("NV_BAN_HANG", "QUAN_LY")
                        .requestMatchers("/quan-tri/giao-hang/**").hasAnyRole("QUAN_LY", "NV_GIAO_HANG", "NV_BAN_HANG")
                        .requestMatchers("/quan-tri/tien-thu/khoan-lech/**").hasAnyRole("KE_TOAN", "QUAN_LY")
                        .requestMatchers("/quan-tri/tien-thu/**").hasRole("KE_TOAN")
                        .requestMatchers("/quan-tri/doi-tra/**").hasAnyRole("NV_BAN_HANG", "QUAN_LY", "KE_TOAN")
                        .requestMatchers("/quan-tri/kho/**").hasAnyRole("THU_KHO", "QUAN_LY")
                        .requestMatchers("/quan-tri/bao-hanh/**").hasAnyRole("NV_BAN_HANG", "THU_KHO")
                        .requestMatchers("/quan-tri/bao-cao/ton-kho/**").hasRole("QUAN_LY")
                        .requestMatchers("/quan-tri/bao-cao/**").hasAnyRole("QUAN_LY", "KE_TOAN")
                        .requestMatchers("/quan-tri/tin-nhan/**", "/ws/tu-van-nhan-vien").hasAnyRole("NV_BAN_HANG", "QUAN_LY")
                        .requestMatchers("/quan-tri", "/quan-tri/**").hasAnyRole(NHAN_VIEN)
                        .requestMatchers("/tai-khoan/**", "/danh-gia/**").hasRole("KHACH_HANG")
                        .requestMatchers("/doi-mat-khau").authenticated()
                        .anyRequest().permitAll())
                .formLogin(f -> f.loginPage("/dang-nhap").loginProcessingUrl("/dang-nhap")
                        .usernameParameter("tenDangNhap").passwordParameter("matKhau")
                        .successHandler(xuLy).failureHandler(xuLy).permitAll())
                .rememberMe(r -> r.key(khoaGhiNho.isBlank() ? UUID.randomUUID().toString() : khoaGhiNho)
                        .rememberMeParameter("ghiNho").rememberMeCookieName(COOKIE_GHI_NHO)
                        .tokenValiditySeconds(NGAY_GHI_NHO * 24 * 3600).userDetailsService(taiKhoanBUS))
                .sessionManagement(s -> s.maximumSessions(-1).sessionRegistry(soPhien).expiredSessionStrategy(xuLy))
                .logout(l -> l.logoutUrl("/dang-xuat").logoutSuccessUrl("/?daDangXuat").deleteCookies(COOKIE_GHI_NHO))
                .exceptionHandling(e -> e.accessDeniedPage("/khong-co-quyen"))
                .addFilterBefore(chan, AuthorizationFilter.class);
        return http.build();
    }
}
