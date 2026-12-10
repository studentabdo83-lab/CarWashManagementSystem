from lib import *

MUTED2 = "#6B7280"


def action(P, cx, y, w, lines, h=None, fill="#F6F9FF", stroke="#3B5BA5", size=7.6):
    if isinstance(lines, str):
        lines = [lines]
    h = h or (14 + 13 * len(lines))
    P.rect(cx - w / 2, y, w, h, fill=fill, stroke=stroke, sw=1.1, rx=9)
    ty = y + h / 2 - (len(lines) - 1) * 6.4 + 2.6
    for ln in lines:
        if isinstance(ln, tuple):
            txt, rtl = ln
            if rtl:
                P.ar(cx + w / 2 - 12, ty, txt, size=size, check=w - 24)
            else:
                P.text(cx, ty, txt, size=size, anchor="middle", check=w - 24)
        else:
            P.text(cx, ty, ln, size=size, anchor="middle", family=LAT, check=w - 24)
        ty += 13
    return h


def decide(P, cx, cy, w, h, lines, size=7.4):
    if isinstance(lines, str):
        lines = [lines]
    P.diamond(cx, cy, w, h, fill="#FFFDF6", stroke="#B45309", sw=1.1)
    ty = cy - (len(lines) - 1) * 6.2 + 2.6
    for ln in lines:
        if isinstance(ln, tuple):
            P.ar(cx + w / 2 - w * 0.18, ty, ln[0], size=size, check=w * 0.64)
        else:
            P.text(cx, ty, ln, size=size, anchor="middle", check=w * 0.64)
        ty += 12.4


def arrow(P, pts, color=INK, sw=1.1, dash=None, label=None, lx=None, ly=None, lsize=7.2,
          lanchor="middle", lfill=MUTED2):
    P.path(pts, color=color, sw=sw, dash=dash, radius=6, end=P.marker("filled", color))
    if label:
        P.text(lx if lx is not None else pts[0][0], ly if ly is not None else pts[0][1] - 5,
               label, size=lsize, anchor=lanchor, fill=lfill)


def term(P, cx, cy, r=8):
    P.circle(cx, cy, r, fill=WHITE, stroke=INK, sw=1.4)
    P.circle(cx, cy, r - 4, fill=INK, stroke="none", sw=0)


def endterm(P, cx, cy, r=9):
    P.circle(cx, cy, r, fill=WHITE, stroke=INK, sw=1.4)
    P.circle(cx, cy, r - 3.4, fill=INK, stroke="none", sw=0)


# ---------------------------------------------------------------- sequence kit
def lifeline(P, x, y0, y1, title, sub=None, w=150, actor=False, fill="#F6F9FF", stroke="#3B5BA5"):
    if actor:
        cy = y0 - 6
        P.circle(x, cy - 26, 6.5, fill=WHITE, stroke=INK, sw=1.3)
        P.line(x, cy - 19.5, x, cy - 4, color=INK, sw=1.3)
        P.line(x - 11, cy - 14, x + 11, cy - 14, color=INK, sw=1.3)
        P.line(x, cy - 4, x - 9, cy + 10, color=INK, sw=1.3)
        P.line(x, cy - 4, x + 9, cy + 10, color=INK, sw=1.3)
        P.ar(x, cy + 26, title, size=8.6, anchor="middle", weight="bold")
        top = y0 + 36
    else:
        P.rect(x - w / 2, y0, w, 30 if sub else 24, fill=fill, stroke=stroke, sw=1.1, rx=3)
        P.text(x, y0 + (14 if sub else 15), title, size=8, anchor="middle", weight="bold",
               check=w - 10)
        if sub:
            P.text(x, y0 + 24, sub, size=6.2, anchor="middle", fill=MUTED, check=w - 10)
        top = y0 + (30 if sub else 24)
    P.line(x, top, x, y1, color="#9AA3AD", sw=0.9, dash="5,4")
    return top


def activation(P, x, y0, y1, w=7, fill="#E3F4F1", stroke=TEAL):
    P.rect(x - w / 2, y0, w, y1 - y0, fill=fill, stroke=stroke, sw=0.8, rx=1)


def msg(P, x1, x2, y, label, dash=None, size=7.2, color=INK, dy=-4):
    P.line(x1, y, x2, y, color=color, sw=1.1, dash=dash, end=P.marker("filled", color))
    P.text((x1 + x2) / 2, y + dy, label, size=size, anchor="middle", fill=INK)


def selfmsg(P, x, y, label, size=7.0, w=26):
    P.path([(x, y), (x + w, y), (x + w, y + 16), (x + 2, y + 16)], sw=1.1, radius=3,
           end=P.marker("filled", INK))
    P.text(x + w + 5, y + 4, label, size=size, fill=INK)


def retmsg(P, x1, x2, y, label, size=7.2):
    P.line(x1, y, x2, y, color="#3B5BA5", sw=1.0, dash="5,3.5",
           end=P.marker("open", "#3B5BA5"))
    P.text((x1 + x2) / 2, y - 4, label, size=size, anchor="middle", fill="#3B5BA5")


def note_at(P, right, y, lines, size=7.2, title=None, pad=38):
    w = max(w_est(t, size) for t in lines) + pad
    if title:
        w = max(w, w_est(title, size + 1.2) + pad)
    return P.note(right - w, y, w, lines, size=size, title=title)
