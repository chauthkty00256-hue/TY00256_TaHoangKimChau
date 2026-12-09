# TÀI LIỆU THIẾT KẾ TEST CASE — MINI SHOP (`testcase.md`)

> **Nguồn đặc tả nghiệp vụ duy nhất (RAG Context):** `BUSINESS_RULES.md`  
> **Nguyên tắc thực hiện:** Mọi Expected Result bám sát tuyệt đối `BUSINESS_RULES.md`. Không chỉnh sửa mã nguồn trong `src/main/`. Kết quả thực tế (`Actual Result`) và trạng thái (`Status`) chỉ được cập nhật trung thực sau khi thực thi bộ test tự động.

---

## TỔNG QUAN PHẠM VI & PHÂN BỔ TEST CASE

| Phần | Công cụ / Tầng kiểm thử | Phạm vi đối tượng kiểm thử | Số lượng TC | Mã TC | Kỹ thuật áp dụng |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Phần 1** | **JUnit 5** (Unit Test tầng Service) | `AuthService`, `ProductService`, `DiscountService` | **16** | `TC_JU_01` – `TC_JU_16` | EP, BVA, Negative |
| **Phần 2** | **TestNG** (Servlet Test & Group `smoke`) | `LoginServlet`, `RegisterServlet`, `ProductServlet` (**4 TC** thuộc group `smoke`) | **10** | `TC_TN_01` – `TC_TN_10` | EP, BVA, Negative |
| **Phần 3** | **Selenium WebDriver** (E2E UI Test - POM) | `/register` (2 TC), `/login` & phân quyền (3 TC), `/products` CRUD & Search (5 TC) | **10** | `TC_SL_01` – `TC_SL_10` | EP, BVA, Negative |
| **Tổng cộng** | | | **36** | | |

### Ma trận truy vết Business Rules (RTM)

| Mã Business Rule | Nội dung tóm tắt | Test Cases bao phủ |
| :--- | :--- | :--- |
| **BR-AUTH-01** | Đăng nhập (`login`), trạng thái `active`, phân biệt hoa/thường mật khẩu, session `currentUser`, redirect `/products` | `TC_JU_01`, `TC_JU_02`, `TC_JU_03`, `TC_TN_01`, `TC_TN_02`, `TC_SL_03`, `TC_SL_04` |
| **BR-AUTH-02** | Đăng ký (`register`), biên độ dài & định dạng `username`/`email`/`password`/`confirmPassword`, `role=USER`, `active=true`, redirect `/login?registered=true` | `TC_JU_04`, `TC_JU_05`, `TC_TN_03`, `TC_TN_04`, `TC_SL_01`, `TC_SL_02` |
| **BR-PROD-01** | Phân quyền truy cập mọi thao tác `GET`, `POST` trên `/products`; chưa đăng nhập redirect `/login` | `TC_TN_05`, `TC_TN_06`, `TC_TN_07`, `TC_TN_08`, `TC_TN_10`, `TC_SL_05` |
| **BR-PROD-02** | Ràng buộc Thêm mới & Cập nhật sản phẩm (`code` viết hoa & trùng mã, `name` 3–100, `price` >0..1 tỷ, `quantity` 0..10.000, `category` không rỗng) | `TC_JU_06`, `TC_JU_07`, `TC_JU_08`, `TC_TN_08`, `TC_TN_09`, `TC_SL_06`, `TC_SL_07`, `TC_SL_08` |
| **BR-PROD-03** | Tìm kiếm không phân biệt hoa/thường theo `code`/`name`/`category` (rỗng trả toàn bộ) & Xóa theo ID (`true`/`false`) | `TC_JU_09`, `TC_JU_10`, `TC_TN_05`, `TC_TN_10`, `TC_SL_09`, `TC_SL_10` |
| **BR-DISC-01** | Đầu vào `DiscountService.calculateFinalPrice`: `unitPrice > 0`, `quantity > 0` | `TC_JU_11`, `TC_JU_12` |
| **BR-DISC-02** | Bulk Discount theo số lượng: `1–4` (0%), `5–9` (5%), `>= 10` (10%) trên `subtotal` | `TC_JU_12`, `TC_JU_13`, `TC_JU_14`, `TC_JU_15` |
| **BR-DISC-03** | Coupon (`null`/rỗng, `SALE10` 10% tối đa 100.000đ, `VIP50K` 50.000đ) xét trên `afterBulk >= 500.000`; mã khác ném `IllegalArgumentException` | `TC_JU_12`, `TC_JU_13`, `TC_JU_14`, `TC_JU_15`, `TC_JU_16` |

---

## PHẦN 1: JUNIT 5 — UNIT TEST TẦNG SERVICE (`TC_JU_01` – `TC_JU_16`)

*Phạm vi: `com.demo.service.AuthService`, `com.demo.service.ProductService`, `com.demo.service.DiscountService`.*

### Bảng tóm tắt Phần 1 (JUnit 5)

| Test Case ID | Class / Method đích | Tên Test Case | Kỹ thuật | Tham chiếu BR | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_JU_01` | `AuthService.login` | Đăng nhập thành công với tài khoản active và mật khẩu khớp chính xác | EP | `BR-AUTH-01` | **PASS** |
| `TC_JU_02` | `AuthService.login` | Đăng nhập thất bại khi tài khoản bị khóa (`active == false`) | Negative / EP | `BR-AUTH-01` | **PASS** |
| `TC_JU_03` | `AuthService.login` | Đăng nhập thất bại khi sai hoa/thường mật khẩu, rỗng/null hoặc user không tồn tại | Negative | `BR-AUTH-01` | **PASS** |
| `TC_JU_04` | `AuthService.register` | Đăng ký thành công tại giá trị biên độ dài `username` (4, 20) và `password` (6, 20) | BVA / EP | `BR-AUTH-02` | **PASS** |
| `TC_JU_05` | `AuthService.register` | Đăng ký thất bại khi vi phạm biên độ dài, định dạng, trùng lặp hoặc sai `confirmPassword` | BVA / Negative | `BR-AUTH-02` | **PASS** |
| `TC_JU_06` | `ProductService.create` | Thêm mới sản phẩm thành công tại các giá trị biên hợp lệ và chuẩn hóa viết hoa `code` | BVA / EP | `BR-PROD-02` | **PASS** |
| `TC_JU_07` | `ProductService.create` | Thêm mới sản phẩm thất bại khi vi phạm biên `name`, `price`, `quantity`, trùng mã hoặc rỗng | BVA / Negative | `BR-PROD-02` | **PASS** |
| `TC_JU_08` | `ProductService.update` | Cập nhật sản phẩm cho phép giữ nguyên mã của chính mình và từ chối trùng mã SP khác / ID không tồn tại | EP / Negative | `BR-PROD-02` | **PASS** |
| `TC_JU_09` | `ProductService.search` | Tìm kiếm theo `code`, `name`, `category` không phân biệt hoa/thường và từ khóa rỗng/không khớp | EP | `BR-PROD-03` | **PASS** |
| `TC_JU_10` | `ProductService.delete` | Xóa sản phẩm với ID tồn tại trả `true` và ID không tồn tại trả `false` | EP / Negative | `BR-PROD-03` | **PASS** |
| `TC_JU_11` | `DiscountService.calculateFinalPrice` | Tính giá thất bại khi `unitPrice <= 0` hoặc `quantity <= 0` | BVA / Negative | `BR-DISC-01` | **PASS** |
| `TC_JU_12` | `DiscountService.calculateFinalPrice` | Tính Bulk Discount tại các biên số lượng `1, 4, 5, 9, 10` khi không áp mã giảm giá | BVA / EP | `BR-DISC-01`, `BR-DISC-02`, `BR-DISC-03` | **PASS** |
| `TC_JU_13` | `DiscountService.calculateFinalPrice` | Áp mã `SALE10` khi `afterBulk >= 500.000` (tại biên 500.000, trong ngưỡng và chạm trần 100.000đ) | BVA / EP | `BR-DISC-02`, `BR-DISC-03` | **PASS** |
| `TC_JU_14` | `DiscountService.calculateFinalPrice` | Áp mã `VIP50K` tại biên `afterBulk = 500.000` và cận biên dưới `afterBulk = 499.000` | BVA / EP | `BR-DISC-02`, `BR-DISC-03` | **PASS** |
| `TC_JU_15` | `DiscountService.calculateFinalPrice` | Áp mã `SALE10` và `VIP50K` khi `subtotal >= 500.000` nhưng `afterBulk < 500.000` | BVA | `BR-DISC-02`, `BR-DISC-03` | **FAIL (Defect DEV)** |
| `TC_JU_16` | `DiscountService.calculateFinalPrice` | Áp mã giảm giá không hợp lệ ném `IllegalArgumentException` | Negative | `BR-DISC-03` | **PASS** |

> **Kết quả thực thi thực tế (`mvn test -Pjunit`):** Tổng 65 lượt test (`AuthServiceTest`: 23/23 PASS, `ProductServiceTest`: 23/23 PASS, `DiscountServiceTest`: 17/19 PASS, 2 FAIL tại `TC_JU_15`). Báo cáo Surefire: `target/surefire-reports/`.

---

### Chi tiết từng Test Case — Phần 1 (JUnit 5)

#### TC_JU_01
- **Test Case ID:** `TC_JU_01`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng nhập thành công với tài khoản active và mật khẩu khớp chính xác — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Đăng nhập `login`: tài khoản tồn tại trong `users.csv`, `active == true`, mật khẩu khớp chính xác phân biệt hoa/thường)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; tài khoản `admin` (`Admin@123`, `role = ADMIN`, `active = true`) tồn tại trong `users.csv`.
- **Dữ liệu đầu vào (Test Data):** `username = "admin"`, `password = "Admin@123"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `AuthService`.
  2. Gọi `authService.login("admin", "Admin@123")`.
  3. Kiểm tra đối tượng `User` trả về.
- **Kết quả mong đợi (Expected Result):** Trả về đối tượng `User` khác `null` có `username = "admin"`, `role = "ADMIN"`, `active = true`.
- **Kết quả thực tế (Actual Result):** Trả về đúng đối tượng `User` (`admin`, `ADMIN`, `active = true`), xác minh Mockito `findUserByUsername` cũng đạt yêu cầu (`AuthServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_02
- **Test Case ID:** `TC_JU_02`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng nhập thất bại khi tài khoản bị khóa (`active == false`) — **Negative Testing / EP (Invalid)**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Tài khoản phải ở trạng thái `active == true`; tài khoản bị khóa `lockeduser` không được đăng nhập)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; tài khoản `lockeduser` (`Lock@123`, `active = false`) tồn tại trong `users.csv`.
- **Dữ liệu đầu vào (Test Data):** `username = "lockeduser"`, `password = "Lock@123"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `AuthService`.
  2. Gọi `authService.login("lockeduser", "Lock@123")`.
  3. Kiểm tra ngoại lệ ném ra.
- **Kết quả mong đợi (Expected Result):** Không cho phép đăng nhập, ném `IllegalStateException` báo tài khoản đã bị khóa.
- **Kết quả thực tế (Actual Result):** Ném `IllegalStateException("Tai khoan da bi khoa")` đúng như mong đợi (`AuthServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_03
- **Test Case ID:** `TC_JU_03`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng nhập thất bại khi sai hoa/thường mật khẩu, dữ liệu rỗng/null hoặc tài khoản không tồn tại — **Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (`username` và `password` không được rỗng/null; tài khoản phải tồn tại; mật khẩu phải khớp chính xác phân biệt hoa/thường)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; tài khoản `admin` có mật khẩu `Admin@123`.
- **Dữ liệu đầu vào (Test Data):**
  - Case A (sai hoa/thường mật khẩu): `username = "admin"`, `password = "admin@123"`
  - Case B (`username` rỗng): `username = ""`, `password = "Admin@123"`
  - Case C (`password` null): `username = "admin"`, `password = null`
  - Case D (tài khoản không tồn tại): `username = "khongtontai"`, `password = "Admin@123"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `AuthService`.
  2. Lần lượt gọi `authService.login(username, password)` với các bộ dữ liệu Case A, B, C, D.
  3. Kiểm tra ngoại lệ ném ra ở từng trường hợp.
- **Kết quả mong đợi (Expected Result):** Cả 4 trường hợp đều bị từ chối đăng nhập và ném `IllegalArgumentException`.
- **Kết quả thực tế (Actual Result):** Tất cả 7 bộ dữ liệu âm (sai hoa/thường, rỗng, khoảng trắng, null, không tồn tại) đều ném `IllegalArgumentException` đúng mong đợi (`AuthServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_04
- **Test Case ID:** `TC_JU_04`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng ký thành công tại giá trị biên độ dài `username` (4 và 20 ký tự) và `password` (6 và 20 ký tự) — **BVA (Valid Boundaries) & EP**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (`username` 4–20 ký tự gồm chữ/số/`_`; `email` hợp lệ không trùng; `password` 6–20 ký tự có >=1 chữ hoa & >=1 chữ số; `confirmPassword` khớp; tạo user mới `role = USER`, `active = true`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; các `username` và `email` thử nghiệm chưa tồn tại.
- **Dữ liệu đầu vào (Test Data):**
  - Biên dưới: `username = "ab_1"` (4 ký tự), `email = "min4@fpt.edu.vn"`, `password = "Abcde1"` (6 ký tự), `confirmPassword = "Abcde1"`
  - Biên trên: `username = "user_name_1234567890"` (20 ký tự), `email = "max20@fpt.edu.vn"`, `password = "Abcdefghij1234567890"` (20 ký tự), `confirmPassword = "Abcdefghij1234567890"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `AuthService`.
  2. Gọi `authService.register(...)` với bộ dữ liệu biên dưới và bộ dữ liệu biên trên.
  3. Kiểm tra đối tượng `User` trả về và sự tồn tại trong `DataStore`.
- **Kết quả mong đợi (Expected Result):** Cả 2 tài khoản được tạo thành công, trả về `User` có `id > 0`, `role = "USER"`, `active = true`, và được lưu trong `DataStore`.
- **Kết quả thực tế (Actual Result):** Cả 2 bộ dữ liệu biên (4/6 ký tự và 20/20 ký tự) đều tạo thành công `User` với `role = "USER"`, `active = true` và lưu vào `DataStore` (`AuthServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_05
- **Test Case ID:** `TC_JU_05`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng ký thất bại khi vi phạm biên độ dài, định dạng, trùng lặp hoặc sai `confirmPassword` — **BVA (Invalid Boundaries) & Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (Ràng buộc `username`, `email`, `password`, `confirmPassword` và không trùng lặp)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; `admin` (`admin@minishop.vn`) đã tồn tại.
- **Dữ liệu đầu vào (Test Data):**
  - `username` 3 ký tự (dưới biên 4): `("abc", "u1@fpt.edu.vn", "Abcde1", "Abcde1")`
  - `username` 21 ký tự (vượt biên 20): `("user_name_12345678901", "u2@fpt.edu.vn", "Abcde1", "Abcde1")`
  - `username` chứa ký tự đặc biệt: `("user@01", "u3@fpt.edu.vn", "Abcde1", "Abcde1")`
  - `username` trùng (không phân biệt hoa/thường): `("ADMIN", "u4@fpt.edu.vn", "Abcde1", "Abcde1")`
  - `email` sai định dạng: `("valid01", "sai-email", "Abcde1", "Abcde1")`
  - `email` trùng đã đăng ký: `("valid02", "admin@minishop.vn", "Abcde1", "Abcde1")`
  - `password` 5 ký tự (dưới biên 6): `("valid03", "u5@fpt.edu.vn", "Abcd1", "Abcd1")`
  - `password` 21 ký tự (vượt biên 20): `("valid04", "u6@fpt.edu.vn", "Abcdefghij12345678901", "Abcdefghij12345678901")`
  - `password` thiếu chữ hoa: `("valid05", "u7@fpt.edu.vn", "abcde1", "abcde1")`
  - `password` thiếu chữ số: `("valid06", "u8@fpt.edu.vn", "Abcdef", "Abcdef")`
  - `confirmPassword` không khớp: `("valid07", "u9@fpt.edu.vn", "Abcde1", "Abcde2")`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `AuthService`.
  2. Lần lượt gọi `authService.register(...)` với từng bộ dữ liệu không hợp lệ ở trên.
  3. Kiểm tra ngoại lệ ném ra.
- **Kết quả mong đợi (Expected Result):** Tất cả các trường hợp đều bị từ chối và ném `IllegalArgumentException`, không thêm user vào `DataStore`.
- **Kết quả thực tế (Actual Result):** Cả 11 trường hợp vi phạm biên/định dạng/trùng lặp đều ném `IllegalArgumentException` và không làm thay đổi số lượng user trong `DataStore` (`AuthServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_06
- **Test Case ID:** `TC_JU_06`
- **Tên Test Case & Kỹ thuật áp dụng:** Thêm mới sản phẩm thành công tại các giá trị biên hợp lệ (`name`, `price`, `quantity`) và tự chuẩn hóa viết hoa `code` — **BVA (Valid Boundaries) & EP**
- **Tham chiếu Business Rule:** `BR-PROD-02` (`code` không rỗng, không trùng, tự chuẩn hóa viết hoa; `name` 3–100 ký tự; `price` > 0 và <= 1.000.000.000; `quantity` 0–10.000; `category` không rỗng)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; các mã `SP005`, `SP006` chưa tồn tại.
- **Dữ liệu đầu vào (Test Data):**
  - Biên dưới: `code = "sp005"`, `name = "USB"` (3 ký tự), `price = 1.0`, `quantity = 0`, `category = "Phu kien"`
  - Biên trên: `code = "sp006"`, `name = "A".repeat(100)` (100 ký tự), `price = 1_000_000_000.0`, `quantity = 10_000`, `category = "Cao cap"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `ProductService`.
  2. Gọi `productService.create(...)` cho cả 2 bộ dữ liệu biên dưới và biên trên.
  3. Kiểm tra thuộc tính của `Product` trả về.
- **Kết quả mong đợi (Expected Result):** Thêm mới thành công cho cả 2 sản phẩm; `code` được tự động chuẩn hóa viết hoa thành `"SP005"` và `"SP006"`; `id > 0`; các giá trị `name`, `price`, `quantity`, `category` khớp đầu vào.
- **Kết quả thực tế (Actual Result):** Cả 2 bộ dữ liệu biên hợp lệ đều tạo mới thành công, tự chuẩn hóa viết hoa `"SP005"` và `"SP006"`, các trường khớp chính xác (`ProductServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_07
- **Test Case ID:** `TC_JU_07`
- **Tên Test Case & Kỹ thuật áp dụng:** Thêm mới sản phẩm thất bại khi vi phạm biên `name`, `price`, `quantity`, mã trùng hoặc trường bắt buộc rỗng — **BVA (Invalid Boundaries) & Negative Testing**
- **Tham chiếu Business Rule:** `BR-PROD-02` (Ràng buộc dữ liệu sản phẩm)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mã `SP001` đã tồn tại trong `products.csv`.
- **Dữ liệu đầu vào (Test Data):**
  - `code` rỗng: `("", "San pham A", 100000, 5, "Phu kien")`
  - `code` trùng (không phân biệt hoa/thường): `("sp001", "San pham trung", 100000, 5, "Phu kien")`
  - `name` 2 ký tự (dưới biên 3): `("SP011", "AB", 100000, 5, "Phu kien")`
  - `name` 101 ký tự (vượt biên 100): `("SP012", "A".repeat(101), 100000, 5, "Phu kien")`
  - `price = 0` (biên không hợp lệ): `("SP013", "San pham B", 0, 5, "Phu kien")`
  - `price = -1000`: `("SP014", "San pham C", -1000, 5, "Phu kien")`
  - `price = 1_000_000_001` (vượt biên 1 tỷ): `("SP015", "San pham D", 1_000_000_001, 5, "Phu kien")`
  - `quantity = -1` (dưới biên 0): `("SP016", "San pham E", 100000, -1, "Phu kien")`
  - `quantity = 10_001` (vượt biên 10.000): `("SP017", "San pham F", 100000, 10_001, "Phu kien")`
  - `category` rỗng: `("SP018", "San pham G", 100000, 5, "   ")`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `ProductService`.
  2. Lần lượt gọi `productService.create(...)` với từng bộ dữ liệu không hợp lệ.
  3. Kiểm tra ngoại lệ ném ra.
- **Kết quả mong đợi (Expected Result):** Tất cả các trường hợp đều ném `IllegalArgumentException`, danh sách sản phẩm giữ nguyên 4 sản phẩm ban đầu.
- **Kết quả thực tế (Actual Result):** Cả 11 bộ dữ liệu không hợp lệ (cùng case Mockito kiểm tra không gọi `addProduct` khi trùng mã) đều ném `IllegalArgumentException` đúng mong đợi (`ProductServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_08
- **Test Case ID:** `TC_JU_08`
- **Tên Test Case & Kỹ thuật áp dụng:** Cập nhật sản phẩm cho phép giữ nguyên mã của chính mình và từ chối trùng mã sản phẩm khác / ID không tồn tại — **EP & Negative Testing**
- **Tham chiếu Business Rule:** `BR-PROD-02` (`code` không được trùng với sản phẩm khác; khi cập nhật cho phép giữ nguyên mã của chính mình; chuẩn hóa viết hoa)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; có sản phẩm `ID = 1` (`SP001`) và `ID = 2` (`SP002`).
- **Dữ liệu đầu vào (Test Data):**
  - Case A (hợp lệ — giữ nguyên mã chính mình viết thường): `id = 1`, `code = "sp001"`, `name = "Ban phim Keychron K2 Pro"`, `price = 2100000`, `quantity = 20`, `category = "Phu kien"`
  - Case B (không hợp lệ — trùng mã SP khác): `id = 1`, `code = "SP002"`, `name = "Ban phim trung ma"`, `price = 2100000`, `quantity = 20`, `category = "Phu kien"`
  - Case C (không hợp lệ — ID không tồn tại): `id = 999`, `code = "SP999"`, `name = "San pham ao"`, `price = 100000`, `quantity = 1`, `category = "Phu kien"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `ProductService`.
  2. Gọi `productService.update(...)` cho Case A và kiểm tra dữ liệu trả về.
  3. Gọi `productService.update(...)` cho Case B và Case C, kiểm tra ngoại lệ.
- **Kết quả mong đợi (Expected Result):**
  - Case A: Cập nhật thành công, `id = 1`, `code = "SP001"`, tên/giá/số lượng được cập nhật đúng.
  - Case B và Case C: Đều ném `IllegalArgumentException`.
- **Kết quả thực tế (Actual Result):** Case A cập nhật thành công và chuẩn hóa `code = "SP001"`; Case B và Case C đều ném `IllegalArgumentException` (`ProductServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_09
- **Test Case ID:** `TC_JU_09`
- **Tên Test Case & Kỹ thuật áp dụng:** Tìm kiếm sản phẩm theo `code`, `name`, `category` (không phân biệt hoa/thường) và trả toàn bộ khi `keyword` rỗng — **EP**
- **Tham chiếu Business Rule:** `BR-PROD-03` (Tìm kiếm `search(keyword)` theo `code`, `name`, hoặc `category` không phân biệt hoa/thường; `keyword` rỗng trả về toàn bộ danh sách)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; tồn tại 4 sản phẩm mẫu (`SP001`–`SP004`).
- **Dữ liệu đầu vào (Test Data):**
  - Theo `code`: `keyword = "sp003"`
  - Theo `name`: `keyword = "LOGITECH"`
  - Theo `category`: `keyword = "phu kien"`
  - Từ khóa rỗng / `null`: `keyword = ""` và `keyword = null`
  - Không khớp: `keyword = "KHONGTONTAI"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `ProductService`.
  2. Gọi `productService.search(keyword)` lần lượt với từng phân vùng đầu vào.
  3. So sánh số lượng và mã sản phẩm trả về.
- **Kết quả mong đợi (Expected Result):**
  - `"sp003"` -> 1 kết quả (`SP003`)
  - `"LOGITECH"` -> 1 kết quả (`SP002`)
  - `"phu kien"` -> 2 kết quả (`SP001`, `SP002`)
  - `""` và `null` -> 4 kết quả (toàn bộ danh sách)
  - `"KHONGTONTAI"` -> danh sách rỗng (0 kết quả)
- **Kết quả thực tế (Actual Result):** Tất cả 6 phân vùng từ khóa trả về đúng số lượng và đúng danh sách mã sản phẩm mong đợi (`ProductServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_10
- **Test Case ID:** `TC_JU_10`
- **Tên Test Case & Kỹ thuật áp dụng:** Xóa sản phẩm với ID tồn tại trả về `true` và ID không tồn tại trả về `false` — **EP & Negative Testing**
- **Tham chiếu Business Rule:** `BR-PROD-03` (Xóa `delete(id)` trả về `true` nếu tìm thấy và xóa thành công; `false` nếu ID không tồn tại)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; tồn tại sản phẩm `ID = 4`, không tồn tại `ID = 999`.
- **Dữ liệu đầu vào (Test Data):** `id = 4` (tồn tại) và `id = 999` (không tồn tại)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `ProductService`.
  2. Gọi `productService.delete(4)` và kiểm tra kết quả trả về cùng `findById(4)`.
  3. Gọi `productService.delete(999)` và kiểm tra kết quả trả về.
- **Kết quả mong đợi (Expected Result):** `delete(4)` trả về `true`, `findById(4)` rỗng, tổng số sản phẩm còn 3; `delete(999)` trả về `false`.
- **Kết quả thực tế (Actual Result):** `delete(4)` trả `true` và xóa bản ghi (còn 3 sản phẩm), `delete(999)` trả `false`; xác minh Mockito `deleteProductById` cũng đạt yêu cầu (`ProductServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_11
- **Test Case ID:** `TC_JU_11`
- **Tên Test Case & Kỹ thuật áp dụng:** Tính giá thất bại khi `unitPrice <= 0` hoặc `quantity <= 0` — **BVA (Invalid Boundaries) & Negative Testing**
- **Tham chiếu Business Rule:** `BR-DISC-01` (`unitPrice` phải `> 0`; `quantity` phải `> 0`)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):**
  - `(unitPrice = 0, quantity = 1, couponCode = null)`
  - `(unitPrice = -50000, quantity = 2, couponCode = "")`
  - `(unitPrice = 100000, quantity = 0, couponCode = null)`
  - `(unitPrice = 100000, quantity = -1, couponCode = "")`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Gọi `discountService.calculateFinalPrice(unitPrice, quantity, couponCode)` cho từng bộ dữ liệu.
  3. Kiểm tra ngoại lệ ném ra.
- **Kết quả mong đợi (Expected Result):** Tất cả 4 trường hợp đều ném `IllegalArgumentException`.
- **Kết quả thực tế (Actual Result):** Cả 4 trường hợp biên không hợp lệ đều ném `IllegalArgumentException` đúng mong đợi (`DiscountServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_12
- **Test Case ID:** `TC_JU_12`
- **Tên Test Case & Kỹ thuật áp dụng:** Tính Bulk Discount tại các giá trị biên số lượng `1, 4, 5, 9, 10` khi không áp mã giảm giá — **BVA & EP**
- **Tham chiếu Business Rule:** `BR-DISC-01`, `BR-DISC-02` (`1–4`: 0%, `5–9`: 5%, `>= 10`: 10%), `BR-DISC-03` (Không nhập mã `null`/rỗng: không giảm thêm)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):** `unitPrice = 100.000`, `couponCode = ""` (và `null`):
  - `quantity = 1` (biên dưới 0%)
  - `quantity = 4` (biên trên 0%)
  - `quantity = 5` (biên dưới 5%)
  - `quantity = 9` (biên trên 5%)
  - `quantity = 10` (biên dưới 10%)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Lần lượt gọi `calculateFinalPrice(100_000, quantity, "")` với `quantity ∈ {1, 4, 5, 9, 10}` (và kiểm tra tương tự với `couponCode = null`).
  3. So sánh giá trị trả về với công thức chuẩn.
- **Kết quả mong đợi (Expected Result):**
  - `quantity = 1` -> `100.000`
  - `quantity = 4` -> `400.000`
  - `quantity = 5` -> `500.000 × 0.95 = 475.000`
  - `quantity = 9` -> `900.000 × 0.95 = 855.000`
  - `quantity = 10` -> `1.000.000 × 0.90 = 900.000`
- **Kết quả thực tế (Actual Result):** Cả 5 mốc biên số lượng (`1, 4, 5, 9, 10`) đều trả về chính xác `100.000`, `400.000`, `475.000`, `855.000`, `900.000` (`DiscountServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_13
- **Test Case ID:** `TC_JU_13`
- **Tên Test Case & Kỹ thuật áp dụng:** Áp mã `SALE10` khi `afterBulk >= 500.000` (tại biên 500.000, trong ngưỡng và chạm trần tối đa 100.000đ) — **BVA & EP**
- **Tham chiếu Business Rule:** `BR-DISC-02`, `BR-DISC-03` (Mã `SALE10`: nếu `afterBulk >= 500.000` giảm thêm 10% tối đa 100.000đ)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):**
  - Biên dưới đủ điều kiện (`afterBulk = 500.000`): `unitPrice = 250.000`, `quantity = 2`, `couponCode = "SALE10"`
  - Biên chạm trần giảm 100.000đ (`afterBulk = 1.000.000`): `unitPrice = 500.000`, `quantity = 2`, `couponCode = "SALE10"`
  - Vượt trần tối đa 100.000đ (`afterBulk = 1.800.000`): `unitPrice = 200.000`, `quantity = 10`, `couponCode = "SALE10"` (`subtotal = 2.000.000`, giảm bulk 10% -> `afterBulk = 1.800.000`)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Gọi `calculateFinalPrice(...)` cho từng bộ dữ liệu trên.
  3. Đối chiếu kết quả trả về.
- **Kết quả mong đợi (Expected Result):**
  - `250.000 × 2` + `SALE10`: `500.000 - 50.000 = 450.000`
  - `500.000 × 2` + `SALE10`: `1.000.000 - 100.000 = 900.000`
  - `200.000 × 10` + `SALE10`: `1.800.000 - 100.000 = 1.700.000` (bị chặn trần tối đa `100.000đ`)
- **Kết quả thực tế (Actual Result):** Trả về chính xác `450.000`, `900.000` và `1.700.000` (`DiscountServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_14
- **Test Case ID:** `TC_JU_14`
- **Tên Test Case & Kỹ thuật áp dụng:** Áp mã `VIP50K` tại biên `afterBulk = 500.000` và cận biên dưới `afterBulk = 499.000` — **BVA & EP**
- **Tham chiếu Business Rule:** `BR-DISC-02`, `BR-DISC-03` (Mã `VIP50K`: nếu `afterBulk >= 500.000` giảm thẳng 50.000đ; nếu `afterBulk < 500.000` không giảm thêm)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):**
  - Tại biên đủ điều kiện: `unitPrice = 250.000`, `quantity = 2`, `couponCode = "VIP50K"` (`afterBulk = 500.000`)
  - Cận biên dưới không đủ điều kiện: `unitPrice = 499.000`, `quantity = 1`, `couponCode = "VIP50K"` (`afterBulk = 499.000`)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Gọi `calculateFinalPrice(...)` với cả 2 bộ dữ liệu.
  3. Kiểm tra số tiền cuối cùng.
- **Kết quả mong đợi (Expected Result):**
  - Case `afterBulk = 500.000`: giảm `50.000` -> trả về `450.000`.
  - Case `afterBulk = 499.000`: không giảm thêm -> trả về `499.000`.
- **Kết quả thực tế (Actual Result):** Trả về chính xác `450.000` và `499.000` (`DiscountServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

#### TC_JU_15
- **Test Case ID:** `TC_JU_15`
- **Tên Test Case & Kỹ thuật áp dụng:** Áp mã `SALE10` và `VIP50K` tại biên chuyển tiếp khi `subtotal >= 500.000` nhưng `afterBulk < 500.000` — **BVA (Cross-Rule Boundary)**
- **Tham chiếu Business Rule:** `BR-DISC-02`, `BR-DISC-03` (Áp mã giảm giá tính và xét điều kiện trên số tiền **sau khi đã giảm theo số lượng `afterBulk`**; nếu `afterBulk < 500.000` thì không được giảm thêm)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):**
  - Case A (`SALE10`): `unitPrice = 100.000`, `quantity = 5`, `couponCode = "SALE10"` (`subtotal = 500.000`, bulk 5% -> `afterBulk = 475.000 < 500.000`)
  - Case B (`VIP50K`): `unitPrice = 50.000`, `quantity = 10`, `couponCode = "VIP50K"` (`subtotal = 500.000`, bulk 10% -> `afterBulk = 450.000 < 500.000`)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Gọi `calculateFinalPrice(100_000, 5, "SALE10")`.
  3. Gọi `calculateFinalPrice(50_000, 10, "VIP50K")`.
  4. So sánh kết quả với quy tắc `BR-DISC-03`.
- **Kết quả mong đợi (Expected Result):** Vì `afterBulk` lần lượt là `475.000` và `450.000` (đều `< 500.000`), không được áp thêm giảm giá coupon -> trả về chính xác `475.000` (Case A) và `450.000` (Case B).
- **Kết quả thực tế (Actual Result):** **AssertionFailedError trên cả 2 case:**
  - Case A (`100.000 × 5`, `SALE10`): Expected `<475000.0>` nhưng Actual `<427500.0>` (hệ thống áp sai thêm giảm 10% của `475.000` = `47.500đ`).
  - Case B (`50.000 × 10`, `VIP50K`): Expected `<450000.0>` nhưng Actual `<400000.0>` (hệ thống áp sai thêm giảm `50.000đ`).
  - **Ghi chú Defect/Bug của hệ thống (DEV):** Trong `src/main/java/com/demo/service/DiscountService.java` (dòng 36 và dòng 40), mã nguồn DEV đang kiểm tra `if (subtotal >= MIN_ORDER_FOR_COUPON)` thay vì `if (afterBulk >= MIN_ORDER_FOR_COUPON)`, vi phạm đặc tả `BR-DISC-03` trong `BUSINESS_RULES.md`. Giữ nguyên code DEV theo quy định.
- **Trạng thái (Status):** `FAIL` *(Defect/Bug của hệ thống)*

#### TC_JU_16
- **Test Case ID:** `TC_JU_16`
- **Tên Test Case & Kỹ thuật áp dụng:** Áp mã giảm giá không hợp lệ ném `IllegalArgumentException` — **Negative Testing**
- **Tham chiếu Business Rule:** `BR-DISC-03` (Mã khác: ném `IllegalArgumentException("Ma giam gia khong hop le: ...")`)
- **Điều kiện tiên quyết (Pre-conditions):** Khởi tạo `DiscountService`.
- **Dữ liệu đầu vào (Test Data):** `unitPrice = 300.000`, `quantity = 2`, `couponCode = "GIAM99"`
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo `DiscountService`.
  2. Gọi `calculateFinalPrice(300_000, 2, "GIAM99")`.
  3. Kiểm tra loại ngoại lệ và nội dung thông báo lỗi.
- **Kết quả mong đợi (Expected Result):** Ném `IllegalArgumentException` có message chứa `"Ma giam gia khong hop le: GIAM99"`.
- **Kết quả thực tế (Actual Result):** Cả 3 mã không hợp lệ (`GIAM99`, `FREE100`, `INVALID`) đều ném `IllegalArgumentException` đúng thông điệp yêu cầu (`DiscountServiceTest`: PASS).
- **Trạng thái (Status):** `PASS`

---

## PHẦN 2: TESTNG — SERVLET TEST & GROUP `smoke` (`TC_TN_01` – `TC_TN_10`)

*Phạm vi: `com.demo.servlet.LoginServlet`, `com.demo.servlet.RegisterServlet`, `com.demo.servlet.ProductServlet` (sử dụng Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và cấu hình chạy nhóm trong `testng.xml`).*

### Bảng tóm tắt Phần 2 (TestNG)

| Test Case ID | Class / Method đích | TestNG Groups | Tên Test Case | Kỹ thuật | Tham chiếu BR | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_TN_01` | `LoginServlet.doPost` | `smoke`, `regression` | Đăng nhập hợp lệ lưu `currentUser` vào session và chuyển hướng `/products` | EP | `BR-AUTH-01` | Pending |
| `TC_TN_02` | `LoginServlet.doPost` | `regression` | Đăng nhập thất bại (tài khoản bị khóa / sai mật khẩu) forward về `login.jsp` kèm lỗi | Negative | `BR-AUTH-01` | Pending |
| `TC_TN_03` | `RegisterServlet.doPost` | `smoke`, `regression` | Đăng ký hợp lệ tạo user mới và chuyển hướng `/login?registered=true` | EP | `BR-AUTH-02` | Pending |
| `TC_TN_04` | `RegisterServlet.doPost` | `regression` | Đăng ký thất bại khi `confirmPassword` không khớp / dữ liệu sai, forward về `register.jsp` | Negative | `BR-AUTH-02` | Pending |
| `TC_TN_05` | `ProductServlet.doGet` | `smoke`, `regression` | Truy cập `GET /products` khi đã đăng nhập trả danh sách sản phẩm và forward `products.jsp` | EP | `BR-PROD-01`, `BR-PROD-03` | Pending |
| `TC_TN_06` | `ProductServlet.doGet` | `regression` | Truy cập `GET /products` khi chưa đăng nhập chuyển hướng về `/login` | Negative | `BR-PROD-01` | Pending |
| `TC_TN_07` | `ProductServlet.doPost` | `regression` | Gửi `POST /products` khi chưa đăng nhập phải bị chặn và chuyển hướng về `/login` | Negative | `BR-PROD-01` | Pending |
| `TC_TN_08` | `ProductServlet.doPost` | `smoke`, `regression` | Thêm sản phẩm mới hợp lệ qua `POST /products` khi đã đăng nhập | EP / BVA | `BR-PROD-01`, `BR-PROD-02` | Pending |
| `TC_TN_09` | `ProductServlet.doPost` | `regression` | Thêm sản phẩm thất bại khi `price`/`quantity` sai định dạng số hoặc vượt biên | BVA / Negative | `BR-PROD-02` | Pending |
| `TC_TN_10` | `ProductServlet.doGet` | `regression` | Xóa sản phẩm (`action=delete`) khi đã đăng nhập: ID tồn tại báo `success`, ID không tồn tại báo `error` | EP / Negative | `BR-PROD-01`, `BR-PROD-03` | Pending |

---

### Chi tiết từng Test Case — Phần 2 (TestNG)

#### TC_TN_01
- **Test Case ID:** `TC_TN_01`
- **TestNG Groups:** `{"smoke", "regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `LoginServlet.doPost` đăng nhập hợp lệ lưu `currentUser` vào session và chuyển hướng `/products` — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Đăng nhập thành công: lưu `currentUser` vào `HttpSession` và chuyển hướng sang `/products`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`; `req.getContextPath()` trả về `""`.
- **Dữ liệu đầu vào (Test Data):** `username = "admin"`, `password = "Admin@123"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock `req.getParameter("username")` = `"admin"`, `req.getParameter("password")` = `"Admin@123"`, `req.getSession(true)` trả về mock `session`.
  2. Gọi `loginServlet.doPost(req, resp)`.
  3. Xác minh tương tác trên `session` và `resp`.
- **Kết quả mong đợi (Expected Result):** `session.setAttribute("currentUser", user)` được gọi với `user.getUsername() == "admin"` và `resp.sendRedirect("/products")` được gọi đúng 1 lần.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_02
- **Test Case ID:** `TC_TN_02`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `LoginServlet.doPost` đăng nhập thất bại (tài khoản bị khóa hoặc sai mật khẩu) forward về `login.jsp` kèm lỗi — **Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Tài khoản bị khóa `lockeduser` không được đăng nhập; mật khẩu phải khớp chính xác)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `HttpServletRequest`, `HttpServletResponse`, `RequestDispatcher` cho `/WEB-INF/views/login.jsp`.
- **Dữ liệu đầu vào (Test Data):**
  - Case A: `username = "lockeduser"`, `password = "Lock@123"`
  - Case B: `username = "admin"`, `password = "wrongpass"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock request parameters tương ứng cho từng case và mock `getRequestDispatcher("/WEB-INF/views/login.jsp")`.
  2. Gọi `loginServlet.doPost(req, resp)`.
  3. Xác minh thuộc tính request, không gọi `sendRedirect`, có gọi `dispatcher.forward(req, resp)`.
- **Kết quả mong đợi (Expected Result):** Không lưu `currentUser` vào session, không gọi `resp.sendRedirect(...)`, thiết lập attribute `"error"` khác rỗng và forward tới `/WEB-INF/views/login.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_03
- **Test Case ID:** `TC_TN_03`
- **TestNG Groups:** `{"smoke", "regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `RegisterServlet.doPost` đăng ký hợp lệ tạo user mới và chuyển hướng `/login?registered=true` — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (Đăng ký thành công: tạo user mới với `role = USER`, `active = true`, chuyển hướng sang `/login?registered=true`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `HttpServletRequest`, `HttpServletResponse`; `req.getContextPath()` = `""`.
- **Dữ liệu đầu vào (Test Data):** `username = "testng_user"`, `email = "testng_user@fpt.edu.vn"`, `password = "Test@123"`, `confirmPassword = "Test@123"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock các tham số form đăng ký trên `req`.
  2. Gọi `registerServlet.doPost(req, resp)`.
  3. Xác minh chuyển hướng trên `resp` và user mới trong `DataStore`.
- **Kết quả mong đợi (Expected Result):** `resp.sendRedirect("/login?registered=true")` được gọi; `DataStore` có thêm user `testng_user` với `role = "USER"` và `active = true`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_04
- **Test Case ID:** `TC_TN_04`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `RegisterServlet.doPost` đăng ký thất bại khi `confirmPassword` không khớp hoặc dữ liệu sai, forward về `register.jsp` — **Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (`confirmPassword` phải khớp với `password`; các ràng buộc validate đầu vào)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `HttpServletRequest`, `HttpServletResponse`, `RequestDispatcher` cho `/WEB-INF/views/register.jsp`.
- **Dữ liệu đầu vào (Test Data):** `username = "testng_fail"`, `email = "testng_fail@fpt.edu.vn"`, `password = "Test@123"`, `confirmPassword = "Khac@123"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock tham số form trên `req`.
  2. Gọi `registerServlet.doPost(req, resp)`.
  3. Xác minh attribute `"error"` và hành vi forward.
- **Kết quả mong đợi (Expected Result):** Không gọi `sendRedirect`, thiết lập attribute `"error"`, giữ lại `"username"` và `"email"`, forward tới `/WEB-INF/views/register.jsp`; không tạo user mới trong `DataStore`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_05
- **Test Case ID:** `TC_TN_05`
- **TestNG Groups:** `{"smoke", "regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doGet` truy cập hợp lệ khi đã đăng nhập trả danh sách sản phẩm và forward `products.jsp` — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-PROD-01` (Đã đăng nhập `currentUser != null`), `BR-PROD-03` (Tìm kiếm rỗng trả về toàn bộ danh sách)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `session` có attribute `"currentUser"` là user `admin`; mock `RequestDispatcher` cho `/WEB-INF/views/products.jsp`.
- **Dữ liệu đầu vào (Test Data):** `GET /products` với `action = null`, `keyword = null`, `session.getAttribute("currentUser") = User("admin")`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock session đã đăng nhập và request `GET /products`.
  2. Gọi `productServlet.doGet(req, resp)`.
  3. Xác minh attribute `"products"` và forward.
- **Kết quả mong đợi (Expected Result):** Không redirect về `/login`; thiết lập attribute `"products"` chứa đủ 4 sản phẩm mẫu và gọi `dispatcher.forward(req, resp)` tới `/WEB-INF/views/products.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_06
- **Test Case ID:** `TC_TN_06`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doGet` chặn truy cập khi chưa đăng nhập và chuyển hướng về `/login` — **Negative Testing (Authorization)**
- **Tham chiếu Business Rule:** `BR-PROD-01` (Mọi thao tác trên `/products` (`GET`, `POST`) yêu cầu đã đăng nhập `session.getAttribute("currentUser") != null`; nếu chưa đăng nhập, chuyển hướng về `/login`)
- **Điều kiện tiên quyết (Pre-conditions):** Mock `HttpServletRequest`, `HttpServletResponse`; `req.getContextPath()` = `""`; chưa có session (`req.getSession(false)` trả về `null`) hoặc session không có `"currentUser"`.
- **Dữ liệu đầu vào (Test Data):** `GET /products` với `session = null`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập `req.getSession(false)` trả về `null`.
  2. Gọi `productServlet.doGet(req, resp)`.
  3. Xác minh phản hồi chuyển hướng.
- **Kết quả mong đợi (Expected Result):** Gọi `resp.sendRedirect("/login")` và không gọi `getRequestDispatcher("/WEB-INF/views/products.jsp")`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_07
- **Test Case ID:** `TC_TN_07`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doPost` chặn thao tác thêm/cập nhật khi chưa đăng nhập và chuyển hướng về `/login` — **Negative Testing (Authorization)**
- **Tham chiếu Business Rule:** `BR-PROD-01` (Mọi thao tác trên `/products` (**`GET`, `POST`**) yêu cầu người dùng đã đăng nhập `session.getAttribute("currentUser") != null`. Nếu chưa đăng nhập, chuyển hướng về `/login`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `HttpServletRequest`, `HttpServletResponse`; `req.getSession(false)` trả về `null` (chưa đăng nhập).
- **Dữ liệu đầu vào (Test Data):** `POST /products` với `session = null`, `id = ""`, `code = "SP099"`, `name = "Unauthorized Product"`, `price = "500000"`, `quantity = "5"`, `category = "Test"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock `req.getSession(false)` trả về `null` và các tham số sản phẩm hợp lệ trên request.
  2. Gọi `productServlet.doPost(req, resp)`.
  3. Xác minh `resp.sendRedirect("/login")` và kiểm tra `DataStore` không bị thêm sản phẩm `SP099`.
- **Kết quả mong đợi (Expected Result):** Chặn thao tác `POST` trái phép, gọi `resp.sendRedirect("/login")`, không thêm `SP099` vào `DataStore` và không forward tới `/WEB-INF/views/products.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_08
- **Test Case ID:** `TC_TN_08`
- **TestNG Groups:** `{"smoke", "regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doPost` thêm sản phẩm mới hợp lệ khi đã đăng nhập — **EP (Valid) & BVA**
- **Tham chiếu Business Rule:** `BR-PROD-01`, `BR-PROD-02` (Thêm mới sản phẩm hợp lệ, tự chuẩn hóa viết hoa `code`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `session` có `"currentUser"`; mock `RequestDispatcher` cho `/WEB-INF/views/products.jsp`.
- **Dữ liệu đầu vào (Test Data):** `id = ""`, `code = "sp005"`, `name = "Webcam Logitech C920"`, `price = "1500000"`, `quantity = "0"` (biên dưới hợp lệ), `category = "Phu kien"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock session đã đăng nhập và tham số sản phẩm mới.
  2. Gọi `productServlet.doPost(req, resp)`.
  3. Xác minh attribute `"success"`, forward tới `products.jsp` và sản phẩm `SP005` đã được lưu trong `DataStore`.
- **Kết quả mong đợi (Expected Result):** Sản phẩm mới với mã `"SP005"` được thêm vào `DataStore` (tổng 5 sản phẩm), thiết lập attribute `"success"`, forward tới `/WEB-INF/views/products.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_09
- **Test Case ID:** `TC_TN_09`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doPost` báo lỗi khi `price`/`quantity` sai định dạng số hoặc vượt biên — **BVA (Invalid) & Negative Testing**
- **Tham chiếu Business Rule:** `BR-PROD-02` (`price` > 0 và <= 1 tỷ; `quantity` 0..10.000)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `session` có `"currentUser"`; mock `RequestDispatcher` cho `/WEB-INF/views/products.jsp`.
- **Dữ liệu đầu vào (Test Data):**
  - Case A (sai định dạng số): `code = "SP008"`, `name = "San pham test"`, `price = "khong_phai_so"`, `quantity = "5"`, `category = "Phu kien"`
  - Case B (vượt biên giá): `code = "SP009"`, `name = "San pham test 2"`, `price = "1000000001"`, `quantity = "5"`, `category = "Phu kien"`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock session đã đăng nhập và tham số không hợp lệ cho từng case.
  2. Gọi `productServlet.doPost(req, resp)`.
  3. Xác minh attribute `"error"` và forward về `products.jsp`.
- **Kết quả mong đợi (Expected Result):** Không thêm sản phẩm vào `DataStore` (giữ nguyên 4 sản phẩm), thiết lập attribute `"error"`, forward tới `/WEB-INF/views/products.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_TN_10
- **Test Case ID:** `TC_TN_10`
- **TestNG Groups:** `{"regression"}`
- **Tên Test Case & Kỹ thuật áp dụng:** `ProductServlet.doGet` xử lý xóa sản phẩm (`action=delete`): ID tồn tại báo `success`, ID không tồn tại báo `error` — **EP & Negative Testing**
- **Tham chiếu Business Rule:** `BR-PROD-01`, `BR-PROD-03` (`delete(id)` trả về `true` nếu tìm thấy và xóa thành công; `false` nếu ID không tồn tại)
- **Điều kiện tiên quyết (Pre-conditions):** Đã gọi `DataStore.getInstance().reset()`; mock `session` có `"currentUser"`; tồn tại `ID = 4`, không tồn tại `ID = 999`.
- **Dữ liệu đầu vào (Test Data):**
  - Case A: `GET /products?action=delete&id=4`
  - Case B: `GET /products?action=delete&id=999`
- **Các bước thực hiện (Test Steps):**
  1. Thiết lập mock session đã đăng nhập, `action = "delete"`, `id = "4"` -> gọi `productServlet.doGet(req, resp)`.
  2. Thiết lập mock `action = "delete"`, `id = "999"` -> gọi `productServlet.doGet(req, resp)`.
  3. Xác minh attribute `"success"` / `"error"` và danh sách sản phẩm trong `DataStore`.
- **Kết quả mong đợi (Expected Result):**
  - Case A: Xóa thành công `ID = 4` (còn 3 sản phẩm), set attribute `"success"`, forward `products.jsp`.
  - Case B: Không xóa bản ghi nào, set attribute `"error"`, forward `products.jsp`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

---

## PHẦN 3: SELENIUM WEBDRIVER — E2E UI AUTOMATION TEST (`TC_SL_01` – `TC_SL_10`)

*Phạm vi: Kiểm thử đầu-cuối (E2E) theo mô hình Page Object Model (`LoginPage`, `RegisterPage`, `ProductsPage`) trên ứng dụng web chạy tại `http://localhost:8080`.*

### Bảng tóm tắt Phần 3 (Selenium E2E)

| Test Case ID | Luồng / Page Object | Tên Test Case | Kỹ thuật | Tham chiếu BR | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_SL_01` | Đăng ký (`RegisterPage` -> `LoginPage`) | Đăng ký tài khoản mới hợp lệ trên UI và chuyển hướng `/login?registered=true` | EP | `BR-AUTH-02` | Pending |
| `TC_SL_02` | Đăng ký (`RegisterPage`) | Đăng ký thất bại trên UI khi mật khẩu vi phạm quy tắc (thiếu chữ hoa/số) hoặc xác nhận không khớp | BVA / Negative | `BR-AUTH-02` | Pending |
| `TC_SL_03` | Đăng nhập (`LoginPage` -> `ProductsPage`) | Đăng nhập thành công trên UI với tài khoản `admin` và hiển thị trang `/products` | EP | `BR-AUTH-01` | Pending |
| `TC_SL_04` | Đăng nhập (`LoginPage`) | Đăng nhập thất bại trên UI với tài khoản bị khóa `lockeduser` | Negative | `BR-AUTH-01` | Pending |
| `TC_SL_05` | Phân quyền (`ProductsPage` -> `LoginPage`) | Truy cập trực tiếp `/products` khi chưa đăng nhập bị chuyển hướng về `/login` | Negative | `BR-PROD-01` | Pending |
| `TC_SL_06` | CRUD Sản phẩm (`ProductsPage`) | Thêm mới sản phẩm hợp lệ trên UI và kiểm tra chuẩn hóa viết hoa mã sản phẩm | EP | `BR-PROD-02` | Pending |
| `TC_SL_07` | CRUD Sản phẩm (`ProductsPage`) | Thêm mới sản phẩm thất bại trên UI khi trùng mã sản phẩm hoặc dữ liệu sai biên | BVA / Negative | `BR-PROD-02` | Pending |
| `TC_SL_08` | CRUD Sản phẩm (`ProductsPage`) | Cập nhật sản phẩm hiện có trên UI và giữ nguyên mã của chính mình (`SP001`) | EP | `BR-PROD-02` | Pending |
| `TC_SL_09` | Tìm kiếm (`ProductsPage`) | Tìm kiếm sản phẩm trên UI không phân biệt hoa/thường và khi để trống từ khóa | EP | `BR-PROD-03` | Pending |
| `TC_SL_10` | CRUD Sản phẩm (`ProductsPage`) | Xóa sản phẩm trên UI và kiểm tra sản phẩm biến mất khỏi bảng danh sách | EP | `BR-PROD-03` | Pending |

---

### Chi tiết từng Test Case — Phần 3 (Selenium E2E)

#### TC_SL_01
- **Test Case ID:** `TC_SL_01`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng ký tài khoản mới hợp lệ trên UI và chuyển hướng sang `/login?registered=true` — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (Đăng ký thành công tạo user `role = USER`, `active = true`, chuyển hướng `/login?registered=true`)
- **Điều kiện tiên quyết (Pre-conditions):** Ứng dụng `AppServer` đang chạy tại `http://localhost:8080`; tài khoản đăng ký mới chưa tồn tại trong hệ thống.
- **Dữ liệu đầu vào (Test Data):** `username = "e2e_user01"` *(có thể gắn hậu tố duy nhất khi chạy lặp)*, `email = "e2e_user01@fpt.edu.vn"`, `password = "Test@123"`, `confirmPassword = "Test@123"`
- **Các bước thực hiện (Test Steps):**
  1. Mở trình duyệt và điều hướng tới `http://localhost:8080/register`.
  2. Nhập `username`, `email`, `password`, `confirmPassword` vào các ô `#username`, `#email`, `#password`, `#confirmPassword`.
  3. Bấm nút `#btn-register`.
  4. Chờ chuyển trang và kiểm tra URL hiện tại cùng phần tử `#success-msg`.
- **Kết quả mong đợi (Expected Result):** Trình duyệt chuyển hướng đến URL kết thúc bằng `/login?registered=true` và hiển thị thông báo đăng ký thành công tại `#success-msg`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_02
- **Test Case ID:** `TC_SL_02`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng ký thất bại trên UI khi mật khẩu vi phạm quy tắc (thiếu chữ hoa và chữ số) — **BVA & Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-02` (`password` từ 6–20 ký tự, bắt buộc có ít nhất 1 chữ hoa và ít nhất 1 chữ số)
- **Điều kiện tiên quyết (Pre-conditions):** Ứng dụng `AppServer` đang chạy tại `http://localhost:8080`.
- **Dữ liệu đầu vào (Test Data):** `username = "e2e_user02"`, `email = "e2e_user02@fpt.edu.vn"`, `password = "abcdef"` (đủ biên 6 ký tự nhưng thiếu chữ hoa và chữ số), `confirmPassword = "abcdef"`
- **Các bước thực hiện (Test Steps):**
  1. Mở `http://localhost:8080/register`.
  2. Điền đầy đủ các trường `#username`, `#email`, `#password`, `#confirmPassword`.
  3. Bấm nút `#btn-register`.
  4. Kiểm tra URL và thông báo lỗi `#error-msg`.
- **Kết quả mong đợi (Expected Result):** Giữ nguyên tại trang `/register`, hiển thị thông báo lỗi hợp lệ tại `#error-msg`, không chuyển hướng sang `/login`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_03
- **Test Case ID:** `TC_SL_03`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng nhập thành công trên UI với tài khoản `admin` và hiển thị trang `/products` — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Đăng nhập thành công lưu `currentUser` vào `HttpSession` và chuyển hướng sang `/products`)
- **Điều kiện tiên quyết (Pre-conditions):** Ứng dụng `AppServer` đang chạy tại `http://localhost:8080`; tài khoản `admin` / `Admin@123` đang hoạt động (`active = true`).
- **Dữ liệu đầu vào (Test Data):** `username = "admin"`, `password = "Admin@123"`
- **Các bước thực hiện (Test Steps):**
  1. Mở `http://localhost:8080/login`.
  2. Nhập `"admin"` vào `#username` và `"Admin@123"` vào `#password`.
  3. Bấm nút `#btn-login`.
  4. Kiểm tra URL, lời chào `#welcome-user` và bảng `#product-table`.
- **Kết quả mong đợi (Expected Result):** Trình duyệt chuyển hướng sang `/products`, phần tử `#welcome-user` hiển thị chứa `"admin"`, bảng `#product-table` hiển thị danh sách sản phẩm.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_04
- **Test Case ID:** `TC_SL_04`
- **Tên Test Case & Kỹ thuật áp dụng:** Đăng nhập thất bại trên UI với tài khoản bị khóa `lockeduser` — **Negative Testing**
- **Tham chiếu Business Rule:** `BR-AUTH-01` (Tài khoản phải ở trạng thái `active == true`; tài khoản bị khóa `lockeduser` không được đăng nhập)
- **Điều kiện tiên quyết (Pre-conditions):** Ứng dụng `AppServer` đang chạy tại `http://localhost:8080`; tài khoản `lockeduser` có `active = false`.
- **Dữ liệu đầu vào (Test Data):** `username = "lockeduser"`, `password = "Lock@123"`
- **Các bước thực hiện (Test Steps):**
  1. Mở `http://localhost:8080/login`.
  2. Nhập `"lockeduser"` vào `#username` và `"Lock@123"` vào `#password`.
  3. Bấm nút `#btn-login`.
  4. Kiểm tra URL và thông báo lỗi `#error-msg`.
- **Kết quả mong đợi (Expected Result):** Không chuyển sang `/products`, giữ nguyên tại `/login`, hiển thị thông báo lỗi tài khoản bị khóa tại `#error-msg`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_05
- **Test Case ID:** `TC_SL_05`
- **Tên Test Case & Kỹ thuật áp dụng:** Truy cập trực tiếp `/products` khi chưa đăng nhập bị chuyển hướng về `/login` — **Negative Testing (Authorization)**
- **Tham chiếu Business Rule:** `BR-PROD-01` (Mọi thao tác trên `/products` yêu cầu đã đăng nhập; chưa đăng nhập chuyển hướng về `/login`)
- **Điều kiện tiên quyết (Pre-conditions):** Ứng dụng `AppServer` đang chạy tại `http://localhost:8080`; phiên trình duyệt mới chưa đăng nhập (không có session).
- **Dữ liệu đầu vào (Test Data):** URL truy cập trực tiếp `http://localhost:8080/products` (không có cookie đăng nhập)
- **Các bước thực hiện (Test Steps):**
  1. Khởi tạo phiên trình duyệt sạch (chưa đăng nhập).
  2. Điều hướng trực tiếp đến `http://localhost:8080/products`.
  3. Kiểm tra URL sau chuyển hướng và sự hiển thị của form `#login-form`.
- **Kết quả mong đợi (Expected Result):** Hệ thống tự động chuyển hướng sang `/login` và hiển thị form đăng nhập `#login-form`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_06
- **Test Case ID:** `TC_SL_06`
- **Tên Test Case & Kỹ thuật áp dụng:** Thêm mới sản phẩm hợp lệ trên UI (`/products`) và tự động chuẩn hóa viết hoa mã sản phẩm — **EP (Valid)**
- **Tham chiếu Business Rule:** `BR-PROD-02` (Thêm mới sản phẩm hợp lệ; hệ thống tự chuẩn hóa viết hoa `code`)
- **Điều kiện tiên quyết (Pre-conditions):** Đã đăng nhập thành công bằng `admin` / `Admin@123` và đang ở trang `/products`; mã `SP010` chưa tồn tại.
- **Dữ liệu đầu vào (Test Data):** `code = "sp010"`, `name = "Loa Bluetooth JBL Flip 6"`, `price = "2500000"`, `quantity = "12"`, `category = "Am thanh"`
- **Các bước thực hiện (Test Steps):**
  1. Tại `/products`, nhập dữ liệu vào các ô `#product-code`, `#product-name`, `#product-price`, `#product-quantity`, `#product-category`.
  2. Bấm nút `#btn-save`.
  3. Kiểm tra thông báo `#success-msg` và dòng dữ liệu mới trong `#product-table`.
- **Kết quả mong đợi (Expected Result):** Hiển thị thông báo thành công tại `#success-msg`; bảng `#product-table` xuất hiện sản phẩm mới với mã viết hoa `"SP010"`, tên `"Loa Bluetooth JBL Flip 6"`, số lượng `12`, danh mục `"Am thanh"`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_07
- **Test Case ID:** `TC_SL_07`
- **Tên Test Case & Kỹ thuật áp dụng:** Thêm mới sản phẩm thất bại trên UI khi nhập trùng mã sản phẩm đã tồn tại (`SP001`) — **Negative Testing / BVA**
- **Tham chiếu Business Rule:** `BR-PROD-02` (`code` không được trùng với sản phẩm khác)
- **Điều kiện tiên quyết (Pre-conditions):** Đã đăng nhập thành công bằng `admin` / `Admin@123` và đang ở trang `/products`; mã `SP001` đã tồn tại.
- **Dữ liệu đầu vào (Test Data):** `code = "SP001"`, `name = "San pham trung ma"`, `price = "1000000"`, `quantity = "5"`, `category = "Phu kien"`
- **Các bước thực hiện (Test Steps):**
  1. Tại `/products`, nhập `code = "SP001"` cùng các trường còn lại vào `#product-form`.
  2. Bấm nút `#btn-save`.
  3. Kiểm tra thông báo lỗi `#error-msg` và số lượng dòng có mã `SP001` trong `#product-table`.
- **Kết quả mong đợi (Expected Result):** Hiển thị thông báo lỗi trùng mã tại `#error-msg`, không tạo thêm bản ghi `SP001` thứ hai trong `#product-table`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_08
- **Test Case ID:** `TC_SL_08`
- **Tên Test Case & Kỹ thuật áp dụng:** Cập nhật sản phẩm hiện có trên UI (`/products`) và giữ nguyên mã của chính mình (`SP001`) — **EP (Valid Update)**
- **Tham chiếu Business Rule:** `BR-PROD-02` (Khi cập nhật thì cho phép giữ nguyên mã của chính mình)
- **Điều kiện tiên quyết (Pre-conditions):** Đã đăng nhập thành công bằng `admin` / `Admin@123` và đang ở trang `/products`; tồn tại sản phẩm `ID = 1` (`SP001`).
- **Dữ liệu đầu vào (Test Data):** Chọn sửa sản phẩm `ID = 1` (`SP001`), giữ nguyên `code = "SP001"`, cập nhật `name = "Ban phim co Keychron K2 Updated"`, `price = "1950000"`, `quantity = "20"`, `category = "Phu kien"`
- **Các bước thực hiện (Test Steps):**
  1. Tại `/products`, bấm nút `#btn-edit-1` của sản phẩm `SP001`.
  2. Kiểm tra form đã nạp thông tin sản phẩm `SP001`.
  3. Giữ nguyên `#product-code` là `"SP001"`, cập nhật `#product-name`, `#product-price`, `#product-quantity`.
  4. Bấm nút `#btn-save`.
  5. Kiểm tra thông báo kết quả và dòng dữ liệu `SP001` trong `#product-table`.
- **Kết quả mong đợi (Expected Result):** Cập nhật sản phẩm thành công, hiển thị `#success-msg`, không hiển thị `#error-msg`, bảng `#product-table` cập nhật dòng `ID = 1` (`SP001`) với tên `"Ban phim co Keychron K2 Updated"`, giá `1,950,000` (hoặc `1.950.000`), số lượng `20` và không tạo dòng trùng.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_09
- **Test Case ID:** `TC_SL_09`
- **Tên Test Case & Kỹ thuật áp dụng:** Tìm kiếm sản phẩm trên UI theo từ khóa không phân biệt hoa/thường và khi để trống từ khóa — **EP**
- **Tham chiếu Business Rule:** `BR-PROD-03` (Tìm kiếm theo `code`, `name`, hoặc `category` không phân biệt hoa/thường; `keyword` rỗng trả về toàn bộ danh sách)
- **Điều kiện tiên quyết (Pre-conditions):** Đã đăng nhập thành công bằng `admin` / `Admin@123` và đang ở trang `/products`.
- **Dữ liệu đầu vào (Test Data):** Từ khóa `"phu kien"` (chữ thường) và từ khóa rỗng `""`
- **Các bước thực hiện (Test Steps):**
  1. Tại `/products`, nhập `"phu kien"` vào ô `#search-input` và bấm `#btn-search`.
  2. Kiểm tra các dòng hiển thị trong `#product-table`.
  3. Xóa trắng ô `#search-input` và bấm `#btn-search`.
  4. Kiểm tra danh sách sản phẩm hiển thị trở lại.
- **Kết quả mong đợi (Expected Result):**
  - Với từ khóa `"phu kien"`: chỉ hiển thị các sản phẩm thuộc danh mục `Phu kien` (`SP001`, `SP002`), không hiển thị `SP003` (`Man hinh`) hay `SP004` (`Am thanh`).
  - Với từ khóa rỗng `""`: hiển thị lại toàn bộ danh sách sản phẩm hiện có trong hệ thống.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`

#### TC_SL_10
- **Test Case ID:** `TC_SL_10`
- **Tên Test Case & Kỹ thuật áp dụng:** Xóa sản phẩm trên UI và kiểm tra bản ghi bị loại khỏi bảng danh sách — **EP (Valid Delete)**
- **Tham chiếu Business Rule:** `BR-PROD-03` (Xóa `delete(id)` tìm thấy và xóa thành công)
- **Điều kiện tiên quyết (Pre-conditions):** Đã đăng nhập thành công bằng `admin` / `Admin@123` và đang ở trang `/products`; tồn tại sản phẩm cần xóa trong bảng `#product-table` (ví dụ sản phẩm `ID = 4`, mã `SP004` — hoặc sản phẩm mới tạo trong cùng luồng test).
- **Dữ liệu đầu vào (Test Data):** Sản phẩm `SP004` (`ID = 4`, `Tai nghe Sony WH-1000XM5`)
- **Các bước thực hiện (Test Steps):**
  1. Tại `/products`, xác nhận sản phẩm `SP004` đang có mặt trong `#product-table`.
  2. Bấm nút xóa `#btn-delete-4` tương ứng trên dòng `SP004`.
  3. Kiểm tra thông báo `#success-msg` và kiểm tra lại bảng `#product-table`.
- **Kết quả mong đợi (Expected Result):** Hiển thị thông báo xóa thành công tại `#success-msg`; dòng sản phẩm `SP004` không còn tồn tại trong bảng `#product-table`.
- **Kết quả thực tế (Actual Result):** `[Chưa thực thi — sẽ ghi nhận trung thực sau khi chạy test]`
- **Trạng thái (Status):** `Pending`
