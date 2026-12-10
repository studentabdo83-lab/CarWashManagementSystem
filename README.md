# SparkleWash - Car Wash Management System

A desktop Car Wash Management System written in **Java (Swing)** for the Software Engineering
course, built to the SRS of **Project 13**. The program keeps all of its data in plain text files
inside the `data` folder, so it runs anywhere without a database.

* An **employee** signs in, registers the customer and the car, creates a booking for one or more
  wash packages, moves the booking from *Waiting* to *In Progress* to *Completed*, records the
  payment and prints the receipt.
* An **admin** does everything an employee does, and also manages the employee accounts, the wash
  packages, the employee records, and reads the four reports.

---

## 1. How to run it in NetBeans

1. Install **NetBeans** (any recent version) and a **JDK** (8, 11 or 17 all work).
2. `File -> Open Project...` and pick the `CarWashManagementSystem` folder you cloned.
   The project is a normal NetBeans Ant project, so it opens straight away - no wizard.
3. Press **Run** (F6). The sign in window opens.

The project files (`build.xml`, `nbproject/project.properties`, `nbproject/project.xml`,
`nbproject/build-impl.xml`, `nbproject/genfiles.properties`, `manifest.mf`) are part of the
repository. The source package folder is `src`, the main class is `Main`, and the run target starts
the program with the project folder as the working directory, so it always finds `data` and
`assets`.

If your NetBeans ever asks to regenerate `nbproject/build-impl.xml`, let it: the regenerated file
does the same job.

### Run it without NetBeans

With **Ant** installed:

```
ant clean jar
java -jar dist/CarWashManagementSystem.jar
```

Run those two commands from the project folder, because the program reads `data` and `assets`
relative to it.

Without Ant:

```
javac -d build/classes $(find src -name "*.java")
java -cp build/classes Main
```

On Windows: `run.bat`. On Linux / macOS: `./run.sh`.

---

## 2. Demo accounts

| Username | Password    | Role     | Name            |
|----------|-------------|----------|-----------------|
| `admin`  | `admin123`  | ADMIN    | Youssef Ibrahim |
| `mona`   | `mona123`   | EMPLOYEE | Mona Hassan     |
| `kareem` | `kareem123` | EMPLOYEE | Kareem Adel     |

The data folder already holds four wash packages, three customers, four cars and two employees.
The first time the program starts it also writes a small demo week of bookings and payments
(dated around today) so the dashboard and the reports show real numbers immediately. After that the
files are only changed by the program itself.

---

## 3. What each role can do

**ADMIN** - Dashboard, Bookings, Customers, Vehicles, Payments, Packages, Employees, Users,
Reports, Profile.

**EMPLOYEE** - Dashboard, Bookings, Customers, Vehicles, Payments, Profile.

Hiding a page is not the only protection: every service method checks the role of the signed in
user itself and throws `AccessDeniedException` when the role is not allowed. An employee who calls
`ReportService` or `WashPackageService.addPackage` directly is refused exactly the same way.

---

## 4. The business rules that are enforced

| Rule | Where |
|------|-------|
| User id and username are unique | `UserService` |
| Plate number is unique | `VehicleService` |
| Price > 0 and duration > 0 | `WashPackageService` |
| A booking needs a customer, a car, at least one package and a valid date and time | `BookingService.createBooking` |
| The car must belong to the customer of the booking | `BookingService.createBooking` |
| The same employee cannot take two bookings that overlap in time | `BookingService.isEmployeeBusy` |
| `WAITING -> IN_PROGRESS -> COMPLETED`; `CANCELLED` only from `WAITING` or `IN_PROGRESS`; nothing changes after `COMPLETED` or `CANCELLED` | `BookingService.updateStatus` / `cancelBooking` |
| A payment may not go above the remaining amount, and a cancelled booking takes no payment | `PaymentService.recordPayment` |
| A customer, car, package or employee that a booking refers to cannot be deleted | the four services |
| Every successful change is written to the file immediately | `TextRepository` |
| Cost = sum of the package prices, frozen into the booking when it is created | `BookingService.calculateTotalCost` |
| Remaining = total cost - the payments of the booking | `PaymentService.getRemainingAmount` |

---

## 5. Project structure

```
CarWashManagementSystem
  src/
    Main.java                the entry point
    model/                   User, Employee, WashPackage, Customer, Vehicle,
                             Booking, Payment, Role, BookingStatus
    repository/              one class per text file + TextRepository (the shared base class)
    service/                 the business rules and the permission checks
    gui/                     the windows and the pages
      Theme.java             colours, fonts, tables, small helpers
      LoginFrame.java        the sign in window
      MainFrame.java         the main window and the page switching
      Sidebar.java           the top bar with the pages of the current role
      DashboardPanel.java    today at a glance
      BookingPanel.java      new booking + status changes
      OrderDetailsPanel.java everything about one order (opens from Bookings)
      CustomerPanel.java     customers
      VehiclePanel.java      cars
      PaymentPanel.java      payments and receipts
      WashPackagePanel.java  packages (admin)
      EmployeePanel.java     employees and assigning them (admin)
      UserPanel.java         login accounts (admin)
      ReportPanel.java       the four reports (admin)
      ProfilePanel.java      my account and my password
      components/            rounded panels and buttons, pills, table helpers, page base class
  data/                      users, employees, packages, customers, vehicles,
                             bookings, payments  (pipe separated text)
  docs/                      the SRS of Project 13
```

The data files use the exact field order of the SRS:

```
users.txt       id|name|username|password|role
employees.txt   id|name|phone|position|userId
packages.txt    id|name|description|price|durationMinutes
customers.txt   id|name|phone|email
vehicles.txt    id|plateNumber|model|color|ownerId
bookings.txt    id|customerId|vehicleId|packageIds|employeeId|appointmentDate|appointmentTime|status|totalCost
payments.txt    id|bookingId|amount|paymentDate|receiptNumber
```

Dates are `yyyy-MM-dd`, times are `HH:mm`, and `packageIds` is the chosen packages joined with `;`
(for example `P001;P003`).

---

## 6. Where the OOP concepts are (for the discussion)

* **Encapsulation** - every model class has private fields with getters and setters; the GUI never
  touches a data file, and the services never touch a Swing component.
* **Inheritance** - `TextRepository<T>` is the base of all seven repositories, `PagePanel` is the
  base of all ten pages, and `RoundedButton`, `RoundedPanel` and `PillLabel` extend Swing classes.
* **Abstraction** - `TextRepository` declares `fromLine`, `toLine` and `getIdOf` and writes the
  reading, saving and id generation once; each repository only says what one line means.
* **Polymorphism** - the same `loadAll()` / `saveAll()` work for every repository, `refresh()` is
  called on every page through the `Refreshable` interface, and `paintComponent` is overridden to
  draw the rounded buttons and cards.

The three layers only talk to their neighbours:

```
gui  ->  service  ->  repository  ->  data/*.txt
```

---

## 7. The flow in one line

`Login -> (Customers) register the customer -> (Vehicles) register the car -> (Bookings) pick the
customer, the car, the packages, the date, the time and the employee -> Save -> the booking starts
as Waiting -> Start service -> Mark completed -> (Payments) record what the customer paid and print
the receipt -> (Reports) the day, the completed work, the money and the most requested packages.`

---

## 8. تشغيل سريع (بالعربي)

1. افتح NetBeans ثم `File > Open Project` واختر مجلد المشروع.
2. اضغط Run (أو من سطر الأوامر: `ant clean jar` ثم `java -jar dist/CarWashManagementSystem.jar`).
3. الدخول: `admin / admin123` (مدير)، أو `mona / mona123` (موظف)، أو `kareem / kareem123` (موظف).

البيانات كلها في مجلد `data` كملفات نصية. أول تشغيل يضيف حجوزات ومدفوعات تجريبية بتاريخ اليوم
حتى تظهر الأرقام في الـ Dashboard والـ Reports، وبعدها البرنامج هو الذي يعدل الملفات.
