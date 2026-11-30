(function () {
    'use strict';

    var goc = document.getElementById('qt-tv');
    if (!goc || !window.TuVan) return;
    var T = window.TuVan;
    var ds = document.getElementById('qt-tv-ds');
    var than = document.getElementById('qt-tv-than');
    var ten = document.getElementById('qt-tv-ten');
    var phu = document.getElementById('qt-tv-phu');
    var tong = document.getElementById('qt-tv-tong');
    var mat = document.getElementById('qt-tv-mat');
    var nutKetThuc = document.getElementById('qt-tv-ket-thuc');
    var form = document.getElementById('qt-tv-form');
    var o = document.getElementById('qt-tv-o');
    var nutGui = document.getElementById('qt-tv-gui');
    var phien = {};
    var dangMo = null;
    var kenh = null;

    function laMinh(t) { return t.nguoiGui === 'NHAN_VIEN'; }

    function veDanhSach() {
        var cac = Object.keys(phien).map(function (k) { return phien[k]; });
        cac.sort(function (a, b) { return a.phien.capNhatLuc < b.phien.capNhatLuc ? 1 : (a.phien.capNhatLuc > b.phien.capNhatLuc ? -1 : 0); });
        ds.textContent = '';
        if (!cac.length) {
            ds.appendChild(T.tao('p', 'qt-tv__trong', 'Chưa có cuộc trò chuyện nào.'));
            return;
        }
        cac.forEach(function (m) {
            var p = m.phien;
            var nut = T.tao('button', 'qt-tv__muc' + (p.ma === dangMo ? ' dang-chon' : ''));
            nut.type = 'button';
            var hang = T.tao('span', 'qt-tv__hang');
            var tenO = T.tao('span', 'qt-tv__ten');
            var cham = T.tao('span', 'qt-tv__cham' + (m.trucTuyen ? ' qt-tv__cham--on' : ''));
            cham.title = m.trucTuyen ? 'Khách đang mở khung chat' : 'Khách không trực tuyến';
            tenO.appendChild(cham);
            tenO.appendChild(document.createTextNode(p.ten));
            hang.appendChild(tenO);
            if (p.chuaDocNhanVien > 0) hang.appendChild(T.tao('span', 'tv__so', String(p.chuaDocNhanVien)));
            nut.appendChild(hang);
            nut.appendChild(T.tao('span', 'qt-tv__cuoi', p.tinCuoi || ''));
            var tt = T.tao('span', 'qt-tv__tt');
            tt.appendChild(T.tao('span', null, p.tenTrangThai + (p.tenNhanVien ? ' · ' + p.tenNhanVien : '')));
            tt.appendChild(T.tao('span', null, T.gio(p.capNhatLuc)));
            nut.appendChild(tt);
            nut.addEventListener('click', function () { moPhien(p.ma); });
            ds.appendChild(nut);
        });
    }

    function datTong(n) {
        tong.textContent = n + ' tin chưa đọc';
    }

    function veDau(m) {
        var p = m.phien;
        ten.textContent = p.ten;
        phu.textContent = p.tenTrangThai + (p.tenNhanVien ? ' · ' + p.tenNhanVien : '') + (p.soDienThoai ? ' · ' + p.soDienThoai : '')
            + (m.trucTuyen ? ' · đang trực tuyến' : '');
        nutKetThuc.hidden = p.trangThai === 'TU_DONG';
    }

    function moPhien(ma) {
        fetch('/quan-tri/tin-nhan/' + ma + '/lich-su', {credentials: 'same-origin', headers: {'Accept': 'application/json'}})
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (dl) {
                if (!dl) { T.veLoi(than, 'Không mở được cuộc trò chuyện.'); return; }
                dangMo = ma;
                phien[ma] = dl.phien;
                than.textContent = '';
                dl.tinNhan.forEach(function (t) { T.veTin(than, t, laMinh); });
                veDau(dl.phien);
                o.disabled = false;
                nutGui.disabled = !o.value.trim();
                veDanhSach();
                kenh.gui({loai: 'MO', maPhien: ma});
                o.focus();
            });
    }

    function nhan(dl) {
        if (dl.loai === 'TIN') {
            if (dl.maPhien === dangMo) {
                T.veTin(than, dl.tin, laMinh);
                if (dl.tin.nguoiGui === 'KHACH' && document.visibilityState === 'visible') kenh.gui({loai: 'MO', maPhien: dangMo});
            }
        } else if (dl.loai === 'PHIEN') {
            phien[dl.phien.ma] = {phien: dl.phien, trucTuyen: dl.trucTuyen};
            if (dl.phien.ma === dangMo) veDau(phien[dangMo]);
            veDanhSach();
        } else if (dl.loai === 'TONG') {
            datTong(dl.soChuaDoc);
        } else if (dl.loai === 'LOI') {
            T.veLoi(than, dl.thongBao);
        }
    }

    fetch('/quan-tri/tin-nhan/danh-sach', {credentials: 'same-origin', headers: {'Accept': 'application/json'}})
        .then(function (r) { return r.ok ? r.json() : []; })
        .then(function (dl) {
            dl.forEach(function (m) { phien[m.phien.ma] = m; });
            veDanhSach();
            kenh = T.ketNoi('/ws/tu-van-nhan-vien', {
                mo: function () { mat.hidden = true; },
                mat: function () { mat.hidden = false; },
                tin: nhan
            });
            var canMo = parseInt(goc.dataset.mo, 10);
            if (canMo && phien[canMo]) moPhien(canMo);
        });

    o.addEventListener('input', function () { nutGui.disabled = !o.value.trim() || dangMo === null; });
    o.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
            e.preventDefault();
            form.requestSubmit();
        }
    });
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        var noiDung = o.value.trim();
        if (!noiDung || dangMo === null || !kenh) return;
        kenh.gui({loai: 'GUI', maPhien: dangMo, noiDung: noiDung});
        o.value = '';
        nutGui.disabled = true;
    });
    nutKetThuc.addEventListener('click', function () {
        if (dangMo === null || !confirm('Kết thúc phiên tư vấn này? Trợ lý tự động sẽ trả lời tiếp cho khách.')) return;
        kenh.gui({loai: 'KET_THUC', maPhien: dangMo});
    });
})();
