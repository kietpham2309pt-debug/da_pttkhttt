package vn.edu.huit.pttk.diengiadung.cauhinh;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;
import vn.edu.huit.pttk.diengiadung.web.tuvan.BatTayTuVan;
import vn.edu.huit.pttk.diengiadung.web.tuvan.XuLyTuVanKhach;
import vn.edu.huit.pttk.diengiadung.web.tuvan.XuLyTuVanNhanVien;

@Configuration
@EnableWebSocket
public class CauHinhTuVan implements WebSocketConfigurer {

    private final XuLyTuVanKhach xuLyKhach;
    private final XuLyTuVanNhanVien xuLyNhanVien;
    private final TuVanBUS bus;

    public CauHinhTuVan(XuLyTuVanKhach xuLyKhach, XuLyTuVanNhanVien xuLyNhanVien, TuVanBUS bus) {
        this.xuLyKhach = xuLyKhach;
        this.xuLyNhanVien = xuLyNhanVien;
        this.bus = bus;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry dk) {
        dk.addHandler(xuLyKhach, "/ws/tu-van").addInterceptors(new BatTayTuVan(bus, false));
        dk.addHandler(xuLyNhanVien, "/ws/tu-van-nhan-vien").addInterceptors(new BatTayTuVan(bus, true));
    }

    @Bean
    public ServletServerContainerFactoryBean khoChuaWebSocket() {
        ServletServerContainerFactoryBean b = new ServletServerContainerFactoryBean();
        b.setMaxTextMessageBufferSize(16 * 1024);
        b.setMaxSessionIdleTimeout(30 * 60 * 1000L);
        return b;
    }
}
