# Bảng phân công 40 mô đun

Mỗi thành viên phụ trách đúng 8 mô đun. Phạm vi dưới đây là phân công theo chức năng; tên class và API cụ thể cần được nhóm thống nhất trước khi code.

| Mã | Mô đun | Thành viên | Kết quả chính |
|---|---|---|---|
| M01 | Đăng ký tài khoản | Trang | Người dùng tạo tài khoản hợp lệ |
| M02 | Đăng nhập | Trang | Xác thực và tạo phiên đăng nhập |
| M03 | Đăng xuất | Trang | Kết thúc phiên đăng nhập |
| M04 | Quản lý phiên đăng nhập | Trang | Kiểm soát trạng thái đăng nhập |
| M05 | Xem/cập nhật hồ sơ cá nhân | trang | Lưu thông tin cá nhân |
| M06 | Đổi mật khẩu | Trang | Cập nhật mật khẩu an toàn |
| M07 | Danh sách tài khoản | Trang | Hiển thị/tìm tài khoản theo quyền |
| M08 | Vai trò và trạng thái tài khoản | Trang | Quản lý quyền, khóa/mở tài khoản |
| M09 | Danh sách sản phẩm | M.Châu | Hiển thị sản phẩm được phép công khai |
| M10 | Chi tiết sản phẩm | M.Châu | Hiển thị đầy đủ thông tin sản phẩm |
| M11 | Tìm kiếm sản phẩm | M.Châu | Tìm theo từ khóa |
| M12 | Lọc sản phẩm | M.Châu | Lọc theo danh mục/hình thức/giá |
| M13 | Đăng sản phẩm | M.Châu | Tạo tin bán hoặc cho thuê |
| M14 | Cập nhật sản phẩm | M.Châu| Chủ tin sửa thông tin sản phẩm |
| M15 | Xóa/ẩn sản phẩm | M.Châu | Chủ tin ẩn hoặc gỡ tin theo quy định |
| M16 | Quản lý hình ảnh | M.Châu | Thêm/xóa ảnh sản phẩm |
| M17 | Tạo yêu cầu mua | Thư | Người mua gửi yêu cầu mua sản phẩm |
| M18 | Danh sách đơn mua | Thư | Người mua/người bán xem đơn liên quan |
| M19 | Chi tiết đơn mua | Thư | Xem thông tin đơn mua |
| M20 | Xác nhận đơn mua | Thư | Người bán xác nhận yêu cầu |
| M21 | Từ chối đơn mua | Thư | Người bán từ chối yêu cầu |
| M22 | Cập nhật trạng thái đơn mua | Thư | Theo dõi tiến trình đơn |
| M23 | Quản lý số lượng mua | Thư | Kiểm tra số lượng khả dụng |
| M24 | Lịch sử mua | Thư | Tra cứu giao dịch đã thực hiện |
| M25 | Tạo yêu cầu thuê | Suthat | Người thuê gửi yêu cầu thuê |
| M26 | Danh sách đơn thuê | Suthat | Hai bên xem các đơn thuê liên quan |
| M27 | Xác nhận/từ chối đơn thuê | Suthat | Chủ đồ xử lý yêu cầu thuê |
| M28 | Quản lý thời hạn thuê | Suthat | Lưu ngày bắt đầu/kết thúc |
| M29 | Tính phí thuê và đặt cọc | Suthat | Tính chi phí theo quy định |
| M30 | Tạo hợp đồng thuê | Suthat | Sinh nội dung hợp đồng từ đơn thuê |
| M31 | Xác nhận hợp đồng | Suthat | Ghi nhận xác nhận của các bên |
| M32 | Tra cứu hợp đồng | Suthat | Xem lại hợp đồng đã tạo |
| M33 | Gửi yêu cầu hỗ trợ | Suthat | Người dùng gửi yêu cầu/phản ánh |
| M34 | Tiếp nhận phản ánh | H.Châu | Nhân viên xem yêu cầu mới |
| M35 | Phân công xử lý | H.Châu | Giao yêu cầu cho người phụ trách |
| M36 | Xử lý yêu cầu hỗ trợ | H.châu | Cập nhật nội dung và trạng thái xử lý |
| M37 | Kiểm duyệt tin đăng | H.Châu | Duyệt/từ chối tin đăng |
| M38 | Xử lý tin vi phạm | H.châu | Ẩn/gỡ tin và lưu lý do |
| M39 | Theo dõi tiến độ hỗ trợ | H.Châu | Người gửi tra cứu trạng thái phản ánh |
| M40 | Thống kê và dashboard | H.châu | Tổng hợp số liệu quản trị |

## Quy tắc bàn giao

Mỗi mô đun cần có: Controller hoặc endpoint (nếu có), Service, Repository/Entity/DTO tương ứng, giao diện Thymeleaf (nếu có), kiểm tra dữ liệu, kết quả kiểm thử và ghi chú tích hợp. Không bắt buộc mỗi mô đun phải tạo một class riêng; tránh tạo class trùng lặp chỉ để đủ số lượng.

## Package đề xuất theo thành viên

| Thành viên | Package chính |
|---|---|
| Trang | `features/auth/`, `features/users/` |
| M.Châu | `features/products/` | index.html
| Thư | `features/purchase/` |
| Suthat | `features/rental/`, `features/contracts/` |
| H.Châu | `features/support/`, `features/moderation/`, `features/dashboard/` |

Trong mỗi package chức năng, đặt class vào đúng tầng `controller`, `service`, `repository`, `entity`, `dto`. Các thành phần dùng chung đặt ở `common/`, cấu hình ở `config/`, ngoại lệ ở `exception/`.
