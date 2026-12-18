# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu kiểm thử:** Đảm bảo các nghiệp vụ cốt lõi của ứng dụng **Pet Spa Mini** (xác thực tài khoản, quản lý gói chăm sóc thú cưng, tính hóa đơn Spa) hoạt động đúng theo đặc tả chuẩn `BUSINESS_RULES.md`, đồng thời phát hiện và ghi nhận trung thực các sai khác (seeded bugs) trong mã nguồn `src/main/` mà không chỉnh sửa code DEV.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5 — `com.demo.junit`):** `AuthService`, `PackageService`, `SpaBillService` (18 Test Cases / 50 lượt thực thi qua `@ParameterizedTest`).
  - **Servlet Test (TestNG + Mockito — `com.demo.testng`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` (11 Test Cases: 4 `smoke`, 7 `regression`).
  - **E2E UI Test (Selenium WebDriver POM — `com.demo.selenium`):** Các luồng `/register`, `/login`, `/packages` (9 Test Cases + Extent Report + Screenshot).
- **Môi trường & Công cụ:** Java 17+ (đã kiểm thử cục bộ trên JDK 25 & cấu hình JDK 17 trên CI), Maven 3.9+, Embedded Tomcat 10.1, Chrome (`--headless=new`), JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0, ExtentReports 5.1.2.
- **Chiến lược dữ liệu test:**
  - Unit Test: gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái RAM giữa các test.
  - Servlet Test: mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và tầng `Service` bằng Mockito.
  - E2E Selenium: sử dụng tài khoản mẫu (`admin`, `locked`) cho các ca đọc/đăng nhập, kết hợp dữ liệu động theo timestamp (`u<ts>` cho đăng ký và `PK-<6 số cuối>` chuẩn `^[A-Z0-9-]{3,15}$` cho CRUD) để chạy lặp lại nhiều lần không trùng dữ liệu.
- **Tiêu chí Pass/Fail:**
  - Đạt tối thiểu ≥ 28 Test Cases (thực hiện 38 Test Cases: 18 JUnit + 11 TestNG + 9 Selenium).
  - Nhóm `smoke` (`mvn test -Ptestng -Dgroups=smoke`) đạt **100% Pass (4/4)**.
  - Mọi Test Case đối chiếu theo `BUSINESS_RULES.md`: khớp đặc tả -> `Pass`; sai khác đặc tả -> ghi nhận `Fail (Bug)` kèm stack trace/screenshot và báo cáo đầy đủ trong Surefire/ExtentReport.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:**
  > *"Nạp file `BUSINESS_RULES.md` làm nguồn đặc tả chuẩn (Single Source of Truth). Hãy thiết kế tối thiểu 28 Test Cases cho dự án Pet Spa Mini chia rõ 3 tầng: JUnit 5 (Service: `AuthService`, `PackageService`, `SpaBillService`), TestNG + Mockito (Servlet + group `smoke`/`regression`), và Selenium POM (`/register`, `/login`, `/packages`). Áp dụng kỹ thuật phân vùng tương đương, giá trị biên và negative testing."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **AI làm tốt:** Sinh được 38 Test Cases có cấu trúc bảng rõ ràng trong `testcase.md`, phủ đủ các quy tắc `BR-AUTH-01..04`, `BR-PKG-01..07`, `BR-SPA-01..04` cùng các điểm biên như mật khẩu 5/6/32/33 ký tự, `dailySlots` 0/100/-1/101, `basePrice` 20.000.000/20.000.001, `petsCount` 1/2/4/5/20/21.
  - **Sinh viên hiệu chỉnh:** Bổ sung riêng ca biên `TC_JU_16` (`basePrice=300.000, petsCount=2, memberCode="PAW15"`) nơi `subtotal = 600.000` nhưng `afterGroup = 540.000 < 600.000` để kiểm chứng điều kiện ngưỡng trên `afterGroup`; tách rõ 4 Test Case thuộc nhóm `smoke` cho TestNG và đồng bộ hóa ID selector thực tế (`#package-id`, `#btn-edit-{id}`, `#btn-delete-{id}`) từ JSP.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > *"Dựa vào `testcase.md` và `BUSINESS_RULES.md`, viết 3 class test JUnit 5 (`AuthServiceTest`, `PackageServiceTest`, `SpaBillServiceTest`) trong `src/test/java/com/demo/junit/`. Dùng `@BeforeEach` gọi `DataStore.getInstance().reset()`, sử dụng `@ParameterizedTest` (`@CsvSource`) cho các ca phân vùng/giá trị biên và giữ nguyên các assertion đúng theo `BUSINESS_RULES.md`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **AI làm tốt:** Tạo nhanh 3 class test với `@ParameterizedTest` gọn gàng (tổng 50 lượt chạy), tự reset `DataStore` trước mỗi test nên không bị ảnh hưởng chéo.
  - **Sinh viên hiệu chỉnh:** Kiểm tra lại tên package, bổ sung test case chuẩn hóa khoảng trắng & chữ hoa/thường (`" pk-006 "`, `" vippet25 "`) và kiểm tra phép làm tròn `Math.round` với giá trị lẻ `100_005 * 0.75 = 75_003.75 -> 75_004`.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > *"Viết test TestNG + Mockito cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` trong `src/test/java/com/demo/testng/`. Phân nhóm `groups = {"smoke"}` và `groups = {"regression"}` với ít nhất 3 test `smoke`. Tạo thêm `TestNGExtentListener` để xuất `reports/testng-extent-report.html` song song với Surefire HTML report."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **AI làm tốt:** Mock đầy đủ `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và các service qua constructor injection sẵn có của từng Servlet; cấu hình `TestNGExtentListener` tạo báo cáo Extent Spark đẹp mắt.
  - **Sinh viên hiệu chỉnh (Debug stack trace thực tế):** Khi chạy trên máy cài JDK 25, Mockito/ByteBuddy gặp lỗi `Mockito cannot mock this class: AuthService` do phiên bản class file mới hơn mức hỗ trợ mặc định của ByteBuddy 1.15.4. Sinh viên đã bổ sung `System.setProperty("net.bytebuddy.experimental", "true")` trước `MockitoAnnotations.openMocks(this)` và kiểm tra `if (mocks != null) mocks.close()` trong `@AfterMethod` giúp chạy mượt mà cả trên JDK 25 cục bộ lẫn JDK 17 trên CI.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:**
  > *"Xây dựng bộ Selenium WebDriver theo mô hình Page Object Model (`pages/` gồm `LoginPage`, `RegisterPage`, `PackagesPage` và `tests/` gồm `BaseSeleniumTest`, `RegisterSeleniumTest`, `LoginSeleniumTest`, `PackageSeleniumTest`). Dùng dữ liệu động theo timestamp, hỗ trợ headless Chrome, tự khởi chạy `AppServer` nếu port 8080 chưa bật, tích hợp `TestWatcher` chụp ảnh màn hình vào `screenshots/` và xuất `reports/selenium-extent-report.html`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **AI làm tốt:** Tách rõ Page Object và Test class, tự động phát hiện Chrome ở `AppData/Local` nếu không nằm ở `Program Files`, tự tạo thư mục `reports/` và `screenshots/`, gắn ảnh chụp màn hình vào từng test case trong Extent Report.
  - **Sinh viên hiệu chỉnh (AI Code Review):** Phát hiện cảnh báo deprecated API ở `element.getAttribute("value")` trên Selenium 4.27 khi compile -> thay bằng `getDomProperty("value")`. Đảm bảo `driver.quit()` nằm trong `finally` của `TestWatcher` để chụp được ảnh màn hình lỗi trước khi đóng trình duyệt.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`):**
  - Kích hoạt tự động khi `push` / `pull_request` vào nhánh `main`/`master` và hỗ trợ `workflow_dispatch` (cho phép chọn chạy `all` hoặc chỉ `smoke`).
  - Cài JDK 17 (Temurin) và cache Maven dependencies.
  - Chạy bắt buộc `mvn -B test -Ptestng -Dgroups=smoke` (không gắn `continue-on-error` -> nhóm `smoke` phải luôn xanh 100%).
  - Chạy `mvn -B test -Pjunit`, `mvn -B test -Ptestng`, khởi chạy nền `AppServer` qua `mvn -B test-compile exec:java`, đợi cổng `8080` sẵn sàng rồi chạy `mvn -B test -Pselenium -Dheadless=true -DbaseUrl=http://localhost:8080`, sau đó tắt `AppServer` ở bước `if: always()`.
  - Các bước full suite gắn `continue-on-error: true` để các bộ test chạy nối tiếp nhau đầy đủ và bước `actions/upload-artifact@v4` (`if: always()`) luôn upload trọn bộ `target/surefire-reports/`, `reports/`, `screenshots/` và `appserver.log` lên GitHub Actions Artifacts.
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 (`SpaBillService.java` — dòng 48, `TC_JU_16` Fail):**
     - *Mô tả:* Khi áp dụng mã `PAW15`, hàm `calculateBill` kiểm tra điều kiện ngưỡng `>= 600_000` trên biến `subtotal` thay vì `afterGroup` (sau khi trừ giảm giá nhóm).
     - *Bằng chứng thực tế:* Input `basePrice = 300_000, petsCount = 2, memberCode = "PAW15"` có `subtotal = 600_000`, `afterGroup = 540_000 < 600_000`. Theo `BR-SPA-03` kết quả phải là `540_000`, nhưng code thực tế trả về `459_000`.
  2. **Bug #2 (`PackageServlet.java` — dòng 47, `TC_NG_10` Fail):**
     - *Mô tả:* Phương thức `doPost()` của `PackageServlet` thiếu kiểm tra xác thực `isAuthenticated(req)`.
     - *Bằng chứng thực tế:* Khi `req.getSession(false)` trả về `null`, request `POST /packages` (`action=delete&id=1`) vẫn đi vào xử lý nghiệp vụ thay vì chuyển hướng về `/login` như quy định tại `BR-PKG-01`.
  3. **Bug #3 (`packages.jsp` — dòng 53, `TC_SE_08` Fail):**
     - *Mô tả:* Ô input ẩn lưu ID gói đang sửa đặt thuộc tính `name="packageId"` trong khi `PackageServlet.doPost()` đọc tham số `req.getParameter("id")`.
     - *Bằng chứng thực tế:* Khi bấm nút **Sửa** (`#btn-edit-{id}`) và bấm **Lưu gói** (`#btn-save`), `id` gửi lên bị `null` khiến servlet hiểu nhầm là tạo mới và báo lỗi `"Mã gói đã tồn tại: PK-444173"` (đã ghi lại trong `screenshots/testEditPackageMustUpdateExistingRecord_FAIL.png`).
