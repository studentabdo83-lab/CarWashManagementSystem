from flow import *

P = Page("مخطط التتابع - إنشاء حجز", "Sequence Diagram - BookingPanel to BookingService to BookingRepository", 5)
P.frame(P.title_ar, P.subtitle_en)

Y0 = 104
XL = [110, 330, 580, 820, 1050]
lifeline(P, XL[0], Y0, 700, "الموظف", actor=True)
lifeline(P, XL[1], Y0, 700, "BookingPanel", "«gui» PagePanel")
lifeline(P, XL[2], Y0, 700, "BookingService", "«service»")
lifeline(P, XL[3], Y0, 700, "BookingRepository", "«repository»")
lifeline(P, XL[4], Y0, 700, "bookings.txt", "data/bookings.txt", fill="#FFFDF6", stroke="#B45309")

activation(P, XL[1], 170, 528)
activation(P, XL[2], 215, 452)
activation(P, XL[3], 300, 412)
activation(P, XL[4], 340, 378)

msg(P, XL[0], XL[1], 170, "تعبئة نموذج الحجز")
msg(P, XL[1], XL[2], 215, "createBooking(booking)")
selfmsg(P, XL[2], 248, "التحقق من البيانات وحساب totalCost", w=30)
msg(P, XL[2], XL[3], 300, "insert(booking)")
msg(P, XL[3], XL[4], 340, "toLine + إضافة سطر")
retmsg(P, XL[4], XL[3], 378, "ok")
retmsg(P, XL[3], XL[2], 412, "void")
retmsg(P, XL[2], XL[1], 452, "void أو ValidationException")
selfmsg(P, XL[1], 486, "refresh()  ←  إعادة تحميل الجدول", w=26)
retmsg(P, XL[1], XL[0], 528, "الحجز ظاهر بحالة WAITING")

note_at(P, 1120, 566, [
    ("داخل createBooking بالترتيب: requireLogin، ثم وجود العميل، ثم وجود المركبة وأن مالكها هو نفس العميل،", True),
    ("ثم وجود كل باقة في packageIds، ثم أن التاريخ ليس في الماضي، ثم أن الموظف المختار غير مشغول في نفس الفترة.", True),
    ("وبعدها totalCost = مجموع أسعار الباقات، والحالة WAITING، والمعرّف من nextId(\"B\", 3) مثل B001.", True),
], size=7.2, title="التحقق داخل الخدمة")

note_at(P, 660, 566, [
    ("أي شرط يفشل يرمي ValidationException", True),
    ("قبل أي كتابة في الملف، فلا يُحفظ حجز ناقص.", True),
], size=7.2, title="لا حفظ جزئي")

note_at(P, 1120, 664, [
    ("isEmployeeBusy يقارن مدة الباقات مع حجوزات", True),
    ("نفس الموظف في نفس اليوم، ويرفض التداخل.", True),
], size=7.2, title="تعارض المواعيد")

P.save("/downloads/diagrams/svg/5-seq-booking.svg")
if WARN:
    print("WARNINGS:")
