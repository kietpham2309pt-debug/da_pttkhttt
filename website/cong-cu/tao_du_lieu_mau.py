import io
import os
import re
import sys
from datetime import datetime, timedelta

NGUON = sys.argv[1]
RA = sys.argv[2]
MAT_KHAU = "$2a$10$B523y4XvFUkj/bvQD.Sn.uQSH0REW.ozGPOxsvA5GQRgjwdjguLdq"


def doc_bo(chuoi, i):
    gia_tri, cur, trong_chuoi, la_chuoi = [], "", False, False
    i += 1
    while True:
        c = chuoi[i]
        if trong_chuoi:
            if c == "'":
                if chuoi[i + 1] == "'":
                    cur += "'"
                    i += 2
                    continue
                trong_chuoi = False
            else:
                cur += c
        elif c == "'":
            trong_chuoi, la_chuoi, cur = True, True, ""
        elif c in ",)":
            s = cur.strip()
            if la_chuoi:
                gia_tri.append(cur)
            elif s.upper() == "NULL":
                gia_tri.append(None)
            else:
                gia_tri.append(int(s) if re.fullmatch(r"-?\d+", s) else s)
            cur, la_chuoi = "", False
            if c == ")":
                return gia_tri, i + 1
        else:
            cur += c
        i += 1


def bang(sql, ten):
    m = re.search(r"INSERT IGNORE INTO " + ten + r"\s*\(([^)]*)\)\s*VALUES", sql)
    cot = [x.strip() for x in m.group(1).split(",")]
    i = m.end()
    dong = []
    while True:
        while sql[i] in " \r\n\t,":
            i += 1
        if sql[i] != "(":
            break
        bo, i = doc_bo(sql, i)
        dong.append(dict(zip(cot, bo)))
    return dong


def q(v):
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "b'1'" if v else "b'0'"
    if isinstance(v, int):
        return str(v)
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def chen(ten, cot, ds):
    if not ds:
        return ""
    hang = ",\n".join("(" + ", ".join(q(x) for x in r) + ")" for r in ds)
    return f"INSERT IGNORE INTO {ten} ({', '.join(cot)}) VALUES\n{hang};\n\n"


def main():
    sql = io.open(NGUON, encoding="utf-8").read()
    loai = {r["id"]: r for r in bang(sql, "loai_san_pham")}
    th = bang(sql, "thuong_hieu")
    ncc = bang(sql, "nha_cung_cap")
    sp = bang(sql, "san_pham")
    goc = datetime(2026, 9, 1, 8, 0, 0)
    out = ["SET NAMES utf8mb4;\n\n"]

    out.append(chen("VaiTro", ["maVaiTro", "tenVaiTro"], [
        ("KHACH_HANG", "Khách hàng"), ("NV_BAN_HANG", "Nhân viên bán hàng"), ("THU_KHO", "Thủ kho"),
        ("NV_GIAO_HANG", "Nhân viên giao hàng – kỹ thuật"), ("QUAN_LY", "Quản lý cửa hàng"),
        ("KE_TOAN", "Kế toán"), ("QUAN_TRI", "Quản trị hệ thống")]))

    tk = [
        (1, "quantri", "Lê Minh Quân", "0901000001", ["QUAN_TRI"]),
        (2, "quanly", "Trần Thu Trang", "0901000002", ["QUAN_LY"]),
        (3, "banhang", "Nguyễn Hữu Phúc", "0901000003", ["NV_BAN_HANG"]),
        (4, "thukho", "Phan Văn Khải", "0901000004", ["THU_KHO"]),
        (5, "giaohang1", "Đỗ Văn Lực", "0901000005", ["NV_GIAO_HANG"]),
        (6, "giaohang2", "Võ Thành Nam", "0901000006", ["NV_GIAO_HANG"]),
        (7, "ketoan", "Huỳnh Thị Mai", "0901000007", ["KE_TOAN"]),
        (8, "khach1", "Nguyễn Văn An", "0912000001", ["KHACH_HANG"]),
    ]
    out.append(chen("TaiKhoan", ["maTaiKhoan", "tenDangNhap", "matKhau", "trangThai", "ngayTao", "soLanSaiLienTiep", "phaiDoiMatKhau"],
                    [(t[0], t[1], MAT_KHAU, "DANG_DUNG", goc.strftime("%Y-%m-%d %H:%M:%S"), 0, False) for t in tk]))
    out.append(chen("TaiKhoanVaiTro", ["maTaiKhoan", "maVaiTro"], [(t[0], v) for t in tk for v in t[4]]))
    out.append(chen("NhanVien", ["maNhanVien", "hoTen", "soDienThoai", "maTaiKhoan"], [(t[0], t[2], t[3], t[0]) for t in tk if t[4] != ["KHACH_HANG"]]))
    out.append(chen("KhachHang", ["maKhachHang", "hoTen", "soDienThoai", "email", "ngayDangKy", "maTaiKhoan"],
                    [(1, "Nguyễn Văn An", "0912000001", "an.nguyen@example.com", goc.strftime("%Y-%m-%d %H:%M:%S"), 8)]))
    out.append(chen("KhuVucGiao", ["maKhuVuc", "tenKhuVuc", "moTa", "noiThanh", "phiGiao", "mienPhiTu", "thuTu"], [
        ("NOI_THANH", "Nội thành TP. Hồ Chí Minh", "Cửa hàng tự giao và lắp đặt.", True, 0, None, 1),
        ("MIEN_NAM", "Các tỉnh miền Nam", "Gửi đơn vị vận chuyển, 2 – 3 ngày, cửa hàng không lắp đặt.", False, 250000, 20000000, 2),
        ("MIEN_TRUNG", "Miền Trung, Tây Nguyên", "Gửi đơn vị vận chuyển, 3 – 5 ngày, cửa hàng không lắp đặt.", False, 400000, 30000000, 3),
        ("MIEN_BAC", "Miền Bắc", "Gửi đơn vị vận chuyển, 4 – 6 ngày, cửa hàng không lắp đặt.", False, 500000, 40000000, 4)]))
    out.append(chen("DiaChiGiaoHang", ["maDiaChi", "maKhachHang", "hoTenNguoiNhan", "soDienThoai", "diaChi", "quanHuyen", "tinhThanh",
                                       "maKhuVuc", "noiThanh", "macDinh"],
                    [(1, 1, "Nguyễn Văn An", "0912000001", "140 Lê Trọng Tấn, Tây Thạnh", "Tân Phú", "TP. Hồ Chí Minh", "NOI_THANH", True, True),
                     (2, 1, "Nguyễn Thị Hoa", "0912000011", "25 Trần Phú, Phường 4", "TP. Vũng Tàu", "Bà Rịa – Vũng Tàu", "MIEN_NAM", False, False)]))

    out.append(chen("DanhMuc", ["maDanhMuc", "tenDanhMuc", "thuTu"], [(l["ma_loai"], l["ten_loai"], l["id"]) for l in loai.values()]))
    out.append(chen("ThuongHieu", ["maThuongHieu", "tenThuongHieu", "xuatXu"], [(t["id"], t["ten_thuong_hieu"], t["xuat_xu"]) for t in th]))
    out.append(chen("NhaCungCap", ["maNhaCungCap", "tenNhaCungCap", "soDienThoai", "email", "diaChi", "dangHopTac", "maNguoiCapNhat", "ngayCapNhat"],
                    [(n["id"], n["ten_nha_cung_cap"], n["so_dien_thoai"], n["email"], n["dia_chi"], True, 4,
                      goc.strftime("%Y-%m-%d %H:%M:%S")) for n in ncc]))

    sp_ds, ts_ds, ma_ts = [], [], 0
    for s in sp:
        thong_so = [p.split(":", 1) for p in (s["thong_so_ky_thuat"] or "").split("; ") if ":" in p]
        bang_ts = dict((a.strip(), b.strip()) for a, b in thong_so)
        nhan = None
        if bang_ts.get("Điện/chu trình (kWh)") and bang_ts.get("Số bộ (place settings)"):
            moi_bo = float(bang_ts["Điện/chu trình (kWh)"].replace(",", ".")) / int(bang_ts["Số bộ (place settings)"])
            nhan = "5 sao" if moi_bo <= 0.05 else ("4 sao" if moi_bo <= 0.06 else "3 sao")
        kieu_lap = dict((a.strip(), b.strip()) for a, b in thong_so).get("Kiểu lắp", "")
        loai_ma = loai[s["loai_san_pham_id"]]["ma_loai"]
        can_lap = loai_ma in ("bep-dien-tu", "bep-hong-ngoai", "hut-mui") or "Âm" in kieu_lap
        model = dict((a.strip(), b.strip()) for a, b in thong_so).get("Model", s["ma_san_pham"])
        sp_ds.append((s["id"], s["ten_san_pham"], model, loai_ma, s["thuong_hieu_id"], s["gia_khuyen_mai"] or s["gia_ban"],
                      s["gia_ban"], s["bao_hanh_thang"] or 12, can_lap, s["mo_ta"], s["hinh_anh"], nhan,
                      "DANG_BAN" if s["dang_ban"] else "NGUNG_BAN", goc.strftime("%Y-%m-%d %H:%M:%S"),
                      3 if loai_ma in ("bep-dien-tu", "hut-mui") else 2))
        for a, b in thong_so:
            if a.strip() in ("Thương hiệu", "Model"):
                continue
            ma_ts += 1
            ts_ds.append((ma_ts, s["id"], a.strip()[:80], b.strip()[:120]))
    out.append(chen("SanPham", ["maSanPham", "tenSanPham", "model", "maDanhMuc", "maThuongHieu", "giaBan", "giaNiemYet", "thoiHanBaoHanh",
                                "canLapDat", "moTa", "anh", "nhanNangLuong", "trangThai", "ngayTao", "tonToiThieu"], sp_ds))
    out.append(chen("ThongSoKyThuat", ["maThongSo", "maSanPham", "tenThongSo", "giaTri"], ts_ds))

    pn, ctpn, serial = [], [], []
    ma_ct = 0
    for k, n in enumerate(ncc):
        pn.append((k + 1, n["id"], f"HD-NCC-{k + 1:04d}", (goc + timedelta(days=k)).strftime("%Y-%m-%d %H:%M:%S"), 4, "Nhập hàng đầu kỳ",
                   ["Trần Văn Hùng", "Lê Quốc Bảo", "Ngô Minh Tâm"][k % 3], (goc + timedelta(days=k - 1)).strftime("%Y-%m-%d")))
    for s in sp:
        so = max(2, min(int(s["so_luong_ton"] or 0), 6))
        ma_ct += 1
        ma_pn = (s["id"] % len(ncc)) + 1
        gia_nhap = int((s["gia_khuyen_mai"] or s["gia_ban"]) * 0.78) // 1000 * 1000
        ctpn.append((ma_ct, ma_pn, s["id"], so, so, gia_nhap))
        for j in range(so):
            serial.append([f"{s['ma_san_pham']}-{j + 1:04d}", s["id"], ma_ct, pn[ma_pn - 1][3], None, None, "TRONG_KHO"])
    out.append(chen("PhieuNhap", ["maPhieuNhap", "maNhaCungCap", "soHoaDonNCC", "ngayNhap", "maThuKho", "ghiChu", "nguoiGiao", "ngayHoaDon"], pn))
    out.append(chen("ChiTietPhieuNhap", ["maChiTietNhap", "maPhieuNhap", "maSanPham", "soLuongChungTu", "soLuongThucNhap", "donGiaNhap"], ctpn))

    gia = {s["id"]: (s["gia_khuyen_mai"] or s["gia_ban"]) for s in sp}
    ten = {s["id"]: s["ten_san_pham"] for s in sp}
    ma = {s["id"]: s["ma_san_pham"] for s in sp}
    canlap = {r[0]: r[8] for r in sp_ds}

    def lay_serial(ma_sp):
        for r in serial:
            if r[1] == ma_sp and r[6] == "TRONG_KHO":
                return r
        raise KeyError(ma_sp)

    don = [
        (1, 1, "Nguyễn Văn An", "0912000001", "140 Lê Trọng Tấn, Tây Thạnh, Tân Phú, TP.HCM", [(1, 1)], "HOAN_THANH", 20),
        (2, None, "Trần Thị Bình", "0912000002", "45 Nguyễn Trãi, Phường 2, Quận 5, TP.HCM", [(9, 1)], "HOAN_THANH", 12),
        (3, None, "Lê Hoàng Cường", "0912000003", "12 Võ Văn Ngân, Thủ Đức, TP.HCM", [(17, 1), (25, 1)], "HOAN_THANH", 6),
        (4, None, "Phạm Thị Dung", "0912000004", "88 Cộng Hòa, Tân Bình, TP.HCM", [(2, 1)], "DANG_GIAO", 2),
        (5, None, "Hoàng Anh Tuấn", "0912000005", "202 Phan Đăng Lưu, Phú Nhuận, TP.HCM", [(33, 1)], "DA_XAC_NHAN", 1),
        (6, 1, "Nguyễn Văn An", "0912000001", "140 Lê Trọng Tấn, Tây Thạnh, Tân Phú, TP.HCM", [(10, 1)], "CHO_XAC_NHAN", 0),
        (7, None, "Đặng Thu Hà", "0912000007", "5 Trần Hưng Đạo, Quận 1, TP.HCM", [(5, 1)], "CHO_XAC_NHAN", 0),
    ]
    dh, ct, ls, px, ctpx, pg, gd, lss = [], [], [], [], [], [], [], []
    may_don = {}
    ma_ct = ma_ls = ma_px = ma_pg = ma_gd = 0
    bay_gio = datetime(2026, 11, 14, 9, 0, 0)
    for (m, kh, hoten, sdt, dc, hang, tt, truoc) in don:
        ngay = bay_gio - timedelta(days=truoc, hours=2)
        tien_hang = sum(gia[a] * b for a, b in hang)
        lap = any(canlap[a] for a, _ in hang)
        phi_lap = 0 if (tien_hang > 5000000 or not lap) else 250000
        tong = tien_hang + phi_lap
        coc = (tong // 10 // 1000 * 1000) if tien_hang > 10000000 else 0
        hoan_thanh = tt == "HOAN_THANH"
        tttt = "DA_THANH_TOAN" if hoan_thanh else ("DA_DAT_COC" if coc else "CHUA_THANH_TOAN")
        dh.append((m, kh, hoten, sdt, None, dc, True, lap, ngay.strftime("%Y-%m-%d %H:%M:%S"),
                   (ngay + timedelta(days=2)).strftime("%Y-%m-%d %H:%M:%S") if hoan_thanh else None,
                   tien_hang, 0, 0, phi_lap, tong, coc, "TIEN_MAT_KHI_NHAN", tttt, tt,
                   3 if tt != "CHO_XAC_NHAN" else None, f"HD{m:07d}" if hoan_thanh else None, True))
        for a, b in hang:
            ma_ct += 1
            ct.append((ma_ct, m, a, ten[a], b, gia[a]))
        buoc = ["CHO_XAC_NHAN", "DA_XAC_NHAN", "DANG_GIAO", "HOAN_THANH"]
        den = buoc.index(tt)
        cu = None
        for k in range(den + 1):
            ma_ls += 1
            ls.append((ma_ls, m, cu, buoc[k], (ngay + timedelta(hours=k * 8)).strftime("%Y-%m-%d %H:%M:%S"),
                       None if k == 0 else (3 if k == 1 else (4 if k == 2 else 5)), None))
            cu = buoc[k]
        if coc:
            ma_gd += 1
            gd.append((ma_gd, m, "COC", coc, "Chuyển khoản qua cổng", f"MOCK-{m:06d}-COC", "THANH_CONG", (ngay + timedelta(minutes=5)).strftime("%Y-%m-%d %H:%M:%S")))
        if den >= 2:
            ma_px += 1
            ngay_xuat = ngay + timedelta(hours=16)
            px.append((ma_px, m, ngay_xuat.strftime("%Y-%m-%d %H:%M:%S"), "Xuất bán theo đơn", 4))
            ma_pg += 1
            pg.append((ma_pg, m, "GIAO_LAP" if lap else "GIAO", 5, None, None, ngay_xuat.strftime("%Y-%m-%d"), "14:00:00", "16:00:00",
                       "DA_GIAO" if hoan_thanh else "DA_PHAN_CONG", tong - coc if hoan_thanh else 0,
                       7 if hoan_thanh else None, (ngay_xuat + timedelta(hours=8)).strftime("%Y-%m-%d %H:%M:%S") if hoan_thanh else None, 2))
            if hoan_thanh and tong - coc > 0:
                ma_gd += 1
                gd.append((ma_gd, m, "THANH_TOAN", tong - coc, "Tiền mặt khi giao", None, "THANH_CONG", ngay_xuat.strftime("%Y-%m-%d") + " 16:00:00"))
            for a, b in hang:
                for _ in range(b):
                    r = lay_serial(a)
                    r[6] = "DA_BAN" if hoan_thanh else "DA_XUAT"
                    lss.append((len(lss) + 1, r[0], "TRONG_KHO", "DA_XUAT", ngay_xuat.strftime("%Y-%m-%d %H:%M:%S")))
                    if hoan_thanh:
                        r[4] = (ngay + timedelta(days=2)).strftime("%Y-%m-%d %H:%M:%S")
                        r[5] = m
                        lss.append((len(lss) + 1, r[0], "DA_XUAT", "DA_BAN", r[4]))
                    ctpx.append((ma_px, r[0]))
                    may_don.setdefault(m, []).append((a, r))
    dung_trong_don = {a for d in don for a, _ in d[5]}
    mau_du = [x for x in sp if x["id"] not in dung_trong_don and max(2, min(int(x["so_luong_ton"] or 0), 6)) == 6]
    mau_loi, mau_hao_hut = mau_du[-1], mau_du[-2]
    sr = {r[0]: r for r in serial}
    ct_cua = {r[2]: r[0] for r in ctpn}
    serial_loi_tra = f"{mau_loi['ma_san_pham']}-0005"
    serial_loi_gui = f"{mau_loi['ma_san_pham']}-0006"
    serial_thay = f"{mau_loi['ma_san_pham']}-0007"
    sr[serial_loi_tra][6] = "DA_TRA_NCC"
    sr[serial_loi_gui][6] = "DANG_GUI_HANG"
    serial.append([serial_thay, mau_loi["id"], ct_cua[mau_loi["id"]], "2026-11-08 10:00:00", None, None, "TRONG_KHO"])
    serial_hao_hut = f"{mau_hao_hut['ma_san_pham']}-0006"
    sr[serial_hao_hut][6] = "DA_LOAI_BO"
    mau_sai = next(x for x in sp if x["id"] not in dung_trong_don and x["id"] % len(ncc) == 0 and x["id"] not in (mau_loi["id"], mau_hao_hut["id"]))
    so_mau_sai = max(2, min(int(mau_sai["so_luong_ton"] or 0), 6))
    serial_sai = f"{mau_sai['ma_san_pham']}-{so_mau_sai:04d}"
    serial_dung = f"{mau_sai['ma_san_pham']}-{so_mau_sai:04d}A"
    sr[serial_sai][6] = "DA_LOAI_BO"
    serial.append([serial_dung, mau_sai["id"], ct_cua[mau_sai["id"]], "2026-09-05 09:00:00", None, None, "TRONG_KHO"])

    bang_gia = [
        (1, "Công lắp bếp từ, bếp hồng ngoại âm", "CONG_LAP", "máy", 250000, True),
        (2, "Công lắp máy hút mùi", "CONG_LAP", "máy", 300000, True),
        (3, "Công lắp lò nướng, lò vi sóng âm tủ", "CONG_LAP", "máy", 250000, True),
        (4, "Công lắp máy rửa chén âm tủ", "CONG_LAP", "máy", 300000, True),
        (5, "Khoét lại mặt đá bếp", "CONG_LAP", "lần", 350000, True),
        (6, "Ống thoát khói máy hút mùi", "VAT_TU", "mét", 80000, True),
        (7, "Dây điện 4,0 mm²", "VAT_TU", "mét", 25000, True),
        (8, "Aptomat 32A", "VAT_TU", "cái", 180000, True),
        (9, "Bộ van khoá, ống cấp nước", "VAT_TU", "bộ", 120000, True),
        (10, "Ổ cắm âm tường cũ", "VAT_TU", "cái", 45000, False),
    ]
    cong_theo_loai = {"bep-dien-tu": 1, "bep-hong-ngoai": 1, "hut-mui": 2, "lo-nuong": 3, "lo-vi-song": 3, "rua-chen": 4}
    loai_sp = {r[0]: r[3] for r in sp_ds}
    gia_muc = {r[0]: r[4] for r in bang_gia}
    bb, ctld, mld = [], [], []
    ma_ctld = 0
    for p in pg:
        if p[9] != "DA_GIAO" or p[2] != "GIAO_LAP":
            continue
        ma_bb = len(bb) + 1
        d = next(x for x in dh if x[0] == p[1])
        dem = {}
        for a, r in may_don[p[1]]:
            if canlap[a]:
                mld.append((ma_bb, r[0]))
                muc = cong_theo_loai.get(loai_sp[a], 1)
                dem[muc] = dem.get(muc, 0) + 1
        cong = sum(gia_muc[k] * v for k, v in dem.items())
        for k, v in sorted(dem.items()):
            ma_ctld += 1
            ctld.append((ma_ctld, ma_bb, k, v, gia_muc[k]))
        bb.append((ma_bb, p[0], "Chạy thử đủ chế độ cùng khách, máy hoạt động bình thường", "Tủ, mặt đá, nguồn điện sẵn sàng", None,
                   0 if d[10] > 5000000 else cong, 0, 0, True, p[6] + " 16:00:00"))

    khoan_lech = [(1, "2026-11-03 07:00:00", 7, 9333000, 9283000, -50000, "Nhân viên giao hàng nộp thiếu 50.000 đ, hẹn nộp bù hôm sau", None, None, None)]
    pg_moi = []
    for p in pg:
        di_cung = 6 if p[1] == 4 else None
        lech = 1 if p[1] == 2 else None
        pg_moi.append(p + (di_cung, None, None, lech))
    pg = pg_moi
    ma_pg += 1
    pg.append((ma_pg, 5, "KHAO_SAT", 6, None, None, "2026-11-13", "09:00:00", "10:00:00", "DA_KHAO_SAT", 0, None, None, 2,
               None, "Tủ âm rộng 600 mm, cao 595 mm, có ổ cắm riêng; lắp được ngay", True, None))
    doi_lich = [(1, 4, "2026-11-11 16:00:00", 2, "2026-11-12", "09:00:00", "11:00:00", 5, None, None,
                 "Khách xin đổi sang buổi chiều; thêm người đi cùng vì bếp nặng")]

    may_tra = next(r for a, r in may_don[3] if a == 25)
    may_tra[6] = "TRA_VE_KHO"
    yeu_cau = [(1, 3, "2026-11-12 10:00:00", "KHONG_DUNG_MO_TA", "Lò không có chế độ nướng đối lưu như mô tả trên website", "TRA_HANG",
                "Mất seal; Đã lắp; vỏ máy nguyên vẹn", False, 0, gia[25], False, None, "HOAN_TAT", 3, 2, "2026-11-12 11:00:00", None,
                "2026-11-12 14:00:00", 3, "Tiền mặt", "2026-11-12 15:00:00", 7, False)]
    ma_gd += 1
    gd.append((ma_gd, 3, "HOAN_TIEN", gia[25], "Tiền mặt", None, "THANH_CONG", "2026-11-12 15:00:00"))
    out.append(chen("DonHang", ["maDonHang", "maKhachHang", "hoTenNguoiNhan", "soDienThoaiNhan", "email", "diaChiGiao", "noiThanh", "canLapDat",
                                "ngayDat", "ngayHoanThanh", "tienHang", "tienGiam", "phiGiao", "phiLapDat", "tongTien", "tienCoc",
                                "phuongThucThanhToan", "trangThaiThanhToan", "trangThai", "maNhanVienDuyet", "soHoaDon", "dongYXuLyDuLieu"], dh))
    out.append(chen("SanPhamSerial", ["soSerial", "maSanPham", "maChiTietNhap", "ngayNhap", "ngayBan", "maDonHangBan", "trangThai"], [tuple(r) for r in serial]))
    out.append(chen("ChiTietDonHang", ["maChiTiet", "maDonHang", "maSanPham", "tenSanPhamLucBan", "soLuong", "donGia"], ct))
    out.append(chen("LichSuTrangThaiDon", ["maLichSu", "maDonHang", "trangThaiCu", "trangThaiMoi", "thoiDiem", "maNhanVien", "ghiChu"], ls))
    out.append(chen("GiaoDichThanhToan", ["maGiaoDich", "maDonHang", "loai", "soTien", "phuongThuc", "maGiaoDichCong", "trangThai", "thoiDiem"], gd))
    out.append(chen("PhieuXuat", ["maPhieuXuat", "maDonHang", "ngayXuat", "lyDoXuat", "maThuKho"], px))
    out.append(chen("ChiTietPhieuXuat", ["maPhieuXuat", "soSerial"], ctpx))
    out.append(chen("KhoanLechTienThu", ["maKhoanLech", "thoiDiem", "maKeToan", "tongPhaiThu", "soTienNhan", "soTienLech", "ghiChu",
                                         "maQuanLyXem", "thoiDiemXem", "ghiChuQuanLy"], khoan_lech))
    out.append(chen("LichSuSerial", ["maLichSu", "soSerial", "trangThaiCu", "trangThaiMoi", "thoiDiem"], lss))
    out.append(chen("PhieuGiaoHang", ["maPhieuGiao", "maDonHang", "loaiViec", "maNhanVienGiao", "donViVanChuyen", "maVanDon", "ngayHen", "gioBatDau",
                                      "gioKetThuc", "trangThai", "tienThuKhiGiao", "maKeToanXacNhan", "thoiDiemXacNhanTien", "maNguoiPhanCong",
                                      "maNhanVienDiCung", "ketQuaKhaoSat", "sanSangLap", "maKhoanLech"], pg))
    out.append(chen("LichSuDoiLich", ["maLichSu", "maPhieuGiao", "thoiDiem", "maNguoiDoi", "ngayHenCu", "gioBatDauCu", "gioKetThucCu",
                                      "maNhanVienGiaoCu", "maNhanVienDiCungCu", "donViVanChuyenCu", "lyDo"], doi_lich))
    out.append(chen("BangGiaLapDat", ["maMuc", "tenMuc", "loai", "donVi", "donGia", "dangDung"], bang_gia))
    out.append(chen("PhieuLapDat", ["maPhieuLapDat", "maPhieuGiao", "ketQuaChayThu", "tinhTrangCongTrinh", "phatSinh", "phiLapDat", "phiVatTu",
                                    "phiPhatSinh", "khachDaKy", "ngayLap"], bb))
    out.append(chen("ChiTietLapDat", ["maChiTiet", "maPhieuLapDat", "maMuc", "soLuong", "donGia"], ctld))
    out.append(chen("MayLapDat", ["maPhieuLapDat", "soSerial"], mld))
    out.append(chen("YeuCauDoiTra", ["maYeuCau", "maDonHang", "ngayYeuCau", "loaiLyDo", "lyDo", "hinhThuc", "tinhTrangMay", "conSeal", "phiKhauTru",
                                     "soTienHoan", "laNgoaiLe", "ghiChuYKienChu", "trangThai", "maNhanVienTiepNhan", "maNguoiDuyet", "ngayDuyet",
                                     "lyDoTuChoi", "ngayNhanMay", "maNhanVienNhanMay", "cachHoanTien", "ngayHoanTien", "maKeToanHoan",
                                     "loiKhiChayThu"], yeu_cau))
    out.append(chen("ChiTietDoiTra", ["maYeuCau", "soSerial"], [(1, may_tra[0])]))
    hom_nay = bay_gio.date()
    out.append(chen("KhuyenMai", ["maKhuyenMai", "tenKhuyenMai", "loai", "maCode", "kieuGiam", "mucGiam", "giamToiDa", "donToiThieu", "quaTang",
                                  "ngayBatDau", "ngayKetThuc", "soLuotToiDa", "soLuotDaDung", "trangThai", "maNguoiTao", "maThuongHieu"], [
        (1, "Giảm 500.000 đ cho đơn từ 10 triệu", "MA_GIAM_GIA", "GIAM500K", "SO_TIEN", 500000, None, 10000000, None,
         str(hom_nay - timedelta(days=14)), str(hom_nay + timedelta(days=30)), 200, 0, "DANG_CHAY", 2, None),
        (2, "Tuần lễ bếp từ: giảm 5%", "GIAM_THEO_SAN_PHAM", None, "PHAN_TRAM", 5, 1000000, 0, "Bộ nồi inox 3 món",
         str(hom_nay - timedelta(days=3)), str(hom_nay + timedelta(days=11)), None, 0, "DANG_CHAY", 2, None),
        (3, "Mã Bosch: giảm 300.000 đ cho máy Bosch", "MA_GIAM_GIA", "BOSCH300K", "SO_TIEN", 300000, None, 0, None,
         str(hom_nay - timedelta(days=7)), str(hom_nay + timedelta(days=30)), 50, 0, "DANG_CHAY", 2, 1),
        (4, "Mã máy rửa chén: giảm 8%", "MA_GIAM_GIA", "RUACHEN8", "PHAN_TRAM", 8, 2000000, 0, None,
         str(hom_nay - timedelta(days=7)), str(hom_nay + timedelta(days=30)), 100, 0, "DANG_CHAY", 2, None)]))
    out.append(chen("KhuyenMaiSanPham", ["maKhuyenMai", "maSanPham"], [(2, s["id"]) for s in sp if s["loai_san_pham_id"] == 1]
                    + [(4, s["id"]) for s in sp if loai[s["loai_san_pham_id"]]["ma_loai"] == "rua-chen"]))
    ncc_sp = []
    for x in sp:
        chinh = (x["id"] % len(ncc)) + 1
        ncc_sp.append((chinh, x["id"]))
        if x["id"] % 3 == 0:
            ncc_sp.append(((x["id"] + 1) % len(ncc) + 1, x["id"]))
    out.append(chen("NhaCungCapSanPham", ["maNhaCungCap", "maSanPham"], sorted(ncc_sp)))
    mau_ncc = {}
    for a, b in ncc_sp:
        mau_ncc.setdefault(a, []).append(b)
    don_rieng = don[6]
    ncc_rieng = (don_rieng[5][0][0] % len(ncc)) + 1
    out.append(chen("DonDatHangNCC", ["maDonDat", "maNhaCungCap", "ngayLap", "trangThai", "maNguoiLap", "maNguoiGui", "ghiChu",
                                      "ngayGiaoDuKien", "yKienChu", "lyDoHuy", "maDonHangKhach"], [
        (1, 2, "2026-11-10 09:30:00", "DA_GUI", 4, 2, "Bổ sung mẫu sắp hết", "2026-11-24", "Chủ đồng ý số lượng, giao trước 24/11", None, None),
        (2, ncc_rieng, "2026-11-13 15:00:00", "DE_XUAT", 4, None, "Hàng khách đặt riêng", None, None, None, don_rieng[0]),
        (3, 1, "2026-11-05 10:00:00", "DA_HUY", 4, None, "Đặt thêm cho tuần khuyến mãi", None, None, "Nhà cung cấp báo hết hàng mẫu này", None)]))
    out.append(chen("ChiTietDonDatHangNCC", ["maDonDat", "maSanPham", "soLuong"], [
        (1, mau_ncc[2][0], 3), (1, mau_ncc[2][1], 2), (2, don_rieng[5][0][0], 1), (3, mau_ncc[1][0], 4)]))
    dpx = []
    for (m_px, m_don, *_r) in px:
        hang_don = next(d[5] for d in don if d[0] == m_don)
        for a, b in hang_don:
            dpx.append((m_px, a, b, b))
    out.append(chen("DongPhieuXuat", ["maPhieuXuat", "maSanPham", "soLuongYeuCau", "soLuongThucXuat"], dpx))
    serial_bh = next(r for r in serial if r[5] == 1)
    ngay_ban_bh = datetime.strptime(serial_bh[4], "%Y-%m-%d %H:%M:%S")
    bh_thang = next(x for x in sp_ds if x[0] == serial_bh[1])[7]
    thang_moi = ngay_ban_bh.month - 1 + bh_thang
    han_goc = ngay_ban_bh.date().replace(year=ngay_ban_bh.year + thang_moi // 12, month=thang_moi % 12 + 1)
    out.append(chen("PhieuBaoHanh", ["maPhieu", "soSerial", "hoTenKhach", "soDienThoaiKhach", "ngayNhan", "moTaLoi", "tinhTrangBenNgoai", "ngayHenTra",
                                     "lanThu", "ngayGuiHang", "ngayNhanTuHang", "ngayTraKhach", "ketQua", "trangThai", "maNhanVien", "loaiXuLy",
                                     "coPhi", "hanBaoHanhMoi"], [
        (1, serial_bh[0], "Nguyễn Văn An", "0912000001", (ngay_ban_bh + timedelta(days=4)).strftime("%Y-%m-%d %H:%M:%S"),
         "Bếp báo lỗi E2, không nhận nồi", "Mặt kính còn mới, đủ phụ kiện", str((ngay_ban_bh + timedelta(days=14)).date()), 1,
         (ngay_ban_bh + timedelta(days=5)).strftime("%Y-%m-%d %H:%M:%S"), (ngay_ban_bh + timedelta(days=15)).strftime("%Y-%m-%d %H:%M:%S"),
         (ngay_ban_bh + timedelta(days=16)).strftime("%Y-%m-%d %H:%M:%S"), "Hãng đã sửa xong: thay cảm biến nhiệt", "DA_TRA_KHACH", 3,
         "GUI_HANG", False, str(han_goc + timedelta(days=10)))]))
    out.append(chen("PhieuGuiMayLoi", ["maPhieuGui", "soSerial", "maNhaCungCap", "noiNhan", "ngayGui", "maNguoiGui", "ngayNhanVe", "maNguoiNhan",
                                       "ketQua", "soSerialMoi", "ghiChu", "trangThai"], [
        (1, serial_loi_tra, (mau_loi["id"] % len(ncc)) + 1, "Nhà cung cấp", "2026-11-02 09:00:00", 4, "2026-11-08 10:00:00", 4,
         "DOI_MAY_MOI", serial_thay, "Máy trả về từ đổi trả, không lên nguồn; nhà cung cấp đổi máy mới", "DA_NHAN_VE"),
        (2, serial_loi_gui, None, "Trung tâm bảo hành hãng", "2026-11-12 14:00:00", 4, None, None,
         None, None, "Máy trả về từ đổi trả, kêu to khi chạy", "DANG_GUI")]))
    out.append(chen("PhienKiemKe", ["maPhien", "thoiDiem", "maNguoiLap", "ghiChu"], [(1, "2026-11-01 17:00:00", 4, "Kiểm kê định kỳ tháng 10")]))
    kk = []
    for x in [mau_hao_hut] + [y for y in mau_du if y is not mau_hao_hut][:4]:
        so = max(2, min(int(x["so_luong_ton"] or 0), 6))
        kk.append((1, x["id"], so, so - 1 if x is mau_hao_hut else so))
    out.append(chen("ChiTietKiemKe", ["maPhien", "maSanPham", "soHeThong", "soThucTe"], kk))
    out.append(chen("PhieuDieuChinh", ["maPhieuDieuChinh", "loai", "maPhieuNhap", "maPhien", "lyDo", "ngayLap", "maNguoiLap"], [
        (1, "HAO_HUT", None, 1, "Kiểm kê thiếu 1 máy, kiểm lại phiếu nhập, xuất không tìm ra; đã báo quản lý cửa hàng", "2026-11-02 08:30:00", 4),
        (2, "DIEU_CHINH_NHAP", (mau_sai["id"] % len(ncc)) + 1, None, "Ghi nhầm serial khi nhập, đọc lại tem trên máy", "2026-09-05 09:00:00", 4)]))
    out.append(chen("ChiTietDieuChinh", ["maChiTietDieuChinh", "maPhieuDieuChinh", "soSerial", "thaoTac"], [
        (1, 1, serial_hao_hut, "BO"), (2, 2, serial_sai, "BO"), (3, 2, serial_dung, "THEM")]))
    out.append(chen("YeuThich", ["maKhachHang", "maSanPham", "ngayThem"], [
        (1, 14, (bay_gio - timedelta(days=4)).strftime("%Y-%m-%d %H:%M:%S")),
        (1, 26, (bay_gio - timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S"))]))
    dong_y = [(1, "DIEU_KHOAN_BAO_MAT", 1, None, goc.strftime("%Y-%m-%d %H:%M:%S"))]
    for r in dh:
        for muc in ("DIEU_KIEN_GIAO_DICH", "XU_LY_DU_LIEU"):
            dong_y.append((len(dong_y) + 1, muc, r[1], r[0], r[8]))
    out.append(chen("LanDongY", ["maLanDongY", "mucDich", "maKhachHang", "maDonHang", "thoiDiem"], dong_y))
    t1 = (bay_gio + timedelta(days=1, hours=1)).strftime("%Y-%m-%d %H:%M:%S")
    t1b = (bay_gio + timedelta(days=1, hours=1, minutes=1)).strftime("%Y-%m-%d %H:%M:%S")
    t1c = (bay_gio + timedelta(days=1, hours=1, minutes=2)).strftime("%Y-%m-%d %H:%M:%S")
    t2 = (bay_gio + timedelta(days=2, hours=5)).strftime("%Y-%m-%d %H:%M:%S")
    t2b = (bay_gio + timedelta(days=2, hours=5, minutes=1)).strftime("%Y-%m-%d %H:%M:%S")
    out.append(chen("PhienTuVan", ["maPhien", "maKhachHang", "maPhienKhach", "hoTenKhach", "soDienThoai", "trangThai", "maNhanVien",
                                   "soChuaDocNhanVien", "soChuaDocKhach", "ngayTao", "capNhatLuc"], [
        (1, 1, None, None, None, "CHO_NHAN_VIEN", None, 1, 0, t1, t1c),
        (2, None, "mau-khach-vang-lai-0001", "Trần Thị Bình", "0912000002", "TU_DONG", None, 0, 0, t2, t2b)]))
    out.append(chen("TinNhanTuVan", ["maTinNhan", "maPhien", "nguoiGui", "maNhanVien", "noiDung", "thoiDiem"], [
        (1, 1, "KHACH", None, "Bếp từ đôi lắp âm cần khoét đá kích thước bao nhiêu vậy shop?", t1),
        (2, 1, "TU_DONG", None, "Mình đã chuyển câu hỏi tới nhân viên bán hàng. Nhân viên sẽ trả lời ngay tại khung này trong giờ làm việc (8:00 tới 21:00).", t1b),
        (3, 1, "KHACH", None, "Mình cần tư vấn mẫu cho bếp rộng 75 cm.", t1c),
        (4, 2, "KHACH", None, "Cho mình hỏi đơn DH000002, số 0912000002 tới đâu rồi?", t2),
        (5, 2, "TU_DONG", None, "Đơn DH000002: Hoàn thành. Cảm ơn bạn đã mua hàng tại Bep Nè.", t2b)]))
    io.open(RA, "w", encoding="utf-8", newline="\n").write("".join(out))
    print("san pham", len(sp_ds), "thong so", len(ts_ds), "serial", len(serial), "don", len(dh))


if __name__ == "__main__":
    main()
