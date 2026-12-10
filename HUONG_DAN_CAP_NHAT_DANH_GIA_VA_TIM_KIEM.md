# Cập nhật đánh giá sản phẩm và tìm kiếm sinh viên

## Chức năng đã bổ sung

1. Đánh giá sản phẩm tách riêng với đánh giá người bán.
2. Trang chi tiết sản phẩm hiển thị điểm sao trung bình, số lượt đánh giá và bình luận.
3. Chỉ người mua/người thuê là sinh viên, có đơn `COMPLETED`, mới gửi được đánh giá sản phẩm.
4. Mỗi người chỉ được đánh giá một lần trên mỗi dòng đơn hàng.
5. Tìm kiếm sinh viên tại `/students` theo họ tên, mã sinh viên hoặc khoa.
6. Trang hồ sơ công khai tại `/students/{id}` chỉ hiển thị họ tên, khoa, mã sinh viên, điểm đánh giá người bán và sản phẩm công khai. Không hiển thị email, số điện thoại.
7. Chỉ sinh viên đã đăng nhập được truy cập tìm kiếm và hồ sơ sinh viên.

## Cập nhật PostgreSQL

Trong pgAdmin hoặc DBeaver, mở file `database/feature_reviews_students.sql` và chạy một lần trên đúng database của dự án. File dùng `IF NOT EXISTS` và `ADD COLUMN IF NOT EXISTS`, nên bảng `stored_images` hoặc `product_reviews` đã tồn tại sẽ được bỏ qua.

## Chạy dự án

Mở thư mục dự án trong VS Code, kiểm tra `application.properties` đang trỏ đúng PostgreSQL, sau đó chạy `mvn spring-boot:run` hoặc chạy lớp `StudentGoodsApplication`.

## Kiểm tra chức năng

- Đăng nhập bằng tài khoản STUDENT.
- Trên menu chọn **Tìm sinh viên**, tìm theo tên/mã sinh viên/khoa và mở hồ sơ.
- Tạo đơn mua hoặc thuê thử nghiệm, hoàn tất đơn.
- Vào trang chi tiết đơn, gửi đánh giá sản phẩm.
- Mở lại trang chi tiết sản phẩm để kiểm tra điểm sao và bình luận.

Lưu ý: dự án cần được biên dịch/chạy thử trên máy phát triển có Maven và kết nối PostgreSQL. Môi trường đóng gói hiện tại không tải được Maven từ Maven Central nên chưa xác nhận được kết quả biên dịch tại đây.
