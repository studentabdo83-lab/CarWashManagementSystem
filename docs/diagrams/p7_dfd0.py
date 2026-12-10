from flow import *

P = Page("مخطط تدفق البيانات - المستوى صفر", "Data Flow Diagram - Context (level 0)", 7)
P.frame(P.title_ar, P.subtitle_en)

PCX, PCY, PRX, PRY = 500, 400, 148, 142


def edge(y):
    dy = (y - PCY) / float(PRY)
    return PCX - PRX * (1 - dy * dy) ** 0.5


P.ellipse(PCX, PCY, PRX, PRY, fill="#E3F4F1", stroke=TEAL, sw=1.6)
P.text(PCX, PCY - 46, "0", size=13, anchor="middle", weight="bold", fill=TEAL_DARK)
P.ar(PCX, PCY - 14, "نظام إدارة مغسلة السيارات", size=10.6, anchor="middle", weight="bold",
     fill=TEAL_DARK)
P.text(PCX, PCY + 10, "CarWashManagementSystem", size=7.4, anchor="middle", fill=MUTED)


def entity(x, y, w, h, name, sub):
    P.rect(x, y, w, h, fill="#FFFDF6", stroke="#B45309", sw=1.2, rx=3)
    P.ar(x + w / 2, y + h / 2 - 2, name, size=9.6, anchor="middle", weight="bold")
    P.text(x + w / 2, y + h - 9, sub, size=6.6, anchor="middle", fill=MUTED)


entity(28, 300, 168, 70, "الموظف", "Employee")
entity(28, 460, 168, 70, "المدير", "Admin")


def flow(pts, label, lx, ly, color=INK):
    P.path(pts, color=color, sw=1.2, radius=6, end=P.marker("filled", color))
    P.text(lx, ly, label, size=7.4, anchor="middle", fill=INK)


flow([(196, 335), (edge(335), 335)], "بيانات الدخول والحجز والدفع", 258, 330)
flow([(edge(365), 365), (196, 365)], "الإيصال وحالة الحجز ونتائج البحث", 258, 360, color="#3B5BA5")
flow([(196, 495), (edge(495), 495)], "المستخدمون والموظفون والباقات", 258, 490)
flow([(edge(525), 525), (196, 525)], "التقارير والإيرادات", 258, 520, color="#3B5BA5")

P.note(28, 78, 1104, [
    ("المخطط يوضح النظام كصندوق واحد مع الطرفين الخارجيين فقط (Employee و Admin)، بدون تفاصيل داخلية وبدون مخازن بيانات.", True),
    ("التفاصيل الكاملة للعمليات والمخازن السبعة في المستوى الأول بصفحة 8.", True),
], size=7.6, title="حدود النظام", center=True)

P.note(28, 660, 1104, [
    ("كل البيانات تُخزن في ملفات نصية داخل data/: users و employees و customers و vehicles و packages و bookings و payments، سطر واحد لكل كائن.", True),
    ("الموظف يسجّل الحجوزات والدفعات ويطبع الإيصالات، والمدير يدير المستخدمين والموظفين والباقات ويقرأ التقارير، والدور يُفحص في AuthService.", True),
], size=7.6, title="التخزين والأدوار", center=True)

P.note(800, 300, 332, [
    ("سهم متصل: بيانات داخلة", True),
    ("سهم متقطع: بيانات خارجة", True),
], size=7.4, title="قراءة المخطط")

P.save("/downloads/diagrams/svg/7-dfd0.svg")
if WARN:
    print("WARNINGS:")
