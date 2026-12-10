from lib import *

P = Page("مخطط الكلاسات", "Class Diagram - built from src/ (model, repository, service, gui)", 2)
P.frame(P.title_ar, P.subtitle_en)

COLW, GAP, X0, PITCH = 124, 18, 28, 142
def cx(i):
    return X0 + i * PITCH
def cc(i):
    return cx(i) + COLW / 2

MS = 6.2
LH = 8.7


def cls(x, y, w, name, members, stereo=None, fill=WHITE, stroke=INK, name_size=7.4,
        abstract=False, lh=LH):
    head = 23 if stereo else 15
    h = head + len(members) * lh + 5
    P.rect(x, y, w, h, fill=fill, stroke=stroke, sw=1.1, rx=3)
    if stereo:
        P.text(x + w / 2, y + 9, stereo, size=6.2, anchor="middle", fill=MUTED, italic=True)
        P.text(x + w / 2, y + 19.5, name, size=name_size, anchor="middle", weight="bold",
               italic=abstract, check=w - 8)
    else:
        P.text(x + w / 2, y + 10.5, name, size=name_size, anchor="middle", weight="bold",
               italic=abstract, check=w - 8)
    if members:
        P.line(x, y + head, x + w, y + head, color=stroke, sw=0.7)
        my = y + head + 7.4
        for m in members:
            P.text(x + 5, my, m, size=MS, family=MONO, check=w - 10)
            my += lh
    return h


def clink(x1, y, x2, l1, l2, color=INK, sw=1.0):
    P.line(x1, y, x2, y, color=color, sw=sw)
    P.text(x1 + 1.5, y - 2.5, l1, size=6.2, fill=MUTED)
    P.text(x2 - 1.5, y + 7.2, l2, size=6.2, anchor="end", fill=MUTED)


# ------------------------------------------------------------ top strip
TOP = 66
cls(cx(0), TOP, COLW, "LoginFrame", ["- AuthService.login()", "- new MainFrame()"], stereo="gui")
cls(cx(1), TOP, COLW, "MainFrame", ["- show(String key)", "- logOut()"], stereo="gui")
cls(cx(2), TOP, COLW, "Sidebar", ["+ navigate(String key)", "+ setActive(String)"], stereo="gui")
cls(cx(3), TOP, COLW, "Theme", ["+ install()", "+ money(double)"], stereo="gui")
cls(cx(4), TOP, COLW, "OrderDetailsPanel", ["+ showDialog(...)", "- payments table"], stereo="gui")
P.note(736, TOP - 2, 427, [
    ("LoginFrame و MainFrame نوافذ JFrame تستدعي الخدمات مباشرة ولا ترث PagePanel.", True),
    ("و MainFrame يضيف الصفحات حسب الدور: الإدارية للمدير فقط.", True),
], size=7.0)

# ------------------------------------------------------------ gui base row
BASE_Y = 124
P.rect(cx(2), BASE_Y, 150, 26, fill=TEAL_SOFT, stroke=TEAL, sw=1.1, rx=3)
P.text(cx(2) + 75, BASE_Y + 11, "«interface» Refreshable", size=6.6, anchor="middle",
       weight="bold", fill=TEAL_DARK)
P.text(cx(2) + 75, BASE_Y + 21, "+ refresh()", size=MS, anchor="middle", family=MONO)
pp_x = cx(2) + 166
P.rect(pp_x, BASE_Y, 158, 26, fill=TEAL_SOFT, stroke=TEAL, sw=1.1, rx=3)
P.text(pp_x + 79, BASE_Y + 11, "«abstract» PagePanel", size=6.6, anchor="middle",
       weight="bold", fill=TEAL_DARK)
P.text(pp_x + 79, BASE_Y + 21, "# PagePanel(String, String)", size=MS, anchor="middle", family=MONO)
P.line(pp_x - 2, BASE_Y + 13, cx(2) + 152, BASE_Y + 13, color=TEAL, sw=1.0, dash="4,2.5",
       end=P.marker("tri", TEAL))
P.note(650, 116, 513, [
    ("باقي مكوّنات gui/components: RoundedButton (JButton)، RoundedPanel و PillTabs (JPanel)، PillLabel (JLabel).", True),
    ("و Forms و Tables (بها PillCell و MoneyCell و IconCell) و PackageImages (صور الباقات مع بديل No photo).", True),
], size=7.0)

# ------------------------------------------------------------ gui panels
GUI_Y = 168
BUS_GUI = 158
panels = [
    ("UserPanel", ["+ refresh()"]),
    ("EmployeePanel", ["+ refresh()", "+ assign()"]),
    ("CustomerPanel", ["+ refresh()", "+ search()"]),
    ("VehiclePanel", ["+ refresh()"]),
    ("WashPackagePanel", ["+ refresh()"]),
    ("BookingPanel", ["+ refresh()", "+ createBooking()", "+ showDetails()"]),
    ("PaymentPanel", ["+ refresh()", "+ recordPayment()"]),
    ("ReportPanel", ["+ refresh()", "+ runReports()"]),
]
P.line(cx(0) + 6, BUS_GUI, cx(7) + COLW - 6, BUS_GUI, color=TEAL, sw=0.9)
P.line(pp_x + 79, BUS_GUI, pp_x + 79, BASE_Y + 26, color=TEAL, sw=0.9, end=P.marker("tri", TEAL))
panel_bottom = {}
for i, (name, ms) in enumerate(panels):
    hh = cls(cx(i), GUI_Y, COLW, name, ms, fill="#FBFDFC", stroke="#4B5563")
    panel_bottom[i] = GUI_Y + hh
    P.line(cx(i) + COLW / 2, BUS_GUI, cx(i) + COLW / 2, GUI_Y, color=TEAL, sw=0.9)

# ------------------------------------------------------------ services
SVC_Y = 262
svcs = [
    ("UserService", ["+ addUser(User)", "+ updateUser(User)", "+ deleteUser(String)",
                     "+ getAllUsers()", "+ searchUsers(String)", "+ updateOwnProfile()"]),
    ("EmployeeService", ["+ addEmployee(Employee)", "+ updateEmployee(Employee)",
                         "+ deleteEmployee(String)", "+ getAllEmployees()",
                         "+ assignEmployeeToBooking(...)", "+ findEmployeeOfCurrentUser()"]),
    ("CustomerService", ["+ addCustomer(Customer)", "+ updateCustomer(Customer)",
                         "+ deleteCustomer(String)", "+ getAllCustomers()", "+ searchCustomers(String)"]),
    ("VehicleService", ["+ addVehicle(Vehicle)", "+ updateVehicle(Vehicle)", "+ deleteVehicle(String)",
                        "+ getVehiclesByOwner(String)", "+ findByPlate(String)"]),
    ("WashPackageService", ["+ addPackage(WashPackage)", "+ updatePackage(WashPackage)",
                            "+ deletePackage(String)", "+ getAllPackages()", "+ findPackageById(String)"]),
    ("BookingService", ["+ createBooking(Booking)", "+ cancelBooking(String)",
                        "+ updateStatus(String, ...)", "+ calculateTotalCost(String)",
                        "+ isEmployeeBusy(...)", "+ getBookingDetails(String)"]),
    ("PaymentService", ["+ recordPayment(Payment)", "+ getPaymentsByBooking(String)",
                        "+ getTotalPaid(String)", "+ getRemainingAmount(String)", "+ generateReceipt(String)"]),
    ("ReportService", ["+ getDailyBookings(LocalDate)", "+ getCompletedServices(...)",
                       "+ getRevenueSummary(...)", "+ getMostRequestedPackages()"]),
]
svc_bottom = {}
for i, (name, ms) in enumerate(svcs):
    hh = cls(cx(i), SVC_Y, COLW, name, ms, fill="#F6F9FF", stroke="#3B5BA5")
    svc_bottom[i] = SVC_Y + hh

# ------------------------------------------------------------ repositories
REP_Y = 348
repos = [
    ("UserRepository", ["# fromLine(String)", "# toLine(User)", "# getIdOf(User)", "+ findByUsername(String)"]),
    ("EmployeeRepository", ["# fromLine(String)", "# toLine(Employee)", "# getIdOf(Employee)",
                            "+ findByUserId(String)"]),
    ("CustomerRepository", ["# fromLine(String)", "# toLine(Customer)", "# getIdOf(Customer)"]),
    ("VehicleRepository", ["# fromLine(String)", "# toLine(Vehicle)", "# getIdOf(Vehicle)",
                           "+ findByPlateNumber(String)"]),
    ("WashPackageRepository", ["# fromLine(String)", "# toLine(WashPackage)", "# getIdOf(WashPackage)"]),
    ("BookingRepository", ["# fromLine(String)", "# toLine(Booking)", "# getIdOf(Booking)",
                           "+ findByDate(LocalDate)", "+ findByCustomer(String)", "+ isPackageUsed(String)"]),
    ("PaymentRepository", ["# fromLine(String)", "# toLine(Payment)", "# getIdOf(Payment)",
                           "+ findByBooking(String)"]),
]
repo_bottom = {}
for i, (name, ms) in enumerate(repos):
    hh = cls(cx(i), REP_Y, COLW, name, ms, fill="#F8F6FF", stroke="#6B46C1")
    repo_bottom[i] = REP_Y + hh
LAST_REPO = max(repo_bottom.values())

BUS_REP = LAST_REPO + 8
for i in range(7):
    P.line(cx(i) + COLW / 2, repo_bottom[i], cx(i) + COLW / 2, BUS_REP, color="#6B46C1", sw=0.9)
P.line(cx(0) + 6, BUS_REP, cx(6) + COLW - 6, BUS_REP, color="#6B46C1", sw=0.9)
TR_X, TR_W = 330, 420
TR_Y = BUS_REP + 14
P.line(TR_X + TR_W / 2, BUS_REP, TR_X + TR_W / 2, TR_Y, color="#6B46C1", sw=0.9,
       end=P.marker("tri", "#6B46C1"))
cls(TR_X, TR_Y, TR_W, "TextRepository<T>", [
    "# fromLine(String) : T", "# toLine(T) : String", "# getIdOf(T) : String",
    "+ loadAll() : List<T>", "+ saveAll(List<T>)", "+ findById(String) : T",
], stereo="«abstract»", abstract=True, fill="#F8F6FF", stroke="#6B46C1", name_size=8, lh=7.9)
cls(800, TR_Y, 190, "DemoDataService", ["+ seedIfEmpty()"], stereo="«static»", fill="#F6F9FF",
    stroke="#3B5BA5")
P.text(800, TR_Y + 44, "first run only, when bookings.txt is empty", size=6.2, fill=MUTED)

# ------------------------------------------------------------ model
MOD_Y = 524
mods = [
    ("User", ["- id : String", "- name : String", "- username : String", "- password : String",
              "- role : Role"]),
    ("Employee", ["- id : String", "- name : String", "- phone : String", "- position : String",
                  "- userId : String"]),
    ("Customer", ["- id : String", "- name : String", "- phone : String", "- email : String"]),
    ("Vehicle", ["- id : String", "- plateNumber : String", "- model : String", "- color : String",
                 "- ownerId : String"]),
    ("WashPackage", ["- id : String", "- name : String", "- description : String", "- price : double",
                     "- durationMinutes : int"]),
    ("Booking", ["- id : String", "- customerId : String", "- vehicleId : String", "- packageIds : String",
                 "- employeeId : String", "- appointmentDate : LocalDate", "- appointmentTime : String",
                 "- status : BookingStatus", "- totalCost : double"]),
    ("Payment", ["- id : String", "- bookingId : String", "- amount : double",
                 "- paymentDate : LocalDate", "- receiptNumber : String"]),
]
mod_bottom = {}
for i, (name, ms) in enumerate(mods):
    hh = cls(cx(i), MOD_Y, COLW, name, ms, fill="#FFF9F0", stroke="#B45309")
    mod_bottom[i] = MOD_Y + hh

EN_Y = mod_bottom[5] + 10
cls(cx(0), EN_Y, COLW, "Role", ["ADMIN", "EMPLOYEE"], stereo="«enumeration»", fill="#FFFBEA",
    stroke="#B45309")
cls(cx(4), EN_Y, COLW, "BookingStatus", ["WAITING", "IN_PROGRESS", "COMPLETED", "CANCELLED"],
    stereo="«enumeration»", fill="#FFFBEA", stroke="#B45309")

# ------------------------------------------------------------ dependencies
for i in range(8):
    P.line(cc(i), panel_bottom[i], cc(i), SVC_Y, color=TEAL, sw=0.8, dash="3,2.5",
           end=P.marker("open", TEAL))
for i in range(7):
    P.line(cc(i), svc_bottom[i], cc(i), REP_Y, color="#3B5BA5", sw=0.8, dash="3,2.5",
           end=P.marker("open", "#3B5BA5"))

# ------------------------------------------------------------ associations in the model row
y_user = MOD_Y + 16
clink(cx(0) + COLW, y_user, cx(1), "1", "*")
clink(cx(2) + COLW, y_user, cx(3), "1", "*")
clink(cx(4) + COLW, MOD_Y + 60, cx(5), "*", "*")
clink(cx(5) + COLW, y_user, cx(6), "1", "*")

P.path([(cx(4) + COLW, EN_Y + 8), (cx(5) + 26, EN_Y + 8), (cx(5) + 26, mod_bottom[5] + 1)],
       color="#B45309", sw=0.8, dash="3,2.5", radius=4, end=P.marker("open", "#B45309"))
P.text(cx(4) + COLW + 4, EN_Y + 5, "status", size=5.8, fill=MUTED)

# ------------------------------------------------------------ lanes under the model row
xb = cc(5)
EN_BOTTOM = EN_Y + 23 + 4 * LH + 5
LANE0 = EN_BOTTOM + 16
lanes = [
    (LANE0, 3, "*", "1", "vehicleId"),
    (LANE0 + 19, 2, "*", "1", "customerId"),
    (LANE0 + 38, 1, "*", "0..1", "employeeId"),
]
for ly, col, l1, l2, lbl in lanes:
    tx = cc(col)
    P.path([(xb, mod_bottom[5]), (xb, ly), (tx, ly), (tx, mod_bottom[col])], color=INK, sw=0.9, radius=4)
    P.text(xb - 6, ly - 3, l1, size=6.2, anchor="end", fill=MUTED)
    P.text(tx + 4, ly - 3, l2, size=6.2, fill=MUTED)
    lw = w_est(lbl, 6.2) + 8
    P.rect((xb + tx) / 2 - lw / 2, ly - 5.5, lw, 10, fill=WHITE, stroke="none", sw=0)
    P.text((xb + tx) / 2, ly + 2, lbl, size=6.2, anchor="middle", fill=MUTED)

P.note(28, 700, 202, [
    ("متصل بلا سهم: ارتباط بين كائنين", True),
    ("متقطع بسهم مفتوح: تبعية أو استدعاء", True),
    ("مثلث مفرّغ: وراثة أو تنفيذ واجهة", True),
], size=6.6, title="دليل الأسهم")

# ------------------------------------------------------------ notes
NY = LANE0 + 51
P.note(28, NY, 555, [
    ("الأسهم المتقطعة تبعية: الواجهة تستدعي الخدمة، والخدمة تستدعي المستودع.", True),
    ("المستودع يحوّل سطر الملف إلى كائن بـ fromLine، ويكتبه بـ toLine، ويحدد مفتاحه بـ getIdOf.", True),
    ("كل حقول model خاصة (private) وتُقرأ عبر getters فقط: هذا هو التغليف في المشروع.", True),
], size=7.3, title="قراءة المخطط")

P.note(600, NY, 563, [
    ("مفاتيح العلاقات هي حقول حقيقية: Booking.customerId و vehicleId و employeeId و packageIds.", True),
    ("packageIds نص واحد يفصل بين الباقات ; مثل P001;P003، لذلك علاقة الباقات many-to-many.", True),
    ("Booking.totalCost يُجمّد عند الإنشاء، و Payment.bookingId يربط الدفعة بالحجز لمنع دفع أكثر من المتبقي.", True),
], size=7.3, title="ملاحظات على العلاقات")

P.save("/downloads/diagrams/svg/2-class.svg")
if WARN:
    print("WARNINGS:")
    for w in WARN:
        print("  " + w)
print("page2 ok")
