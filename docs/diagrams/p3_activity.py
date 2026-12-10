from flow import *

P = Page("مخطط النشاط", "Activity Diagram - login, booking, payment, receipt", 3)
P.frame(P.title_ar, P.subtitle_en)

CX = 430
BW = 262
ERR_X = 880
ERR_W = 240

term(P, CX, 84)
arrow(P, [(CX, 92), (CX, 98)])

action(P, CX, 98, BW, [("فتح شاشة الدخول وإدخال اسم المستخدم وكلمة المرور", True)])
arrow(P, [(CX, 126), (CX, 150)])
action(P, CX, 150, BW, [("AuthService.login(username, password)", False)], fill="#F8F6FF",
       stroke="#6B46C1")
arrow(P, [(CX, 178), (CX, 188)])
decide(P, CX, 210, 168, 46, [("البيانات صحيحة؟", True)])
arrow(P, [(CX, 232), (CX, 250)], label="نعم", lx=CX + 8, ly=246, lanchor="start")
action(P, CX, 250, BW, [("MainFrame: فتح الصفحات حسب الدور", True)])
arrow(P, [(CX, 278), (CX, 302)])
action(P, CX, 302, BW, [("BookingPanel: اختيار العميل والمركبة والباقات والتاريخ", True)])
arrow(P, [(CX, 330), (CX, 354)])
action(P, CX, 354, BW, [("التحقق: العميل، ملكية المركبة، وجود الباقات،", True),
                        ("التاريخ، وعدم انشغال الموظف في نفس الوقت", True)], h=44)
arrow(P, [(CX, 398), (CX, 404)])
decide(P, CX, 426, 168, 46, [("الشروط سليمة؟", True)])
arrow(P, [(CX, 448), (CX, 466)], label="نعم", lx=CX + 8, ly=462, lanchor="start")
action(P, CX, 466, BW, [("createBooking: حساب totalCost وتوليد id", True)], fill="#F8F6FF",
       stroke="#6B46C1")
arrow(P, [(CX, 494), (CX, 512)])
action(P, CX, 512, BW, [("حفظ الحجز في bookings.txt بحالة WAITING", True)])
arrow(P, [(CX, 540), (CX, 558)])
action(P, CX, 558, BW, [("PaymentPanel: تسجيل دفعة لهذا الحجز", True)])
arrow(P, [(CX, 586), (CX, 596)])
decide(P, CX, 618, 190, 46, [("المبلغ صالح؟", True)])
arrow(P, [(CX, 640), (CX, 658)], label="نعم", lx=CX + 8, ly=654, lanchor="start")
action(P, CX, 658, BW, [("recordPayment: حفظ الدفعة ورقم الإيصال RCPT-", True)], fill="#F8F6FF",
       stroke="#6B46C1")
arrow(P, [(CX, 686), (CX, 704)])
action(P, CX, 704, BW, [("generateReceipt: عرض الإيصال للطباعة", True)], fill="#F8F6FF",
       stroke="#6B46C1")
arrow(P, [(CX, 732), (CX, 748)])
endterm(P, CX, 757)

# ---------------- error branches on the right
errors = [
    (210, 84, 194, "رسالة خطأ في شاشة الدخول", 112, "إعادة المحاولة"),
    (426, 84, 410, "ValidationException: رسالة الخطأ", 316, "تعديل البيانات"),
    (618, 95, 602, "رسالة: المبلغ أكبر من المتبقي", 570, "إعادة الإدخال"),
]
for dy, dx, ey, txt, ry, rlbl in errors:
    arrow(P, [(CX + dx, dy), (ERR_X, dy)], color="#B91C1C")
    P.text(CX + 92, dy - 5, "لا", size=7.4, fill="#B91C1C")
    action(P, ERR_X + ERR_W / 2, ey, ERR_W, [(txt, True)], h=32, fill="#FEF2F2", stroke="#B91C1C")
    P.path([(ERR_X + ERR_W / 2, ey), (ERR_X + ERR_W / 2, ry), (CX + BW / 2 + 2, ry)],
           color="#B91C1C", sw=0.9, dash="4,3", radius=6, end=P.marker("open", "#B91C1C"))
    P.text(ERR_X + ERR_W / 2 + 6, ry + 11, rlbl, size=6.8, fill="#B91C1C")

# ---------------- notes on the left
P.note(28, 300, 258, [
    ("الحالة تتحرك في اتجاه واحد فقط:", True),
    ("WAITING ثم IN_PROGRESS ثم COMPLETED.", True),
    ("والإلغاء CANCELLED من WAITING أو", True),
    ("IN_PROGRESS، وبعدها لا يتغير الحجز.", True),
], size=7.0, title="حالات الحجز")
P.note(28, 470, 258, [
    ("كل خدمة تبدأ بـ AuthService.requireLogin()،", True),
    ("وإدارة المستخدمين والموظفين والباقات", True),
    ("والتقارير تحتاج requireAdmin().", True),
], size=7.0, title="الأمان")
P.note(28, 620, 258, [
    ("أي شرط يفشل يرمي ValidationException", True),
    ("فتظهر رسالته في الشاشة ولا يُحفظ أي شيء.", True),
    ("totalCost يُحسب مرة واحدة عند الإنشاء.", True),
], size=7.0, title="التحقق")

P.save("/downloads/diagrams/svg/3-activity.svg")
if WARN:
    print("WARNINGS:")
