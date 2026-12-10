from flow import *

P = Page("مخطط تدفق البيانات - المستوى الأول", "Data Flow Diagram - level 1 with the seven data stores", 8)
P.frame(P.title_ar, P.subtitle_en)

PX, PW = 250, 180
SX, SW = 620, 240
BUS_X = 946

procs = [
    ("1", "إدارة العملاء", "CustomerService"),
    ("2", "إدارة المركبات", "VehicleService"),
    ("3", "إدارة الحجوزات", "BookingService"),
    ("4", "إدارة المدفوعات", "PaymentService"),
    ("5", "إدارة المستخدمين", "UserService"),
    ("6", "إدارة الموظفين", "EmployeeService"),
    ("7", "إدارة الباقات", "WashPackageService"),
    ("8", "التقارير", "ReportService"),
]
stores = [
    ("D1", "customers.txt", "العملاء"),
    ("D2", "vehicles.txt", "المركبات"),
    ("D3", "bookings.txt", "الحجوزات"),
    ("D4", "payments.txt", "الدفعات"),
    ("D5", "users.txt", "المستخدمون"),
    ("D6", "employees.txt", "الموظفون"),
    ("D7", "packages.txt", "الباقات"),
]
PY = [88, 162, 236, 310, 384, 458, 532, 606]
SY = [88, 162, 236, 310, 384, 458, 532]
PH = 46


def process(y, num, ar_name, en_name):
    P.rect(PX, y, PW, PH, fill="#E3F4F1", stroke=TEAL, sw=1.1, rx=4)
    P.line(PX + 24, y, PX + 24, y + PH, color=TEAL, sw=0.9)
    P.text(PX + 12, y + PH / 2 + 3, num, size=9, anchor="middle", weight="bold", fill=TEAL_DARK)
    P.ar(PX + PW - 8, y + 19, ar_name, size=8.4, weight="bold", fill=TEAL_DARK)
    P.text(PX + 30, y + 34, en_name, size=6.6, family=MONO, fill=MUTED)


def store(y, sid, fname, ar_name):
    P.rect(SX, y, SW, 34, fill="#FFFDF6", stroke="#B45309", sw=1.1, rx=3)
    P.line(SX + 30, y, SX + 30, y + 34, color="#B45309", sw=0.9)
    P.text(SX + 15, y + 20, sid, size=8, anchor="middle", weight="bold", fill="#B45309")
    P.text(SX + 38, y + 15, fname, size=7.6, family=MONO, fill=INK)
    P.ar(SX + SW - 10, y + 28, ar_name, size=6.6, fill=MUTED)


for i, (num, ar_name, en_name) in enumerate(procs):
    process(PY[i], num, ar_name, en_name)
for i, (sid, fname, ar_name) in enumerate(stores):
    store(SY[i], sid, fname, ar_name)

# ---------------- process to store (write)
for i in range(7):
    P.path([(PX + PW, PY[i] + 17), (SX, SY[i] + 17)], sw=1.2, radius=4,
           end=P.marker("filled", INK))

# ---------------- reports read every store
P.path([(PX + PW, PY[7] + 23), (BUS_X, PY[7] + 23), (BUS_X, SY[0] + 17)], color="#3B5BA5",
       sw=1.1, dash="5,3.5", radius=6, end=P.marker("open", "#3B5BA5"))
for y in SY:
    P.line(BUS_X, y + 17, SX + SW, y + 17, color="#3B5BA5", sw=0.9, dash="5,3.5")
P.text(BUS_X + 5, 92, "قراءة", size=6.8, fill="#3B5BA5")

# ---------------- external entities
def entity(x, y, w, h, name, sub, cap):
    P.rect(x, y, w, h, fill="#FEF2F2", stroke="#B91C1C", sw=1.2, rx=3)
    P.ar(x + w / 2, y + 17, name, size=9.4, anchor="middle", weight="bold")
    P.text(x + w / 2, y + 29, sub, size=6.4, anchor="middle", fill=MUTED)
    ty = y + 44
    for ln in cap:
        P.ar(x + w - 8, ty, ln, size=6.4, fill=MUTED)
        ty += 11


entity(28, 120, 168, 84, "الموظف", "Employee",
       ["يُدخل بيانات العملاء والمركبات", "والحجوزات والدفعات"])
entity(28, 490, 168, 84, "المدير", "Admin",
       ["يُدخل المستخدمين والموظفين والباقات", "ويطلب التقارير"])

EMP_Y, ADM_Y = 162, 532
emp_lanes = [198, 210, 222, 234]
adm_lanes = [198, 210, 222, 234]
for lane, y in zip(emp_lanes, PY[:4]):
    P.path([(196, EMP_Y), (lane, EMP_Y), (lane, y + 23), (PX, y + 23)], sw=1.2, radius=5,
           end=P.marker("filled", INK))
for lane, y in zip(adm_lanes, PY[4:]):
    P.path([(196, ADM_Y), (lane, ADM_Y), (lane, y + 23), (PX, y + 23)], sw=1.2, radius=5,
           end=P.marker("filled", INK))


P.note(28, 676, 640, [
    ("الحجوزات تقرأ العملاء والمركبات والباقات للتحقق قبل الحفظ،", True),
    ("والمدفوعات تقرأ الحجز لحساب المتبقي قبل قبول الدفعة،", True),
    ("وكل عملية كتابة تمر عبر المستودع ثم TextRepository.saveAll.", True),
], size=7.2, title="قراءات إضافية", center=True)

P.note(28, 762, 640, [
    ("السهم المتصل كتابة في الملف، والمتقطع الأزرق قراءة فقط.", True),
], size=7.2, center=True)

P.save("/downloads/diagrams/svg/8-dfd1.svg")
if WARN:
    print("WARNINGS:")
