import base64
import html
import math
import os
import re
import subprocess
import sys
import tempfile
import urllib.parse
import xml.etree.ElementTree as ET
import zlib

TY_LE = 96 / 170
PLANTUML = ["D:/tools/jdk-17/bin/java.exe", "-jar", "D:/tools/plantuml/plantuml.jar", "-charset", "UTF-8", "-tsvg"]
NS = "{http://www.w3.org/2000/svg}"


def nhan(a, b):
    return [a[0] * b[0] + a[2] * b[1], a[1] * b[0] + a[3] * b[1],
            a[0] * b[2] + a[2] * b[3], a[1] * b[2] + a[3] * b[3],
            a[0] * b[4] + a[2] * b[5] + a[4], a[1] * b[4] + a[3] * b[5] + a[5]]


def doc_bien_doi(s):
    m = [1, 0, 0, 1, 0, 0]
    for ten, ts in re.findall(r"(\w+)\s*\(([^)]*)\)", s or ""):
        v = [float(x) for x in re.split(r"[\s,]+", ts.strip()) if x]
        if ten == "translate":
            t = [1, 0, 0, 1, v[0], v[1] if len(v) > 1 else 0]
        elif ten == "scale":
            t = [v[0], 0, 0, v[1] if len(v) > 1 else v[0], 0, 0]
        elif ten == "matrix":
            t = v
        elif ten == "rotate":
            g = math.radians(v[0])
            t = [math.cos(g), math.sin(g), -math.sin(g), math.cos(g), 0, 0]
        else:
            continue
        m = nhan(m, t)
    return m


def ap(m, x, y):
    return (m[0] * x + m[2] * y + m[4]) * TY_LE, (m[1] * x + m[3] * y + m[5]) * TY_LE


def kieu(el):
    d = dict(el.attrib)
    for phan in (el.get("style") or "").split(";"):
        if ":" in phan:
            k, v = phan.split(":", 1)
            d[k.strip()] = v.strip()
    return d


def mau(v, mac_dinh="none"):
    if v is None:
        return mac_dinh
    v = v.strip()
    if v in ("none", "transparent"):
        return "none"
    if re.fullmatch(r"#[0-9a-fA-F]{3}", v):
        v = "#" + "".join(c * 2 for c in v[1:])
    return v


class Ve:
    def __init__(self):
        self.o = []
        self.id = 2

    def them(self, s):
        self.o.append(s)

    def ma(self):
        self.id += 1
        return "c%d" % self.id

    def hinh(self, x, y, w, h, style, nhan_chu=""):
        self.them('<mxCell id="%s" value="%s" style="%s" vertex="1" parent="1"><mxGeometry x="%.2f" y="%.2f" width="%.2f" height="%.2f" as="geometry"/></mxCell>'
                  % (self.ma(), html.escape(nhan_chu, quote=True), html.escape(style, quote=True), x, y, max(w, 0.5), max(h, 0.5)))

    def duong(self, diem, style):
        (x1, y1), (x2, y2) = diem[0], diem[-1]
        giua = "".join('<mxPoint x="%.2f" y="%.2f"/>' % p for p in diem[1:-1])
        arr = '<Array as="points">%s</Array>' % giua if giua else ""
        self.them('<mxCell id="%s" value="" style="%s" edge="1" parent="1"><mxGeometry relative="1" as="geometry">'
                  '<mxPoint x="%.2f" y="%.2f" as="sourcePoint"/><mxPoint x="%.2f" y="%.2f" as="targetPoint"/>%s</mxGeometry></mxCell>'
                  % (self.ma(), html.escape(style, quote=True), x1, y1, x2, y2, arr))


def net(d):
    nen = mau(d.get("stroke"), "none")
    w = float(re.sub("[^0-9.]", "", d.get("stroke-width", "1")) or 1) * TY_LE
    s = "strokeColor=%s;strokeWidth=%.2f;" % (nen, max(w, 0.5)) if nen != "none" else "strokeColor=none;"
    if d.get("stroke-dasharray") and d.get("stroke-dasharray") != "none":
        s += "dashed=1;"
    return s


def to(d):
    f = mau(d.get("fill"), "#000000")
    if d.get("fill-opacity") in ("0", "0.0"):
        f = "none"
    return "fillColor=%s;" % f


def ve_stencil(v, lenh, d, kin):
    xs = [p for c in lenh for p in c[1::2]]
    ys = [p for c in lenh for p in c[2::2]]
    if not xs:
        return
    x0, y0, x1, y1 = min(xs), min(ys), max(xs), max(ys)
    w, h = max(x1 - x0, 0.5), max(y1 - y0, 0.5)
    phan = []
    for c in lenh:
        k, p = c[0], c[1:]
        q = [(p[i] - x0, p[i + 1] - y0) for i in range(0, len(p), 2)]
        if k == "M":
            phan.append('<move x="%.2f" y="%.2f"/>' % q[0])
        elif k == "L":
            phan.append('<line x="%.2f" y="%.2f"/>' % q[0])
        elif k == "C":
            phan.append('<curve x1="%.2f" y1="%.2f" x2="%.2f" y2="%.2f" x3="%.2f" y3="%.2f"/>' % (q[0] + q[1] + q[2]))
        elif k == "Q":
            phan.append('<quad x1="%.2f" y1="%.2f" x2="%.2f" y2="%.2f"/>' % (q[0] + q[1]))
        elif k == "Z":
            phan.append("<close/>")
    co_to = mau(d.get("fill"), "#000000") != "none" and d.get("fill-opacity") not in ("0", "0.0") and kin
    co_net = mau(d.get("stroke"), "none") != "none"
    lenh_ve = "fillstroke" if co_to and co_net else ("fill" if co_to else "stroke")
    sx = '<shape w="%.2f" h="%.2f" aspect="variable" strokewidth="inherit"><foreground><path>%s</path><%s/></foreground></shape>' % (w, h, "".join(phan), lenh_ve)
    nen = zlib.compressobj(9, zlib.DEFLATED, -15)
    nen_b = nen.compress(urllib.parse.quote(sx, safe="~()*!.'").encode()) + nen.flush()
    style = "shape=stencil(%s);whiteSpace=wrap;html=1;" % base64.b64encode(nen_b).decode() + net(d) + to(d)
    v.hinh(x0, y0, w, h, style)


def doc_path(dstr, m):
    so = r"-?\d*\.?\d+(?:e-?\d+)?"
    tok = re.findall(r"[MLHVCSQTAZmlhvcsqtaz]|" + so, dstr)
    i, cmd, out = 0, None, []
    cx = cy = sx = sy = 0.0

    def lay(n):
        nonlocal i
        v = [float(t) for t in tok[i:i + n]]
        i += n
        return v
    while i < len(tok):
        if re.fullmatch("[A-Za-z]", tok[i]):
            cmd = tok[i]
            i += 1
            if cmd in "Zz":
                out.append(["Z"])
                cx, cy = sx, sy
                continue
        tuong_doi = cmd.islower()
        C = cmd.upper()
        if C == "M":
            x, y = lay(2)
            if tuong_doi:
                x, y = cx + x, cy + y
            cx, cy, sx, sy = x, y, x, y
            out.append(["M", *ap(m, x, y)])
            cmd = "l" if tuong_doi else "L"
        elif C == "L":
            x, y = lay(2)
            if tuong_doi:
                x, y = cx + x, cy + y
            cx, cy = x, y
            out.append(["L", *ap(m, x, y)])
        elif C == "H":
            x = lay(1)[0]
            cx = cx + x if tuong_doi else x
            out.append(["L", *ap(m, cx, cy)])
        elif C == "V":
            y = lay(1)[0]
            cy = cy + y if tuong_doi else y
            out.append(["L", *ap(m, cx, cy)])
        elif C == "C":
            p = lay(6)
            if tuong_doi:
                p = [p[j] + (cx if j % 2 == 0 else cy) for j in range(6)]
            out.append(["C", *ap(m, p[0], p[1]), *ap(m, p[2], p[3]), *ap(m, p[4], p[5])])
            cx, cy = p[4], p[5]
        elif C == "S":
            p = lay(4)
            if tuong_doi:
                p = [p[j] + (cx if j % 2 == 0 else cy) for j in range(4)]
            out.append(["C", *ap(m, cx, cy), *ap(m, p[0], p[1]), *ap(m, p[2], p[3])])
            cx, cy = p[2], p[3]
        elif C == "Q":
            p = lay(4)
            if tuong_doi:
                p = [p[j] + (cx if j % 2 == 0 else cy) for j in range(4)]
            out.append(["Q", *ap(m, p[0], p[1]), *ap(m, p[2], p[3])])
            cx, cy = p[2], p[3]
        elif C == "A":
            p = lay(7)
            x, y = (cx + p[5], cy + p[6]) if tuong_doi else (p[5], p[6])
            out.append(["L", *ap(m, x, y)])
            cx, cy = x, y
        else:
            i += 1
    return out


def chu(v, el, d, m, cha_d):
    noi = "".join(el.itertext())
    if not noi.strip():
        return
    co = float(re.sub("[^0-9.]", "", d.get("font-size") or cha_d.get("font-size") or "14") or 14)
    x, y = float(d.get("x", 0)), float(d.get("y", 0))
    neo = d.get("text-anchor") or cha_d.get("text-anchor") or "start"
    rong = float(d.get("textLength") or len(noi) * co * 0.5)
    if neo == "middle":
        x -= rong / 2
    elif neo == "end":
        x -= rong
    X, Y = ap(m, x, y - co * 0.92)
    c = co * TY_LE * math.sqrt(abs(m[0] * m[3] - m[1] * m[2]))
    kieu_chu = 0
    if (d.get("font-weight") or cha_d.get("font-weight") or "") in ("700", "bold"):
        kieu_chu += 1
    if (d.get("font-style") or cha_d.get("font-style") or "") == "italic":
        kieu_chu += 2
    if "underline" in (d.get("text-decoration") or cha_d.get("text-decoration") or ""):
        kieu_chu += 4
    font = (d.get("font-family") or cha_d.get("font-family") or "Times New Roman").replace("'", "").split(",")[0].strip()
    if font in ("sans-serif", "DejaVu Sans"):
        font = "Times New Roman"
    style = ("text;html=1;align=left;verticalAlign=top;spacing=0;spacingTop=0;whiteSpace=nowrap;overflow=visible;"
             "fontFamily=%s;fontSize=%.1f;fontStyle=%d;fontColor=%s;" % (font, c, kieu_chu, mau(d.get("fill") or cha_d.get("fill"), "#000000")))
    v.hinh(X, Y, rong * TY_LE * math.sqrt(abs(m[0] * m[3])) + 2, c * 1.25, style, noi)


def duyet(v, el, m, cha_d):
    tag = el.tag.replace(NS, "")
    if tag in ("defs", "title", "clipPath", "style", "metadata"):
        return
    d = kieu(el)
    if el.get("transform"):
        m = nhan(m, doc_bien_doi(el.get("transform")))
    if tag in ("g", "svg", "a"):
        dd = dict(cha_d)
        for k in ("font-size", "font-family", "font-weight", "font-style", "fill", "text-anchor", "text-decoration"):
            if d.get(k):
                dd[k] = d[k]
        for con in el:
            duyet(v, con, m, dd)
        return
    if d.get("visibility") == "hidden" or d.get("display") == "none":
        return
    if tag == "rect":
        x, y = float(d.get("x", 0)), float(d.get("y", 0))
        w, h = float(d.get("width", 0)), float(d.get("height", 0))
        if to(d) == "fillColor=none;" and mau(d.get("stroke"), "none") == "none":
            return
        if abs(m[1]) > 1e-6 or abs(m[2]) > 1e-6:
            ve_stencil(v, [["M", *ap(m, x, y)], ["L", *ap(m, x + w, y)], ["L", *ap(m, x + w, y + h)], ["L", *ap(m, x, y + h)], ["Z"]], d, True)
            return
        X, Y = ap(m, x, y)
        X2, Y2 = ap(m, x + w, y + h)
        bo = "rounded=1;arcSize=%d;" % 8 if float(d.get("rx", 0) or 0) > 0 else "rounded=0;"
        v.hinh(min(X, X2), min(Y, Y2), abs(X2 - X), abs(Y2 - Y), bo + "whiteSpace=wrap;html=1;" + net(d) + to(d))
    elif tag in ("ellipse", "circle"):
        cx, cy = float(d.get("cx", 0)), float(d.get("cy", 0))
        rx = float(d.get("rx", d.get("r", 0)))
        ry = float(d.get("ry", d.get("r", 0)))
        X, Y = ap(m, cx - rx, cy - ry)
        X2, Y2 = ap(m, cx + rx, cy + ry)
        v.hinh(min(X, X2), min(Y, Y2), abs(X2 - X), abs(Y2 - Y), "ellipse;whiteSpace=wrap;html=1;" + net(d) + to(d))
    elif tag == "line":
        p1 = ap(m, float(d.get("x1", 0)), float(d.get("y1", 0)))
        p2 = ap(m, float(d.get("x2", 0)), float(d.get("y2", 0)))
        v.duong([p1, p2], "endArrow=none;html=1;rounded=0;" + net(d))
    elif tag in ("polygon", "polyline"):
        so = [float(t) for t in re.findall(r"-?\d*\.?\d+(?:e-?\d+)?", d.get("points", ""))]
        diem = [ap(m, so[i], so[i + 1]) for i in range(0, len(so) - 1, 2)]
        if len(diem) < 2:
            return
        if tag == "polyline" and mau(d.get("fill"), "none") == "none":
            v.duong(diem, "endArrow=none;html=1;rounded=0;" + net(d))
            return
        lenh = [["M", *diem[0]]] + [["L", *p] for p in diem[1:]] + [["Z"]]
        ve_stencil(v, lenh, d, True)
    elif tag == "path":
        lenh = doc_path(d.get("d", ""), m)
        if not lenh:
            return
        kin = any(c[0] == "Z" for c in lenh)
        chi_thang = all(c[0] in ("M", "L") for c in lenh) and sum(1 for c in lenh if c[0] == "M") == 1
        if chi_thang and not kin and mau(d.get("fill"), "none") == "none":
            v.duong([tuple(c[1:3]) for c in lenh], "endArrow=none;html=1;rounded=0;" + net(d))
            return
        ve_stencil(v, lenh, d, kin or mau(d.get("fill"), "none") != "none")
    elif tag == "text":
        chu(v, el, d, m, cha_d)


def svg_sang_drawio(svg_text, ten):
    goc = ET.fromstring(re.sub(r"<\?plantuml[^>]*\?>", "", svg_text))
    v = Ve()
    duyet(v, goc, [1, 0, 0, 1, 0, 0], {})
    w = float(re.sub("[^0-9.]", "", goc.get("width", "1000")) or 1000) * TY_LE
    h = float(re.sub("[^0-9.]", "", goc.get("height", "1000")) or 1000) * TY_LE
    return ('<mxfile host="app.diagrams.net"><diagram id="%s" name="%s"><mxGraphModel dx="%d" dy="%d" grid="0" gridSize="10" guides="1" '
            'tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="%d" pageHeight="%d" math="0" shadow="0">'
            '<root><mxCell id="0"/><mxCell id="1" parent="0"/>%s</root></mxGraphModel></diagram></mxfile>'
            % (html.escape(ten), html.escape(ten), w, h, math.ceil(w) + 40, math.ceil(h) + 40, "".join(v.o)))


def chuyen_puml(duong):
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run(PLANTUML + ["-o", tmp, duong], check=True, capture_output=True)
        svgs = [f for f in os.listdir(tmp) if f.endswith(".svg")]
        if not svgs:
            raise RuntimeError("khong sinh duoc svg: " + duong)
        svg = open(os.path.join(tmp, svgs[0]), encoding="utf-8").read()
    ten = os.path.splitext(os.path.basename(duong))[0]
    ra = os.path.splitext(duong)[0] + ".drawio"
    open(ra, "w", encoding="utf-8").write(svg_sang_drawio(svg, ten))
    return ra


def chuyen_svg(duong_svg, ra, ty_le=None):
    global TY_LE
    cu = TY_LE
    if ty_le is not None:
        TY_LE = ty_le
    try:
        svg = open(duong_svg, encoding="utf-8").read()
        open(ra, "w", encoding="utf-8").write(svg_sang_drawio(svg, os.path.splitext(os.path.basename(ra))[0]))
    finally:
        TY_LE = cu
    return ra


def chay_matplotlib(duong_py):
    import runpy
    import matplotlib
    matplotlib.use("Agg")
    matplotlib.rcParams["svg.fonttype"] = "none"
    from matplotlib.figure import Figure
    goc_luu = Figure.savefig
    da_luu = []

    def luu_kem(self, fname, *a, **k):
        goc_luu(self, fname, *a, **k)
        if isinstance(fname, str) and fname.lower().endswith(".png"):
            with tempfile.TemporaryDirectory() as tmp:
                svg = os.path.join(tmp, "x.svg")
                k2 = {kk: vv for kk, vv in k.items() if kk not in ("dpi", "format")}
                goc_luu(self, svg, *a, format="svg", **k2)
                da_luu.append(chuyen_svg(svg, fname[:-4] + ".drawio", ty_le=1.0))
    Figure.savefig = luu_kem
    cu = os.getcwd()
    tuyet_doi = os.path.abspath(duong_py)
    try:
        os.chdir(os.path.dirname(tuyet_doi))
        sys.path.insert(0, os.getcwd())
        runpy.run_path(tuyet_doi, run_name="__main__")
    finally:
        Figure.savefig = goc_luu
        os.chdir(cu)
    return da_luu


if __name__ == "__main__":
    for p in sys.argv[1:]:
        if p.endswith(".svg"):
            print(chuyen_svg(p, p[:-4] + ".drawio"))
        elif p.endswith(".py"):
            for r in chay_matplotlib(p):
                print(r)
        else:
            print(chuyen_puml(p))
