(function () {
    'use strict';

    var goc = document.getElementById('tu-van');
    if (!goc || !window.TuVan) return;
    var T = window.TuVan;
    var bong = document.getElementById('tv-bong');
    var khung = document.getElementById('tv-khung');
    var so = document.getElementById('tv-so');
    var than = document.getElementById('tv-than');
    var trangThai = document.getElementById('tv-trang-thai');
    var mat = document.getElementById('tv-mat');
    var form = document.getElementById('tv-form');
    var o = document.getElementById('tv-o');
    var nutGui = document.getElementById('tv-gui');
    var KHOA = 'tu-van-da-mo';
    var kenh = null, daTai = false, dangTai = false, chuaDoc = 0;

    function luu() { try { localStorage.setItem(KHOA, '1'); } catch (e) { } }
    function doc() { try { return localStorage.getItem(KHOA); } catch (e) { return null; } }

    function datSo(n) {
        chuaDoc = n;
        so.hidden = n <= 0;
        so.textContent = n > 9 ? '9+' : String(n);
    }

    function dangXem() {
        return !khung.hidden && document.visibilityState === 'visible';
    }

    function capNhatPhien(p) {
        if (p.trangThai === 'DANG_TU_VAN') {
            trangThai.textContent = 'Nhân viên ' + (p.tenNhanVien || '') + ' đang tư vấn cho bạn';
        } else if (p.trangThai === 'CHO_NHAN_VIEN') {
            trangThai.textContent = 'Đang chờ nhân viên trả lời';
        } else {
            trangThai.textContent = 'Trợ lý tự động trả lời ngay';
        }
        if (!dangXem()) datSo(p.chuaDoc || 0);
    }

    function laMinh(t) { return t.nguoiGui === 'KHACH'; }

    function nhan(dl) {
        if (dl.loai === 'TIN') {
            T.veTin(than, dl.tin, laMinh);
            if (dl.tin.nguoiGui !== 'KHACH' && dangXem()) kenh.gui({loai: 'DA_XEM'});
        } else if (dl.loai === 'PHIEN') {
            capNhatPhien(dl.phien);
        } else if (dl.loai === 'LOI') {
            T.veLoi(than, dl.thongBao);
        }
    }

    function moKenh() {
        if (kenh) return;
        kenh = T.ketNoi('/ws/tu-van', {
            mo: function () { mat.hidden = true; },
            mat: function () { mat.hidden = false; },
            tin: nhan
        });
    }

    function hienPhien(dl) {
        daTai = true;
        luu();
        than.textContent = '';
        dl.tinNhan.forEach(function (t) { T.veTin(than, t, laMinh); });
        capNhatPhien(dl.phien);
        moKenh();
        if (dangXem()) {
            datSo(0);
            if (dl.phien.chuaDoc > 0) kenh.gui({loai: 'DA_XEM'});
        }
    }

    function taiPhien(tao) {
        if (dangTai) return;
        dangTai = true;
        var tuyChon = {credentials: 'same-origin', headers: {'Accept': 'application/json'}};
        if (tao) {
            tuyChon.method = 'POST';
            tuyChon.headers[goc.dataset.csrfTen] = goc.dataset.csrf;
        }
        fetch('/tu-van/phien', tuyChon)
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (dl) {
                dangTai = false;
                if (!dl) { T.veLoi(than, 'Chưa mở được khung tư vấn, thử tải lại trang.'); return; }
                if (!dl.coPhien) { if (tao) T.veLoi(than, 'Chưa mở được khung tư vấn.'); return; }
                hienPhien(dl);
            })
            .catch(function () { dangTai = false; T.veLoi(than, 'Mất kết nối tới máy chủ.'); });
    }

    function mo() {
        khung.hidden = false;
        bong.setAttribute('aria-expanded', 'true');
        if (!daTai) taiPhien(true);
        else if (chuaDoc > 0) kenh.gui({loai: 'DA_XEM'});
        datSo(0);
        than.scrollTop = than.scrollHeight;
        setTimeout(function () { o.focus(); }, 50);
    }

    function dong() {
        khung.hidden = true;
        bong.setAttribute('aria-expanded', 'false');
        bong.focus();
    }

    bong.addEventListener('click', function () { if (khung.hidden) mo(); else dong(); });
    document.getElementById('tv-dong').addEventListener('click', dong);
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape' && !khung.hidden) dong(); });
    o.addEventListener('input', function () { nutGui.disabled = !o.value.trim(); });
    o.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
            e.preventDefault();
            form.requestSubmit();
        }
    });
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        var noiDung = o.value.trim();
        if (!noiDung || !kenh) return;
        if (noiDung.length > 1000) { T.veLoi(than, 'Tin nhắn tối đa 1000 ký tự.'); return; }
        kenh.gui({loai: 'GUI', noiDung: noiDung});
        o.value = '';
        nutGui.disabled = true;
    });
    document.addEventListener('visibilitychange', function () {
        if (dangXem() && chuaDoc > 0 && kenh) {
            kenh.gui({loai: 'DA_XEM'});
            datSo(0);
        }
    });

    if (doc() === '1') taiPhien(false);
})();
