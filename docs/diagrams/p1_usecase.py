from lib import *
import math

P = Page("مخطط حالات الاستخدام", "Use Case Diagram - ADMIN and EMPLOYEE, split by the SRS role table", 1)
P.frame(P.title_ar, P.subtitle_en)

P.note(28, 62, 560, [
    ("الممثلان فقط حسب الـ SRS: Admin بدور ADMIN، و Employee بدور EMPLOYEE.", True),
    ("لا يوجد ممثل للعميل: بيانات العميل يسجّلها الموظف، والعميل لا يفتح النظام.", True),
    ("كل حالة استخدام تبدأ بجلسة دخول: AuthService.requireLogin() ترفض بدونها.", True),
], size=7.2, title="الممثلون Actors")

P.note(603, 62, 560, [
    ("الصفحات الإدارية لا تُضاف للشريط العلوي إلا بعد فحص الدور في MainFrame.", True),
    ("والخدمة تفحص الدور مرة أخرى: AuthService.requireAdmin() ترفع AccessDeniedException.", True),
    ("Print Receipt يمتد (extend) من Record Payment: الإيصال يُطبع بعد تسجيل الدفعة.", True),
], size=7.2, title="الصلاحيات وملاحظات")

BX, BY, BW, BH = 330, 140, 540, 660
P.rect(BX, BY, BW, BH, fill="#FCFAF6", stroke=TEAL, sw=1.4, rx=6)
P.text(BX + BW / 2, BY + 18, "Car Wash Management System", size=10.5, anchor="middle",
       weight="bold", fill=TEAL_DARK)

CX, RX, RY = 600, 150, 16

admin_rows = [
    "Manage Users",
    "Manage Employees",
    "Manage Wash Packages",
    "Assign Employee to Booking",
    "View Reports",
]
shared_rows = [
    "Login",
    "Manage Customers",
    "Manage Vehicles",
    "Create Booking",
    "Update Booking Status",
    "Cancel Booking",
    "Record Payment",
    "Print Receipt",
    "View Dashboard",
]

A0, A_PITCH = 172, 42
S0 = 404
S_PITCH = 40
EXTRA = 34

pos = {}
for i, name in enumerate(admin_rows):
    pos[name] = A0 + i * A_PITCH
for i, name in enumerate(shared_rows):
    y = S0 + i * S_PITCH + (EXTRA if i >= 7 else 0)
    pos[name] = y

# ---------------- group bands
A_TOP, A_BOT = 150, pos["View Reports"] + RY + 12
S_TOP, S_BOT = 384, pos["View Dashboard"] + RY + 12
P.rect(BX + 6, A_TOP, BW - 12, A_BOT - A_TOP, fill="#F3EEE3", stroke="#D8D2C4", sw=0.8, rx=4)
P.rect(BX + 6, S_TOP, BW - 12, S_BOT - S_TOP, fill="#E3F4F1", stroke="#B9DED8", sw=0.8, rx=4)
P.text(BX + BW - 14, A_TOP + 14, "ADMIN only", size=7.2, anchor="end", weight="bold", fill="#8A6A2F")
P.text(BX + BW - 14, S_TOP + 13, "ADMIN + EMPLOYEE", size=7.2, anchor="end", weight="bold", fill=TEAL_DARK)

for name in admin_rows + shared_rows:
    cy = pos[name]
    P.ellipse(CX, cy, RX, RY, fill=WHITE, stroke=INK, sw=1.1)
    P.text(CX, cy + 3.2, name, size=8.6, anchor="middle", check=2 * RX - 20)


def edge(dy):
    return RX * math.sqrt(max(0.0, 1 - (dy / float(RY)) ** 2))


ACX, ACY = 150, pos["Manage Wash Packages"]
ECX, ECY = 1040, 544
P.actor(ACX, ACY, "Admin", "Role.ADMIN")
P.actor(ECX, ECY, "Employee", "Role.EMPLOYEE")

ATR, ETR = 252, 792
ADY, EDY = -6.5, 9.0

P.line(ACX + 13, ACY, ATR, ACY, color=INK, sw=1.0)
P.line(ATR, min(pos[n] for n in admin_rows + shared_rows) + ADY, ATR,
       max(pos[n] for n in admin_rows + shared_rows) + ADY, color=INK, sw=1.0)
for name in admin_rows + shared_rows:
    y = pos[name] + ADY
    P.line(ATR, y, CX - edge(ADY), y, color=INK, sw=1.0)

P.line(ECX - 13, ECY, ETR, ECY, color=INK, sw=1.0)
P.line(ETR, pos[shared_rows[0]] + EDY, ETR, pos[shared_rows[-1]] + EDY, color=INK, sw=1.0)
for name in shared_rows:
    y = pos[name] + EDY
    P.line(CX + edge(EDY), y, ETR, y, color=INK, sw=1.0)

# ---------------- extend: Print Receipt -> Record Payment
y_pr = pos["Print Receipt"]
y_rp = pos["Record Payment"]
P.line(CX, y_pr - RY - 2, CX, y_rp + RY + 3, color=ACCENT, sw=1.2, dash="4,2.5",
       end=P.marker("open", ACCENT))
P.text(CX + 7, (y_pr + y_rp) / 2 + 2, "«extend»", size=7.0, fill=ACCENT)

P.save("/downloads/diagrams/svg/1-usecase.svg")
if WARN:
    print("WARNINGS:")
    for w in WARN:
        print("  " + w)
print("page1 ok")
