package vn.edu.huit.pttk.diengiadung.web.tuvan;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.DuLieuTuVan;

@Component
public class KenhTuVan {

    private static final Logger NHAT_KY = LoggerFactory.getLogger(KenhTuVan.class);

    private final ObjectMapper json;
    private final Map<Long, Set<WebSocketSession>> khachTheoPhien = new ConcurrentHashMap<>();
    private final Set<WebSocketSession> nhanVien = ConcurrentHashMap.newKeySet();
    private final Map<String, WebSocketSession> boc = new ConcurrentHashMap<>();

    public KenhTuVan(ObjectMapper json) {
        this.json = json;
    }

    public void themKhach(Long maPhien, WebSocketSession ws) {
        khachTheoPhien.computeIfAbsent(maPhien, k -> ConcurrentHashMap.newKeySet()).add(bocAnToan(ws));
    }

    public void boKhach(Long maPhien, WebSocketSession ws) {
        Set<WebSocketSession> ds = khachTheoPhien.get(maPhien);
        WebSocketSession b = boc.remove(ws.getId());
        if (ds != null) {
            ds.remove(b);
            if (ds.isEmpty()) {
                khachTheoPhien.remove(maPhien, ds);
            }
        }
    }

    public void themNhanVien(WebSocketSession ws) {
        nhanVien.add(bocAnToan(ws));
    }

    public void boNhanVien(WebSocketSession ws) {
        WebSocketSession b = boc.remove(ws.getId());
        if (b != null) {
            nhanVien.remove(b);
        }
    }

    public boolean coNhanVienTrucTuyen() {
        return !nhanVien.isEmpty();
    }

    public boolean khachTrucTuyen(Long maPhien) {
        Set<WebSocketSession> ds = khachTheoPhien.get(maPhien);
        return ds != null && !ds.isEmpty();
    }

    public Map<String, Object> phienChoNhanVien(DuLieuTuVan.Phien p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("phien", p);
        m.put("trucTuyen", khachTrucTuyen(p.ma()));
        return m;
    }

    public void phat(DuLieuTuVan.KetQua kq, long tongChuaDoc) {
        Long ma = kq.phien().ma();
        for (DuLieuTuVan.Tin t : kq.tinMoi()) {
            guiKhach(ma, suKien("TIN", "tin", t));
            guiNhanVien(suKien("TIN", "maPhien", ma, "tin", t));
        }
        guiKhach(ma, suKien("PHIEN", "phien", kq.choKhach()));
        capNhatNhanVien(kq.phien(), tongChuaDoc);
    }

    public void capNhatNhanVien(DuLieuTuVan.Phien p, long tongChuaDoc) {
        Map<String, Object> m = phienChoNhanVien(p);
        m.put("loai", "PHIEN");
        guiNhanVien(m);
        guiNhanVien(suKien("TONG", "soChuaDoc", tongChuaDoc));
    }

    public void guiKhach(Long maPhien, Object duLieu) {
        Set<WebSocketSession> ds = khachTheoPhien.get(maPhien);
        if (ds != null) {
            gui(ds, duLieu);
        }
    }

    public void guiNhanVien(Object duLieu) {
        gui(nhanVien, duLieu);
    }

    public void guiRieng(WebSocketSession ws, Object duLieu) {
        gui(Set.of(boc.getOrDefault(ws.getId(), ws)), duLieu);
    }

    public static Map<String, Object> suKien(String loai, Object... cap) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("loai", loai);
        for (int i = 0; i + 1 < cap.length; i += 2) {
            m.put(String.valueOf(cap[i]), cap[i + 1]);
        }
        return m;
    }

    private void gui(Set<WebSocketSession> ds, Object duLieu) {
        TextMessage tin;
        try {
            tin = new TextMessage(json.writeValueAsString(duLieu));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        for (WebSocketSession ws : ds) {
            if (!ws.isOpen()) {
                continue;
            }
            try {
                ws.sendMessage(tin);
            } catch (IOException | IllegalStateException e) {
                NHAT_KY.warn("Không gửi được tới kết nối {}: {}", ws.getId(), e.getMessage());
            }
        }
    }

    private WebSocketSession bocAnToan(WebSocketSession ws) {
        return boc.computeIfAbsent(ws.getId(), k -> new ConcurrentWebSocketSessionDecorator(ws, 5000, 128 * 1024));
    }
}
