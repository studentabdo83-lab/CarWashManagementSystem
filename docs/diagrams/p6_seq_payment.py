from flow import *

P = Page("مخطط التتابع - تسجيل دفعة وإيصال", "Sequence Diagram - PaymentPanel to PaymentService to payments.txt", 6)
P.frame(P.title_ar, P.subtitle_en)

Y0 = 104
XL = [110, 340, 600, 840, 1060]
lifeline(P, XL[0], Y0, 700, "الموظف", actor=True)
lifeline(P, XL[1], Y0, 700, "PaymentPanel", "«gui» PagePanel")
lifeline(P, XL[2], Y0, 700, "PaymentService", "«service»")
lifeline(P, XL[3], Y0, 700, "PaymentRepository", "«repository»")
lifeline(P, XL[4], Y0, 700, "payments.txt", "data/payments.txt", fill="#FFFDF6", stroke="#B45309")

activation(P, XL[1], 170, 486)
activation(P, XL[2], 215, 420)
activation(P, XL[3], 265, 380)
activation(P, XL[4], 305, 345)

msg(P, XL[0], XL[1], 170, "اختيار الحجز والمبلغ")
msg(P, XL[1], XL[2], 215, "recordPayment(payment)")
selfmsg(P, XL[2], 248, "قراءة الحجز وحساب المتبقي", w=30)
msg(P, XL[2], XL[3], 305, "insert(payment)")
msg(P, XL[3], XL[4], 345, "toLine + إضافة سطر")
retmsg(P, XL[4], XL[3], 380, "ok")
retmsg(P, XL[3], XL[2], 420, "void")
retmsg(P, XL[2], XL[1], 456, "void أو ValidationException")

msg(P, XL[1], XL[2], 500, "generateReceipt(paymentId)")
selfmsg(P, XL[2], 528, "بناء نص الإيصال", w=30)
retmsg(P, XL[2], XL[1], 578, "String receipt")
retmsg(P, XL[1], XL[0], 620, "الإيصال للطباعة")

note_at(P, 1120, 656, [
    ("recordPayment يرفض المبلغ لو كان صفرًا أو سالبًا، أو أكبر من المتبقي (totalCost ناقص ما دُفع)، ويرفض الدفع لحجز ملغى.", True),
    ("ثم يولّد المعرّف من nextId(\"PAY\", 3) ورقم الإيصال RCPT-PAY001، ويكتب السطر في payments.txt.", True),
], size=7.2, title="قواعد الدفع")

note_at(P, 600, 748, [
    ("generateReceipt يجمع اسم العميل والمركبة والباقات", True),
    ("والمدفوع والمتبقي في نص واحد للطباعة.", True),
], size=7.2)

note_at(P, 1120, 748, [
    ("الحجز يُقرأ من bookings.txt عبر BookingRepository", True),
    ("قبل حساب المتبقي، ثم يُقرأ مرة أخرى لبناء الإيصال.", True),
], size=7.2)

P.save("/downloads/diagrams/svg/6-seq-payment.svg")
if WARN:
    print("WARNINGS:")
