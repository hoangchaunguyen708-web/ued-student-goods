# Student Goods – UED

Website quản lý, cho thuê và mua bán đồ dùng cá nhân dành cho sinh viên UED.

## 1. Công nghệ hiện tại (giữ nguyên theo dự án gốc)

- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven

> Không chuyển sang JSP/Servlet. Dự án tiếp tục chạy theo cấu trúc Spring Boot hiện tại.

## 2. Yêu cầu cài đặt

1. JDK 21.
2. IntelliJ IDEA hoặc IDE Java tương đương.
3. PostgreSQL.
4. Git.
5. Maven (hoặc dùng Maven Wrapper có sẵn: `mvnw` / `mvnw.cmd`).

## 3. Cấu hình PostgreSQL

Tạo database:

```sql
CREATE DATABASE ued_student_goods;
```

Thiết lập các biến môi trường trước khi chạy:

- `DB_URL=jdbc:postgresql://localhost:5432/ued_student_goods`
- `DB_USERNAME=postgres`
- `DB_PASSWORD=mat_khau_postgres_cua_ban`

Không commit mật khẩu thật lên GitHub. Có thể cấu hình các biến này trong Run Configuration của IntelliJ.

## 4. Chạy dự án

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Hoặc chạy lớp `StudentGoodsApplication` trong IDE. Mặc định mở `http://localhost:8080/`.

## 5. Cấu trúc thư mục

```text
student-goods/
├── .github/                         # Mẫu issue, pull request và quy trình GitHub
├── database/
│   ├── migrations/                  # Script thay đổi cấu trúc CSDL theo phiên bản
│   ├── seeds/                       # Dữ liệu mẫu
│   └── create_tables.sql            # Script tạo bảng chung
├── docs/                            # Tài liệu kiến trúc, phân công, quy tắc làm việc
├── src/
│   ├── main/
│   │   ├── java/vn/ued/student_goods/
│   │   │   ├── config/              # Cấu hình Spring
│   │   │   ├── common/              # Thành phần dùng chung
│   │   │   ├── exception/           # Xử lý ngoại lệ
│   │   │   └── features/            # Chia theo nhóm chức năng/thành viên
│   │   │       ├── auth/            # Đăng nhập, đăng ký
│   │   │       ├── users/           # Hồ sơ và quản lý tài khoản
│   │   │       ├── products/        # Sản phẩm
│   │   │       ├── purchase/        # Đơn mua
│   │   │       ├── rental/          # Đơn thuê
│   │   │       ├── contracts/       # Hợp đồng thuê
│   │   │       ├── support/         # Hỗ trợ
│   │   │       ├── moderation/      # Kiểm duyệt
│   │   │       └── dashboard/       # Thống kê
│   │   │       # Mỗi feature có controller/, service/, repository/, entity/, dto/
│   │   └── resources/
│   │       ├── static/{css,js,images}/ # Tài nguyên giao diện
│   │       ├── templates/           # Thymeleaf templates
│   │       └── application.properties
│   └── test/                        # Unit test và integration test
├── .gitignore
├── CONTRIBUTING.md
├── pom.xml
└── README.md
```

## 6. Chia 40 mô đun cho 5 thành viên

| Thành viên | Mã | Phạm vi phụ trách |
|---|---|---|
| TV1 | M01–M08 | Đăng ký, đăng nhập, đăng xuất, quản lý phiên, hồ sơ cá nhân, đổi mật khẩu, quản lý danh sách tài khoản, vai trò/trạng thái tài khoản |
| TV2 | M09–M16 | Danh sách sản phẩm, chi tiết, tìm kiếm, lọc, đăng sản phẩm, cập nhật, xóa/ẩn sản phẩm, quản lý hình ảnh |
| TV3 | M17–M24 | Tạo yêu cầu mua, danh sách đơn mua, chi tiết đơn, xác nhận, từ chối, cập nhật trạng thái, quản lý số lượng, lịch sử mua |
| TV4 | M25–M32 | Tạo yêu cầu thuê, danh sách đơn thuê, xác nhận/từ chối, thời hạn thuê, phí thuê/đặt cọc, tạo hợp đồng, xác nhận hợp đồng, tra cứu hợp đồng |
| TV5 | M33–M40 | Gửi yêu cầu hỗ trợ, tiếp nhận phản ánh, phân công xử lý, xử lý yêu cầu, kiểm duyệt tin đăng, xử lý vi phạm, theo dõi tiến độ, thống kê/dashboard |

Chi tiết đầu vào/đầu ra và tiêu chí hoàn thành từng mô đun xem `docs/MODULE_ASSIGNMENT.md`.

## 7. Quy trình làm việc GitHub

- `main`: phiên bản ổn định, chỉ trưởng nhóm merge vào.
- `develop`: nhánh tích hợp công việc của cả nhóm.
- Mỗi thành viên tạo nhánh riêng từ `develop`, ví dụ `feature/tv1-auth`, `feature/tv2-products`.
- Không commit trực tiếp lên `main` hoặc `develop`.
- Hoàn thành công việc thì push nhánh và tạo Pull Request vào `develop`.
- Ít nhất một người review trước khi merge.
- Trước khi làm việc mỗi ngày: `git pull origin develop`.
- Không đưa `target/`, file IDE, mật khẩu, file `.env` lên GitHub.

Hướng dẫn lệnh Git chi tiết xem `docs/GITHUB_WORKFLOW.md`.

## 8. Quy ước code

- Tên class dùng `PascalCase`; tên biến/phương thức dùng `camelCase`.
- Mỗi nhóm chức năng đặt trong `features/<ten-chuc-nang>/` và có các lớp `controller`, `service`, `repository`, `entity`, `dto`.
- Controller chỉ nhận request, kiểm tra dữ liệu cơ bản và gọi Service.
- Service xử lý nghiệp vụ; Repository thao tác dữ liệu; Entity ánh xạ bảng.
- Không viết truy vấn CSDL hoặc nghiệp vụ phức tạp trực tiếp trong Thymeleaf.
- Không tự ý sửa `pom.xml`, cấu hình CSDL hoặc đổi tên package chung nếu chưa thống nhất với trưởng nhóm.
- Mỗi mô đun cần có mô tả, cách kiểm thử và ảnh chụp giao diện (nếu có) trong Pull Request.

## 9. Trạng thái hiện tại

Đây là bộ khung cộng tác GitHub dựa trên dự án Spring Boot gốc. Các thư mục, hướng dẫn, phân công và quy trình nhánh đã được chuẩn bị; từng mô đun nghiệp vụ vẫn cần được các thành viên triển khai và kiểm thử.
