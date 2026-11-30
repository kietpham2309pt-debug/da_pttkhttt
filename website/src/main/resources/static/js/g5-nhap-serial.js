(function () {
    var form = document.getElementById('formNhap');
    if (!form) {
        return;
    }
    var duongDan = form.getAttribute('data-kiem-serial');
    var MAU = /^[A-Z0-9._\/-]+$/;
    var TOI_DA = 50;
    var daKiem = {};
    var dangKiem = {};
    var hen = null;

    function tach(gt) {
        return gt.split(/[\r\n]+/).map(function (s) { return s.trim().toUpperCase(); }).filter(function (s) { return s.length > 0; });
    }

    function hang(o) {
        return o.closest('tr');
    }

    function kiemMay(so) {
        if (daKiem.hasOwnProperty(so) || dangKiem[so]) {
            return;
        }
        dangKiem[so] = true;
        fetch(duongDan + '?so=' + encodeURIComponent(so), {headers: {'Accept': 'application/json'}, credentials: 'same-origin'})
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (kq) {
                delete dangKiem[so];
                if (kq) {
                    daKiem[so] = kq;
                    capNhat();
                }
            })
            .catch(function () { delete dangKiem[so]; });
    }

    function capNhat() {
        var oSerial = form.querySelectorAll('.o-serial');
        var dem = {};
        oSerial.forEach(function (o) {
            tach(o.value).forEach(function (s) { dem[s] = (dem[s] || 0) + 1; });
        });
        var tongLoi = 0;
        oSerial.forEach(function (o) {
            var ds = tach(o.value);
            var loi = [];
            ds.forEach(function (s) {
                if (s.length > TOI_DA) {
                    loi.push('Serial ' + s + ' dài quá ' + TOI_DA + ' ký tự.');
                } else if (!MAU.test(s)) {
                    loi.push('Serial ' + s + ' chỉ được gồm chữ in hoa, số và các dấu . _ / -');
                } else if (dem[s] > 1) {
                    loi.push('Serial ' + s + ' đã tồn tại (gõ trùng trên phiếu này).');
                } else if (daKiem.hasOwnProperty(s)) {
                    if (!daKiem[s].hopLe) {
                        loi.push(daKiem[s].thongBao);
                    }
                } else {
                    kiemMay(s);
                }
            });
            var oThuc = hang(o).querySelector('.o-thuc-nhap');
            var thuc = oThuc && oThuc.value !== '' ? parseInt(oThuc.value, 10) : null;
            var chu = 'Đã ghi ' + ds.length + (thuc !== null && !isNaN(thuc) ? ' / ' + thuc + ' serial' : ' serial');
            var lech = thuc !== null && !isNaN(thuc) && ds.length !== thuc;
            if (lech && ds.length > 0) {
                chu += thuc > ds.length ? ' · còn thiếu ' + (thuc - ds.length) : ' · thừa ' + (ds.length - thuc);
            }
            var hop = o.parentNode.querySelector('.kq-serial');
            hop.innerHTML = '';
            var p = document.createElement('div');
            p.className = 'kq-serial__dem' + (lech && ds.length > 0 ? ' kq-serial__dem--lech' : '');
            p.textContent = chu;
            hop.appendChild(p);
            loi.forEach(function (l) {
                var d = document.createElement('div');
                d.className = 'kq-serial__loi';
                d.textContent = l;
                hop.appendChild(d);
            });
            o.classList.toggle('o-serial--loi', loi.length > 0);
            tongLoi += loi.length;
        });
        form.setAttribute('data-so-loi', String(tongLoi));
    }

    function henCapNhat() {
        if (hen) {
            clearTimeout(hen);
        }
        hen = setTimeout(capNhat, 250);
    }

    form.addEventListener('input', function (e) {
        if (e.target.classList.contains('o-serial') || e.target.classList.contains('o-thuc-nhap')) {
            henCapNhat();
        }
    });
    form.addEventListener('keydown', function (e) {
        if (e.target.classList.contains('o-serial') && e.key === 'Enter') {
            henCapNhat();
        }
    });
    form.addEventListener('submit', function (e) {
        capNhat();
        if (form.getAttribute('data-so-loi') !== '0') {
            e.preventDefault();
            var dau = form.querySelector('.o-serial--loi');
            if (dau) {
                dau.focus();
            }
            alert('Còn serial không hợp lệ, xem thông báo dưới ô serial rồi sửa trước khi lưu.');
        }
    });
    capNhat();
})();
