import html

W, H = 1191, 842
INK = "#1F2933"
MUTED = "#5B6670"
TEAL = "#0F766E"
TEAL_DARK = "#0B4F4A"
TEAL_SOFT = "#E3F4F1"
CREAM = "#FAF6F0"
BORDER = "#D8D2C4"
ACCENT = "#EA580C"
ACCENT_SOFT = "#FEECDC"
WHITE = "#FFFFFF"
BAND = "#F3EEE3"

AR = "Noto Naskh Arabic"
LAT = "DejaVu Sans"
MONO = "DejaVu Sans Mono"

WARN = []


def esc(s):
    return html.escape(str(s), quote=True)


def w_est(text, size):
    w = 0.0
    for ch in str(text):
        o = ord(ch)
        if 0x0600 <= o <= 0x06FF:
            w += 0.50 * size
        elif ch == " ":
            w += 0.29 * size
        elif o < 128:
            w += 0.56 * size
        else:
            w += 0.55 * size
    return w


class Page(object):
    def __init__(self, title_ar, subtitle_en, page_no, total=8):
        self.parts = []
        self.mdefs = []
        self.title_ar = title_ar
        self.subtitle_en = subtitle_en
        self.page_no = page_no
        self.total = total
        self.markers = {}

    # ---------- primitives ----------
    def add(self, s):
        self.parts.append(s)

    def marker(self, kind, color):
        key = (kind, color)
        if key in self.markers:
            return self.markers[key]
        mid = "m%d" % (len(self.markers) + 1)
        self.markers[key] = mid
        if kind == "filled":
            body = '<path d="M0.5,0 L9.5,4 L0.5,8 z" fill="%s"/>' % color
        elif kind == "open":
            body = ('<path d="M0.5,0.5 L9,4 L0.5,7.5" fill="none" stroke="%s" '
                    'stroke-width="1.1" stroke-linecap="round"/>' % color)
        elif kind == "tri":
            body = ('<path d="M0.5,0.5 L10,5 L0.5,9.5 z" fill="%s" stroke="%s" stroke-width="1"/>'
                    % (WHITE, color))
        elif kind == "dot":
            body = '<circle cx="1" cy="4" r="2.3" fill="%s"/>' % color
        else:
            body = ""
        self.mdefs.append('<marker id="%s" viewBox="0 0 11 10" refX="10" refY="4" markerWidth="9" '
                          'markerHeight="9" orient="auto-start-reverse" markerUnits="userSpaceOnUse">%s</marker>'
                          % (mid, body))
        return mid

    def rect(self, x, y, w, h, fill=WHITE, stroke=INK, sw=1.1, rx=3, dash=None, opacity=None):
        d = ' stroke-dasharray="%s"' % dash if dash else ''
        o = ' opacity="%s"' % opacity if opacity is not None else ''
        self.add('<rect x="%.1f" y="%.1f" width="%.1f" height="%.1f" rx="%s" fill="%s" stroke="%s" '
                 'stroke-width="%s"%s%s/>' % (x, y, w, h, rx, fill, stroke, sw, d, o))

    def text(self, x, y, s, size=8, anchor="start", fill=INK, family=LAT, weight="normal",
             rtl=False, opacity=None, italic=False, check=None):
        if check is not None:
            wid = w_est(s, size)
            if wid > check:
                WARN.append("text wider than box (%.0f > %.0f): %s" % (wid, check, s))
        o = ' opacity="%s"' % opacity if opacity is not None else ''
        i = ' font-style="italic"' if italic else ''
        d = ' direction="rtl" unicode-bidi="embed"' if rtl else ''
        self.add('<text x="%.1f" y="%.1f" font-family="%s" font-size="%s" font-weight="%s" '
                 'fill="%s" text-anchor="%s"%s%s%s>%s</text>'
                 % (x, y, family, size, weight, fill, anchor, d, o, i, esc(s)))

    def ar(self, x, y, s, size=9, anchor="start", fill=INK, weight="normal", check=None):
        """x is the RIGHT edge of the text for anchor='start' (RTL start)."""
        self.text(x, y, s, size=size, anchor=anchor, fill=fill, family=AR, weight=weight,
                  rtl=True, check=check)

    def line(self, x1, y1, x2, y2, color=INK, sw=1.1, dash=None, start=None, end=None):
        d = ' stroke-dasharray="%s"' % dash if dash else ''
        s = ' marker-start="url(#%s)"' % start if start else ''
        e = ' marker-end="url(#%s)"' % end if end else ''
        self.add('<line x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f" stroke="%s" stroke-width="%s"%s%s%s/>'
                 % (x1, y1, x2, y2, color, sw, d, s, e))

    def path(self, pts, color=INK, sw=1.1, dash=None, end=None, start=None, radius=0, fill="none"):
        if radius:
            d = self._round(pts, radius)
        else:
            d = "M%.1f,%.1f " % pts[0] + " ".join("L%.1f,%.1f" % p for p in pts[1:])
        dd = ' stroke-dasharray="%s"' % dash if dash else ''
        s = ' marker-start="url(#%s)"' % start if start else ''
        e = ' marker-end="url(#%s)"' % end if end else ''
        self.add('<path d="%s" fill="%s" stroke="%s" stroke-width="%s"%s%s%s/>' % (d, fill, color, sw, dd, s, e))

    @staticmethod
    def _round(pts, r):
        d = "M%.1f,%.1f" % pts[0]
        for i in range(1, len(pts) - 1):
            x0, y0 = pts[i - 1]
            x1, y1 = pts[i]
            x2, y2 = pts[i + 1]
            r1 = min(r, abs(x1 - x0) / 2.0, abs(y1 - y0) / 2.0)
            r2 = min(r, abs(x2 - x1) / 2.0, abs(y2 - y1) / 2.0)
            ax = x1 - (r1 if x1 > x0 else -r1) if x1 != x0 else x1
            ay = y1 - (r1 if y1 > y0 else -r1) if y1 != y0 else y1
            bx = x1 + (r2 if x2 > x1 else -r2) if x2 != x1 else x1
            by = y1 + (r2 if y2 > y1 else -r2) if y2 != y1 else y1
            d += " L%.1f,%.1f Q%.1f,%.1f %.1f,%.1f" % (ax, ay, x1, y1, bx, by)
        d += " L%.1f,%.1f" % pts[-1]
        return d

    def ellipse(self, cx, cy, rx, ry, fill=WHITE, stroke=INK, sw=1.1, dash=None):
        d = ' stroke-dasharray="%s"' % dash if dash else ''
        self.add('<ellipse cx="%.1f" cy="%.1f" rx="%.1f" ry="%.1f" fill="%s" stroke="%s" '
                 'stroke-width="%s"%s/>' % (cx, cy, rx, ry, fill, stroke, sw, d))

    def circle(self, cx, cy, r, fill=INK, stroke="none", sw=0):
        self.add('<circle cx="%.1f" cy="%.1f" r="%.1f" fill="%s" stroke="%s" stroke-width="%s"/>'
                 % (cx, cy, r, fill, stroke, sw))

    def diamond(self, cx, cy, w, h, fill=WHITE, stroke=INK, sw=1.1):
        self.add('<polygon points="%.1f,%.1f %.1f,%.1f %.1f,%.1f %.1f,%.1f" fill="%s" stroke="%s" '
                 'stroke-width="%s"/>' % (cx, cy - h / 2, cx + w / 2, cy, cx, cy + h / 2, cx - w / 2, cy,
                                          fill, stroke, sw))

    # ---------- composite ----------
    def actor(self, cx, cy, name, note=None):
        self.circle(cx, cy - 26, 6.5, fill=WHITE, stroke=INK, sw=1.3)
        self.line(cx, cy - 19.5, cx, cy - 4, color=INK, sw=1.3)
        self.line(cx - 11, cy - 14, cx + 11, cy - 14, color=INK, sw=1.3)
        self.line(cx, cy - 4, cx - 9, cy + 10, color=INK, sw=1.3)
        self.line(cx, cy - 4, cx + 9, cy + 10, color=INK, sw=1.3)
        self.text(cx, cy + 24, name, size=10, anchor="middle", weight="bold")
        if note:
            self.text(cx, cy + 35, note, size=7, anchor="middle", fill=MUTED)

    def note(self, x, y, w, lines, size=7.4, fill="#FFFDF6", stroke="#C9BFA6", lh=None, title=None,
             center=False):
        lh = lh or size * 1.80
        n = len(lines) + (1 if title else 0) + (1 if title else 0)
        h = 11 + len(lines) * lh + ((lh + 2) if title else 0)
        self.rect(x, y, w, h, fill=fill, stroke=stroke, sw=0.9, rx=2)
        fold = 9
        self.add('<path d="M%.1f,%.1f L%.1f,%.1f L%.1f,%.1f z" fill="%s" stroke="%s" stroke-width="0.9"/>'
                 % (x + w - fold, y, x + w, y + fold, x + w - fold, y + fold, "#F1E9D6", stroke))
        ty = y + size + 4
        if title:
            self.ar(x + w - 13, ty, title, size=size + 1.2, weight="bold", fill=TEAL_DARK)
            ty += lh + 2
        for ln in lines:
            if isinstance(ln, tuple):
                txt, rtl = ln
            else:
                txt, rtl = ln, False
            if w_est(txt, size) > w - 26:
                WARN.append("note line too wide (%.0f > %.0f): %s" % (w_est(txt, size), w - 26, txt))
            if rtl:
                if center:
                    self.ar(x + w / 2, ty, txt, size=size, anchor="middle")
                else:
                    self.ar(x + w - 13, ty, txt, size=size)
            else:
                self.text(x + 7, ty, txt, size=size)
            ty += lh
        return h

    def frame(self, title, subtitle=None):
        self.add('<rect x="0" y="0" width="%d" height="%d" fill="%s"/>' % (W, H, WHITE))
        self.add('<rect x="0" y="0" width="%d" height="58" fill="%s"/>' % (W, CREAM))
        self.add('<rect x="0" y="58" width="%d" height="2" fill="%s"/>' % (W, TEAL))
        self.text(28, 26, "Car Wash Management System", size=9, fill=TEAL, weight="bold")
        self.text(28, 40, "Project 13 - diagrams generated from the source tree", size=7.2, fill=MUTED)
        self.ar(W - 28, 28, title, size=15, weight="bold", fill=TEAL_DARK)
        if subtitle:
            self.text(W - 28, 44, subtitle, size=7.6, anchor="end", fill=MUTED)
        self.text(W - 28, H - 12, "%d / %d" % (self.page_no, self.total), size=7.6, anchor="end", fill=MUTED)
        self.text(28, H - 12, "SparkleWash - CarWashManagementSystem", size=7.2, fill=MUTED)

    def svg(self):
        defs = "<defs>%s</defs>" % "".join(self.mdefs) if self.mdefs else ""
        body = "".join(self.parts)
        return ('<?xml version="1.0" encoding="UTF-8"?>\n'
                '<svg xmlns="http://www.w3.org/2000/svg" width="%d" height="%d" viewBox="0 0 %d %d">'
                '%s%s</svg>' % (W, H, W, H, defs, body))

    def save(self, path):
        with open(path, "w", encoding="utf-8") as f:
            f.write(self.svg())
        return path
