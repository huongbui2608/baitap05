# BÀI TẬP 05 - SPRING BOOT 3 MVC VỚI JSP/JSTL, SITEMESH 3 & SPRING DATA JPA (HCMUTE)

**Giảng viên hướng dẫn:** Bộ môn Công nghệ Phần mềm - Đại học Sư phạm Kỹ thuật TP.HCM (HCMUTE)  
**Công nghệ:** Spring Boot 3.3.5, Java 21 LTS, Spring Data JPA, Hibernate ORM 6.5+, Apache Tomcat Embedded 10.1 (Jasper JSP Engine), Jakarta EE (JSP 4.0, JSTL 3.0), SQL Server, SiteMesh 3, BCrypt Hashing, Jakarta Mail, Cloudinary API, Bootstrap 5.3.3.

---

## 1. Danh sách yêu cầu đã hoàn thành

### Yêu cầu 1: Thực hiện chức năng Đăng ký tài khoản, Login, Logout (Hoàn thành trước 17g00 ngày 26/11/2026)
- **Đăng ký tài khoản (`/register`):**
  - Form Bootstrap 5 với validation đầy đủ: họ tên, username, email, phone, mật khẩu.
  - Kiểm tra chống trùng lặp `username` và `email` trong CSDL.
  - Mã hóa mật khẩu bảo mật tuyệt đối bằng thuật toán **BCrypt** (`jbcrypt`).
  - Tự động sinh mã kích hoạt **OTP 6 chữ số** và gửi qua Email (Jakarta Mail / Angus Mail).
- **Xác thực OTP (`/verify-otp`):** Kích hoạt tài khoản khi người dùng nhập đúng mã OTP gửi về email.
- **Đăng nhập (`/login`):**
  - Cho phép đăng nhập bằng cả `username` hoặc `email`.
  - Xác thực mật khẩu băm BCrypt; kiểm tra trạng thái kích hoạt tài khoản (`active = true`).
  - Tính năng ghi nhớ đăng nhập bằng **Cookie** (`remember-me`).
- **Phân quyền và điều hướng (`/waiting`):**
  - Admin (role 1) $\rightarrow$ `/admin/home`
  - Manager (role 2) $\rightarrow$ `/manager/home`
  - User (role 5) $\rightarrow$ `/home`
- **Đăng xuất (`/logout`):** Hủy `HttpSession` và xóa `Cookie` đăng nhập an toàn.
- **Quên mật khẩu & Đặt lại mật khẩu (`/forgot-password`, `/reset-password`):** Quy trình xác thực OTP qua email an toàn.

---

### Yêu cầu 2: Hoàn thiện chức năng CRUD trong role Admin bằng Spring Boot với JSP/JSTL cho bảng Category, bảng User có chức năng Tìm kiếm và Phân trang (Hoàn thành trước 12g45 ngày 30/11/2026)
Hệ thống được thiết kế theo đúng **5 bước chuẩn tài liệu UTEX LMS (HCMUTE)**:
1. **Repository:** Khai báo phương thức `Page<Category> findByNameContaining(String keyword, Pageable page)`.
2. **Service Implement:** Delegate sang repository.
3. **Interface Service:** Khai báo abstraction.
4. **Controller (`searchpaginated`):** Tính toán danh sách số trang `pageNumbers` bằng `IntStream.rangeClosed(start, end).boxed().collect(Collectors.toList())`.
5. **View JSP:** Thiết kế bảng hiển thị, form tìm kiếm từ khóa `name`, chọn kích thước trang `size` (`onchange="this.form.submit()"`), thanh phân trang số trang linh hoạt.

#### Quản lý Danh mục (Category CRUD)
- **Danh sách & Tìm kiếm:** URL `/admin/categories/searchpaginated` và `/admin/categories` (Hỗ trợ tìm kiếm theo tên và phân trang với page size 3, 5, 10, 15, 20).
- **Thêm mới:** `/admin/categories/add` (Tải ảnh lên hoặc nhập URL online, chọn trạng thái Hoạt động/Khóa).
- **Chỉnh sửa:** `/admin/categories/edit/{id}` (Xem lại ảnh hiện tại, sửa tên, cập nhật trạng thái).
- **Xóa:** `/admin/categories/delete/{id}` (Xác nhận an toàn trước khi xóa).

#### Quản lý Người dùng (User CRUD)
- **Danh sách & Tìm kiếm:** URL `/admin/users/searchpaginated` và `/admin/users` (Tìm kiếm đa năng theo username, fullname, email, phone kèm phân trang).
- **Thêm mới:** `/admin/users/add` (Mã hóa mật khẩu BCrypt, upload ảnh avatar lên Cloudinary, phân quyền Admin/Manager/User).
- **Chỉnh sửa:** `/admin/users/edit/{id}` (Cập nhật thông tin, quyền hạn, tùy chọn đổi mật khẩu mới).
- **Bật/Tắt trạng thái:** `/admin/users/toggle-status/{id}` (Kích hoạt $\leftrightarrow$ Khóa tài khoản nhanh chóng).
- **Xóa:** `/admin/users/delete/{id}`.

---

### Yêu cầu 3: Tạo Repository mới trên GitHub và commit lên
- **GitHub Repository:** [https://github.com/huongbui2608/baitap05](https://github.com/huongbui2608/baitap05)
- **Nhánh chính:** `main`

---

## 2. Cấu trúc thư mục dự án (Chuẩn Spring Boot JSP & SiteMesh 3)

```
baitap05/
├── pom.xml
├── README.md
├── database/
│   └── script.sql
├── src/main/java/vn/iotstar/
│   ├── Baitap05Application.java          # Spring Boot Main Class (@SpringBootApplication, @Configuration, Beans)
│   ├── config/
│   │   ├── JSPStaticResourceConfigurer.java  # Nạp tài nguyên JSP từ /META-INF vào Tomcat Embedded Context
│   │   └── TomcatJSPConfiguration.java       # WebServerFactoryCustomizer đăng ký context customizer
│   ├── controller/
│   │   ├── AuthController.java           # Login, Register, Logout, Verify-OTP, Reset-Password, Waiting
│   │   ├── HomeController.java           # Trang chủ ("web/home" với Top 10 Video mới nhất)
│   │   ├── DownloadImageController.java  # Tải và phát ảnh / media stream
│   │   ├── ProfileController.java        # Quản lý hồ sơ người dùng
│   │   ├── VideoPlayerController.java    # Xem video, phân trang video người dùng
│   │   └── admin/
│   │       ├── AdminHomeController.java     # Dashboard Admin thống kê Categories, Users, Videos
│   │       ├── AdminCategoryController.java # CRUD Category + Tìm kiếm + Phân trang (/searchpaginated)
│   │       ├── AdminUserController.java     # CRUD User + Tìm kiếm + Phân trang (/searchpaginated)
│   │       └── AdminVideoController.java    # CRUD Video
│   ├── entity/
│   │   ├── Category.java
│   │   ├── User.java
│   │   └── Video.java
│   ├── filter/
│   │   ├── AuthFilter.java               # Chặn phân quyền /admin/*, /manager/*
│   │   └── CustomSiteMeshFilter.java     # Kế thừa ConfigurableSiteMeshFilter (web.jsp, admin.jsp)
│   ├── repository/
│   │   ├── CategoryRepository.java
│   │   ├── UserRepository.java
│   │   └── VideoRepository.java
│   ├── service/
│   │   ├── ICategoryService.java
│   │   ├── IUserService.java
│   │   ├── IVideoService.java
│   │   └── impl/
│   └── util/
│       ├── CloudinaryUtil.java
│       ├── Constant.java
│       ├── EmailUtil.java
│       └── PasswordUtil.java
└── src/main/resources/
    ├── application.properties            # Cấu hình server port 8090, View Resolver /WEB-INF/views/, SQL Server
    └── META-INF/
        ├── commons/
        └── WEB-INF/
            ├── decorators/
            │   ├── admin.jsp             # Decorator Admin Panel (Bootstrap 5.3.3)
            │   ├── login.jsp             # Decorator Form Đăng nhập / Đăng ký
            │   └── web.jsp               # Decorator giao diện người dùng
            └── views/
                ├── admin/
                │   ├── home.jsp          # Admin Dashboard
                │   ├── category/
                │   │   ├── list.jsp      # View danh sách phân trang Category
                │   │   ├── add.jsp       # View thêm mới Category
                │   │   └── edit.jsp      # View chỉnh sửa Category
                │   └── user/
                │       ├── list.jsp      # View danh sách phân trang User
                │       ├── add.jsp       # View thêm mới User
                │       └── edit.jsp      # View chỉnh sửa User
                └── web/
                    └── home.jsp          # View trang chủ
```

---

## 3. Cấu hình CSDL (`application.properties`)

```properties
server.port=8090

# View Resolver
spring.mvc.view.prefix=/WEB-INF/views/
spring.mvc.view.suffix=.jsp
spring.mvc.static-path-pattern=/static/**

# SQL Server Database Configuration
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=ShoppingServiceMVC;encrypt=false;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=123456
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

# Spring Data JPA / Hibernate Configuration
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.SQLServerDialect
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
spring.jpa.open-in-view=true

# Upload limit
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=100MB
```

---

## 4. Hướng dẫn chạy dự án

### Cách 1: Chạy trực tiếp từ dòng lệnh (Maven / Java)
```bash
# 1. Di chuyển vào thư mục dự án
cd C:\Users\LOQ\Documents\Wep\baitap05

# 2. Đóng gói ứng dụng
mvn clean package -DskipTests

# 3. Khởi chạy ứng dụng
java -jar target/baitap05.war
```
Hoặc:
```bash
mvn spring-boot:run
```

### Cách 2: Chạy trên Spring Tool Suite (STS) / Eclipse
1. Mở Spring Tool Suite (STS) hoặc Eclipse.
2. Chọn **File $\rightarrow$ Import $\rightarrow$ Existing Maven Projects**, trỏ đến thư mục `baitap05`.
3. Chuột phải vào project `baitap05` $\rightarrow$ **Run As $\rightarrow$ Spring Boot App**.

---

## 5. Danh sách các URL kiểm thử chính

| Chức năng | Đường dẫn (URL) | Ghi chú |
| :--- | :--- | :--- |
| **Trang chủ** | `http://localhost:8090/` | Hiển thị Top 10 Video, SiteMesh Web Decorator |
| **Đăng nhập** | `http://localhost:8090/login` | Tài khoản mẫu: `admin` / `123` (Admin), `manager` / `123` (Manager), `user` / `123` (User) |
| **Đăng ký** | `http://localhost:8090/register` | Kèm mã xác thực OTP qua Email |
| **Admin Dashboard** | `http://localhost:8090/admin/home` | Thống kê tổng số Category, User, Video |
| **Category Phân trang & Tìm kiếm** | `http://localhost:8090/admin/categories/searchpaginated` | Phân trang linh hoạt, tìm kiếm từ khóa, chọn page size |
| **User Phân trang & Tìm kiếm** | `http://localhost:8090/admin/users/searchpaginated` | Tìm kiếm theo username, email, phone, họ tên kèm phân trang |
| **Thêm Category** | `http://localhost:8090/admin/categories/add` | Hỗ trợ upload file ảnh hoặc URL online |
| **Thêm User** | `http://localhost:8090/admin/users/add` | Mã hóa mật khẩu BCrypt, upload avatar Cloudinary |
