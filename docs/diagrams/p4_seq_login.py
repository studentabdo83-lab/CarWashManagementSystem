from flow import *

P = Page("مخطط التتابع - تسجيل الدخول", "Sequence Diagram - LoginFrame to AuthService to UserRepository", 4)
P.frame(P.title_ar, P.subtitle_en)

Y0 = 104
XL = [120, 350, 570, 790, 1010]
lifeline(P, XL[0], Y0, 760, "الموظف", actor=True)
lifeline(P, XL[1], Y0, 760, "LoginFrame", "«gui» JFrame")
lifeline(P, XL[2], Y0, 760, "AuthService", "«static» login()")
lifeline(P, XL[3], Y0, 760, "UserRepository", "«repository»")
lifeline(P, XL[4], Y0, 760, "users.txt", "data/users.txt", fill="#FFFDF6", stroke="#B45309")

activation(P, XL[1], 172, 596)
activation(P, XL[2], 228, 502)
activation(P, XL[3], 284, 446)
activation(P, XL[4], 340, 390)

msg(P, XL[0], XL[1], 172, "login(user, pass)")
msg(P, XL[1], XL[2], 228, "login(username, password)")
msg(P, XL[2], XL[3], 284, "findByUsername(username)")
msg(P, XL[3], XL[4], 340, "قراءة كل السطور")
retmsg(P, XL[4], XL[3], 390, "lines")
retmsg(P, XL[3], XL[2], 446, "User أو null")
retmsg(P, XL[2], XL[1], 502, "true / false + currentUser")
selfmsg(P, XL[1], 540, "new MainFrame(user)  ←  عند النجاح")
retmsg(P, XL[1], XL[0], 596, "النافذة الرئيسية أو رسالة خطأ")

note_at(P, 620, 650, [
    ("AuthService يحفظ المستخدم الحالي في حقل static،", True),
    ("ولذلك كل خدمة تبدأ بـ requireLogin() قبل أي عمل.", True),
    ("و hasRole(Role.ADMIN) هي التي تحمي صفحات المدير.", True),
], size=7.2, title="الجلسة")

note_at(P, 1120, 650, [
    ("لو كانت البيانات خطأ لا تُفتح MainFrame،", True),
    ("وتظهر رسالة داخل شاشة الدخول فقط.", True),
    ("و MainFrame يضيف الصفحات حسب دور المستخدم.", True),
], size=7.2, title="عند الفشل")

note_at(P, 1120, 745, [
    ("المستخدمون يُقرأون من users.txt عبر UserRepository.fromLine، وكلمة المرور تُقارن كما هي مخزنة في الملف.", True),
], size=7.2)

P.save("/downloads/diagrams/svg/4-seq-login.svg")
if WARN:
    print("WARNINGS:")
