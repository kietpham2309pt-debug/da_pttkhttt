package vn.edu.huit.pttk.diengiadung.web.tuvan;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;

@Component
public class XuLyTuVanKhach extends TextWebSocketHandler {

    private static final long KHOANG_CACH_TOI_THIEU_MS = 500;

    private final TuVanBUS bus;
    private final KenhTuVan kenh;
    private final ObjectMapper json;

    public XuLyTuVanKhach(TuVanBUS bus, KenhTuVan kenh, ObjectMapper json) {
        this.bus = bus;
        this.kenh = kenh;
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession ws) {
        Long ma = (Long) ws.getAttributes().get(BatTayTuVan.KHOA_PHIEN);
        kenh.themKhach(ma, ws);
        kenh.capNhatNhanVien(bus.phien(ma), bus.tongChuaDoc());
    }

    @Override
    protected void handleTextMessage(WebSocketSession ws, TextMessage tin) {
        Long ma = (Long) ws.getAttributes().get(BatTayTuVan.KHOA_PHIEN);
        JsonNode yc;
        try {
            yc = json.readTree(tin.getPayload());
        } catch (Exception e) {
            kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Dữ liệu gửi lên không hợp lệ."));
            return;
        }
        String loai = yc.path("loai").asText("");
        try {
            switch (loai) {
                case "GUI" -> {
                    if (quaNhanh(ws)) {
                        kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Bạn gửi quá nhanh, chờ một chút rồi gửi tiếp nhé."));
                        return;
                    }
                    JsonNode nd = yc.get("noiDung");
                    kenh.phat(bus.khachGui(ma, nd == null || !nd.isTextual() ? null : nd.asText(), kenh.coNhanVienTrucTuyen()), bus.tongChuaDoc());
                }
                case "DA_XEM" -> kenh.guiKhach(ma, KenhTuVan.suKien("PHIEN", "phien", bus.khachDaXem(ma)));
                default -> kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Lệnh không hợp lệ."));
            }
        } catch (LoiNghiepVu e) {
            kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", e.getMessage()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession ws, CloseStatus trangThai) {
        Long ma = (Long) ws.getAttributes().get(BatTayTuVan.KHOA_PHIEN);
        kenh.boKhach(ma, ws);
        kenh.capNhatNhanVien(bus.phien(ma), bus.tongChuaDoc());
    }

    private boolean quaNhanh(WebSocketSession ws) {
        long bay = System.currentTimeMillis();
        Object truoc = ws.getAttributes().put("lanGuiCuoi", bay);
        return truoc instanceof Long lan && bay - lan < KHOANG_CACH_TOI_THIEU_MS;
    }
}
