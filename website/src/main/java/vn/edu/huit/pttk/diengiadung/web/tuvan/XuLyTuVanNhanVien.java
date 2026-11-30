package vn.edu.huit.pttk.diengiadung.web.tuvan;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import vn.edu.huit.pttk.diengiadung.nghiepvu.LoiNghiepVu;
import vn.edu.huit.pttk.diengiadung.nghiepvu.g1.TuVanBUS;

@Component
public class XuLyTuVanNhanVien extends TextWebSocketHandler {

    private final TuVanBUS bus;
    private final KenhTuVan kenh;
    private final ObjectMapper json;

    public XuLyTuVanNhanVien(TuVanBUS bus, KenhTuVan kenh, ObjectMapper json) {
        this.bus = bus;
        this.kenh = kenh;
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession ws) {
        kenh.themNhanVien(ws);
        kenh.guiRieng(ws, KenhTuVan.suKien("TONG", "soChuaDoc", bus.tongChuaDoc()));
    }

    @Override
    protected void handleTextMessage(WebSocketSession ws, TextMessage tin) throws IOException {
        String ten = (String) ws.getAttributes().get(BatTayTuVan.KHOA_NHAN_VIEN);
        if (!bus.coQuyenTuVan(ten)) {
            kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Tài khoản không còn quyền trả lời tin nhắn tư vấn."));
            ws.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        JsonNode yc;
        try {
            yc = json.readTree(tin.getPayload());
        } catch (Exception e) {
            kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Dữ liệu gửi lên không hợp lệ."));
            return;
        }
        String loai = yc.path("loai").asText("");
        JsonNode maNut = yc.get("maPhien");
        Long ma = maNut != null && maNut.canConvertToLong() ? maNut.asLong() : null;
        try {
            switch (loai) {
                case "MO" -> {
                    kenh.phat(bus.nhanVienMo(ma, ten), bus.tongChuaDoc());
                }
                case "GUI" -> {
                    JsonNode nd = yc.get("noiDung");
                    kenh.phat(bus.nhanVienGui(ma, ten, nd == null || !nd.isTextual() ? null : nd.asText()), bus.tongChuaDoc());
                }
                case "KET_THUC" -> kenh.phat(bus.nhanVienKetThuc(ma, ten), bus.tongChuaDoc());
                default -> kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", "Lệnh không hợp lệ."));
            }
        } catch (LoiNghiepVu e) {
            kenh.guiRieng(ws, KenhTuVan.suKien("LOI", "thongBao", e.getMessage()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession ws, CloseStatus trangThai) {
        kenh.boNhanVien(ws);
    }
}
