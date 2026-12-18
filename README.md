# Pet Spa Mini — Đề bài Kiểm thử Tự động (SOF309)

Dự án mẫu môn **SOF309 — Kiểm thử nâng cao cùng AI (Java)** sử dụng kiến trúc **Servlet – JSP + Embedded Tomcat + dữ liệu file CSV** (không cần cài đặt Tomcat ngoài hay Database).

> **Nguyên tắc làm bài:** Sinh viên clone repository này về, **chỉ viết phần Test và Tài liệu** (tuyệt đối **không tự ý sửa code phần DEV** trong `src/main/`). Các test case phải được thiết kế bám sát đặc tả nghiệp vụ chuẩn trong `BUSINESS_RULES.md` và ghi nhận trung thực kết quả thực thi thực tế.

---

## 1. Yêu cầu bài kiểm tra (Sinh viên phải hoàn thành)

### Yêu cầu 1: Thiết kế Test Case (`testcase.md`)
* Sử dụng **Gen AI + kỹ thuật RAG** (nạp `BUSINESS_RULES.md` làm ngữ cảnh) để thiết kế Test Case (áp dụng phân vùng tương đương, giá trị biên, negative test).
* Ghi đầy đủ vào file `testcase.md`, **chia rõ từng test case thuộc phần nào**:
  1. **JUnit 5** (Unit Test tầng `Service`)
  2. **TestNG** (Servlet Test & Group `smoke`)
  3. **Selenium** (E2E UI Test)
* **Số lượng tối thiểu: 28 Test Cases** (JUnit ≥ 12 TC, TestNG ≥ 8 TC, Selenium ≥ 8 TC).
* Cập nhật kết quả `Pass` / `Fail` thực tế sau khi chạy code test.

### Yêu cầu 2: Viết code kiểm thử cho 3 công cụ (`src/test/java/com/demo/`)
1. **JUnit 5** (`src/test/java/com/demo/junit/` — **tối thiểu 12 Test Cases**):
   * Viết Unit Test cho cả 3 class `AuthService`, `PackageService`, `SpaBillService` (bao gồm case hợp lệ, không hợp lệ và giá trị biên).
   * Khuyến khích dùng `@ParameterizedTest`, `@BeforeEach` (gọi `DataStore.getInstance().reset()`), `Assertions` và Mockito khi cần.
2. **TestNG** (`src/test/java/com/demo/testng/` + `testng.xml` — **tối thiểu 8 Test Cases**):
   * Viết test cho tầng `Servlet` (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`) bằng cách mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`.
   * Phân nhóm test rõ ràng với `groups = {"smoke", "regression"}` (ít nhất **3 Test Cases** thuộc group `smoke`) và cấu hình `testng.xml` để chạy được riêng group `smoke`.
3. **Selenium WebDriver** (`src/test/java/com/demo/selenium/` — **tối thiểu 8 Test Cases**):
   * Áp dụng mô hình **Page Object Model (POM)** (`pages/` và `tests/`).
   * Kiểm thử tự động đầy đủ 3 luồng giao diện: **Đăng ký** (`/register` — ≥ 2 TC), **Đăng nhập** (`/login` — ≥ 2 TC), và **CRUD + Tìm kiếm Gói Spa** (`/packages` — ≥ 4 TC).

### Yêu cầu 3: Xuất Test Report (Báo cáo kiểm thử)
Sinh viên phải cấu hình và xuất đầy đủ **Test Report** cho các bộ test đã chạy:
* **JUnit 5:** Báo cáo Maven Surefire (`target/surefire-reports/`).
* **TestNG:** Xuất **TestNG HTML Report** (`target/surefire-reports/emailable-report.html` hoặc `index.html`) và/hoặc **Extent Report** (thư viện `extentreports` đã được khai báo sẵn trong `pom.xml`).
* **Selenium:** Xuất báo cáo kết quả chạy UI (Extent Report / Surefire Report) kèm **ảnh chụp màn hình (screenshot)** cho các bước/case kiểm thử quan trọng hoặc khi test thất bại.
  * *Lưu ý:* Thiết kế dữ liệu test độc lập/động (ví dụ gắn timestamp cho `username` hoặc mã gói mới như `PK-<6 số cuối timestamp>` đúng chuẩn `^[A-Z0-9-]{3,15}$`) để có thể chạy lại bộ test Selenium nhiều lần liên tiếp khi bảo vệ mà không lỗi trùng dữ liệu trên RAM của `AppServer`.

### Yêu cầu 4: Tích hợp CI/CD với GitHub Actions (Y5)
Sinh viên đẩy toàn bộ source code lên GitHub và tạo workflow trong `.github/workflows/` để:
* Tự động chạy test khi `push` / `pull_request`.
* Hỗ trợ chạy riêng group `smoke` (`mvn test -Ptestng -Dgroups=smoke`).
* Tự động upload các file Test Report (`target/surefire-reports/`, Extent Report, screenshot) lên **GitHub Actions Artifacts**.
* *(Gợi ý: Trên CI cần khởi chạy nền `AppServer` trước khi chạy Selenium và cấu hình Chrome ở chế độ `--headless=new`.)*

### Yêu cầu 5: Test Plan & Minh chứng ứng dụng AI (`AI_EVIDENCE.md` — Y2 & Y6)
Sinh viên điền đầy đủ nội dung vào file `AI_EVIDENCE.md`:
* **Test Plan ngắn gọn (Y2):** Mục tiêu, phạm vi, công cụ, chiến lược dữ liệu test và tiêu chí Pass/Fail.
* **Minh chứng 5 giai đoạn sử dụng AI (Y6):** (1) Gen AI + RAG thiết kế Test Case, (2) Sinh Page Object & Test Script, (3) Debug stack trace / lỗi, (4) Sinh & giải thích file YAML GitHub Actions, (5) AI Code Review & quyết định tiếp thu.

### Yêu cầu 6: Chuẩn bị bảng trình bày / bảo vệ
Khi bảo vệ trước giảng viên, sinh viên trình bày kết quả theo cấu trúc bảng sau:

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | Danh sách/số lượng TC trong `testcase.md` | Danh sách/số lượng TC (có tag `smoke`) | Danh sách/số lượng TC UI (Register, Login, CRUD) |
| **Các class đã code** | `*ServiceTest.java` | `*ServletTestNG.java` + `testng.xml` | `*Page.java` + `*SeleniumTest.java` |
| **Kết quả & Report** | Kết quả chạy `mvn test -Pjunit` + Surefire Report | Kết quả chạy `mvn test -Ptestng` (`smoke`) + TestNG/Extent Report | Kết quả chạy `mvn test -Pselenium` + Report & Screenshot |

---

## 2. Quy cách nộp bài & Thang điểm đánh giá
* **Đóng gói nộp LMS:** `<TenSV>_<MSSV>_SOF309_Assignment.zip` (bao gồm toàn bộ source code, `testcase.md`, `AI_EVIDENCE.md`, `.github/workflows/`).
* **Thang điểm theo `Assignment.pdf`:**
  * **Mức C (50% – 69%):** Hoàn thành Y1 – Y3 và trả lời tương đối các câu hỏi bảo vệ.
  * **Mức B (70% – 79%):** Hoàn thành Y1 – Y5 và trả lời được các câu hỏi bảo vệ.
  * **Mức A (80% – 100%):** Hoàn thành đầy đủ Y1 – Y6 và bảo vệ tốt trước giảng viên.

---

## 3. Tài khoản & Dữ liệu mẫu (trong `src/main/resources/data/`)
* **Tài khoản active:** `admin` / `Admin123` (`ADMIN`) và `staff` / `Staff123` (`USER`)
* **Tài khoản bị khóa:** `locked` / `Locked123`
* **Gói Spa mẫu:** 5 gói (`PK-001` – `PK-005`, trong đó `PK-005` có `dailySlots = 0`)

---

## 4. Cách chạy ứng dụng Web (DEV)
```bash
mvn compile exec:java
```
Hoặc chạy trực tiếp hàm `main` trong `src/main/java/com/demo/AppServer.java`.
Sau khi chạy, mở trình duyệt tại: `http://localhost:8080`

---

## 5. Lệnh chạy từng bộ Test
```bash
# 1. Chạy JUnit 5 (mặc định)
mvn test -Pjunit

# 2. Chạy TestNG (tất cả hoặc chỉ group smoke)
mvn test -Ptestng
mvn test -Ptestng -Dgroups=smoke

# 3. Chạy Selenium (cần bật AppServer trước)
mvn test -Pselenium
```

---

## 6. Tài liệu đi kèm
* `BUSINESS_RULES.md`: Đặc tả quy tắc nghiệp vụ chuẩn (dùng cho Gen AI + RAG).
* `testcase.md`: Khung ghi Test Case chia rõ 3 phần (**JUnit | TestNG | Selenium**).
* `AI_EVIDENCE.md`: Khung ghi Test Plan ngắn gọn (Y2) & Minh chứng 5 giai đoạn ứng dụng AI (Y6).
