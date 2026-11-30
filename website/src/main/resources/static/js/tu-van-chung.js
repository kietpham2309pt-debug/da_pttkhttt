(function () {
    'use strict';

    function tao(the, lop, chu) {
        var e = document.createElement(the);
        if (lop) e.className = lop;
        if (chu != null) e.textContent = chu;
        return e;
    }

    function chenLienKet(khung, chu) {
        var mau = /(\/(?:tra-cuu-don|bao-hanh|san-pham|tai-khoan|gio-hang)\b[\w\-\/?=&.]*)/g;
        var cuoi = 0, m;
        while ((m = mau.exec(chu)) !== null) {
            if (m.index > cuoi) khung.appendChild(document.createTextNode(chu.slice(cuoi, m.index)));
            var a = tao('a', null, m[1]);
            a.href = m[1];
            khung.appendChild(a);
            cuoi = m.index + m[1].length;
        }
        if (cuoi < chu.length) khung.appendChild(document.createTextNode(chu.slice(cuoi)));
    }

    function gio(iso) {
        if (!iso) return '';
        return iso.substring(11, 16) + ' ' + iso.substring(8, 10) + '/' + iso.substring(5, 7);
    }

    function veTin(than, tin, laMinh) {
        if (tin.nguoiGui === 'HE_THONG') {
            than.appendChild(tao('div', 'tv-he-thong', tin.noiDung));
        } else {
            var minh = laMinh(tin);
            var o = tao('div', 'tv-tin' + (minh ? ' tv-tin--minh' : ''));
            if (!minh && tin.tenNguoiGui) o.appendChild(tao('div', 'tv-tin__ten', tin.tenNguoiGui));
            var noi = tao('div', 'tv-tin__noi');
            if (tin.nguoiGui === 'TU_DONG') chenLienKet(noi, tin.noiDung); else noi.textContent = tin.noiDung;
            o.appendChild(noi);
            o.appendChild(tao('div', 'tv-tin__gio', gio(tin.thoiDiem)));
            than.appendChild(o);
        }
        than.scrollTop = than.scrollHeight;
    }

    function veLoi(than, chu) {
        than.appendChild(tao('div', 'tv-he-thong tv-he-thong--loi', chu));
        than.scrollTop = than.scrollHeight;
    }

    function ketNoi(duongDan, xuLy) {
        var ws = null, lanThu = 0, dong = false, hangCho = [];
        var giao = location.protocol === 'https:' ? 'wss://' : 'ws://';

        function mo() {
            ws = new WebSocket(giao + location.host + duongDan);
            ws.onopen = function () {
                lanThu = 0;
                if (xuLy.mo) xuLy.mo();
                while (hangCho.length) ws.send(hangCho.shift());
            };
            ws.onmessage = function (e) {
                var dl;
                try { dl = JSON.parse(e.data); } catch (loi) { return; }
                xuLy.tin(dl);
            };
            ws.onclose = function () {
                if (dong) return;
                if (xuLy.mat) xuLy.mat();
                lanThu++;
                setTimeout(mo, Math.min(15000, 800 * Math.pow(2, lanThu)));
            };
        }

        mo();
        return {
            gui: function (dl) {
                var chu = JSON.stringify(dl);
                if (ws && ws.readyState === 1) ws.send(chu);
                else if (hangCho.length < 20) hangCho.push(chu);
            },
            dong: function () {
                dong = true;
                if (ws) ws.close();
            }
        };
    }

    window.TuVan = {tao: tao, veTin: veTin, veLoi: veLoi, ketNoi: ketNoi, gio: gio};
})();
