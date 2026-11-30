# Quản lý cửa hàng quần áo – Java Swing và MySQL

## Phiên bản giao diện màu nổi bật, bo góc

- Giữ nguyên toàn bộ chức năng và cơ chế đồng bộ gần thời gian thực của phiên bản trước.
- Nút **Thêm** màu xanh dương, **Chỉnh sửa** màu tím, **Xóa** màu đỏ, **Làm mới** màu xanh ngọc, **Xác nhận bán hàng** màu xanh lá. Chữ trên nút màu trắng để dễ đọc.
- Các nút có bo góc, trạng thái di chuột/nhấn, khung nội dung bo góc; tab điều hướng, ô nhập và bảng có viền mềm.
- Phần lớn màu sắc và độ bo góc có thể chỉnh tập trung trong `src/main/java/com/clothingstore/Style.java`.
- Bảng giỏ hàng có thể cuộn ngang để đọc đủ các cột trên màn hình hẹp.
- **Không thay đổi cấu trúc MySQL, không cần chạy lại các file SQL** nếu đang có `clothing_store`.

## Các thay đổi của phiên bản trước

- Bỏ hoàn toàn trang **Tổng quan** và tệp `DashboardPanel.java`.
- Gỡ các đoạn hướng dẫn, ghi chú kỹ thuật và dòng mô tả dài khỏi giao diện.
- Dữ liệu tự tải khi mở từng mục và tự kiểm tra MySQL **mỗi 4 giây** tại màn hình đang sử dụng.
- Mọi thao tác thêm, sửa, xóa và bán hàng thành công đều yêu cầu tải lại dữ liệu **ngay sau khi lưu**.
- Dùng `SwingWorker` để truy vấn trong luồng nền, không làm treo giao diện khi làm mới.
- Chỉ cập nhật bảng khi dữ liệu thực sự thay đổi. Giữ nội dung tìm kiếm, dòng đang chọn, khách hàng và nhân viên đã chọn, **không xóa giỏ hàng đang lập**.
- Tìm kiếm biến thể khi bán hàng theo mã, tên, kích cỡ hoặc màu sắc ngay khi gõ.
- **Giữ nguyên 8 bảng MySQL** và mã giao dịch bán hàng có `SELECT ... FOR UPDATE`, `COMMIT`, `ROLLBACK`.

> Lưu ý về thuật ngữ: đây là **đồng bộ gần thời gian thực** qua truy vấn định kỳ. Thay đổi từ máy khác sẽ xuất hiện trong khoảng một chu kỳ 4 giây (cộng độ trễ mạng). Các cập nhật do chính ứng dụng tạo ra được yêu cầu làm mới ngay sau khi giao dịch thành công. Hệ thống không sử dụng MySQL push notification hoặc Change Data Capture.

## Yêu cầu

- JDK 17 trở lên.
- MySQL Server 8 trở lên và MySQL Workbench.
- Maven 3.8 trở lên, mạng để tải thư viện MySQL Connector/J trong lần đầu.

## Cài đặt và chạy

1. Nếu **chưa có** cơ sở dữ liệu, mở Workbench và chạy lần lượt `database/01_schema.sql`, `database/02_seed.sql`, `database/03_views.sql`, `database/05_procedures.sql`.
2. Nếu máy **đã có** database `clothing_store` từ phiên bản trước, **không chạy lại `02_seed.sql`**, không xóa và không tạo lại bảng.
3. Cập nhật `src/main/resources/db.properties` bằng địa chỉ, tên đăng nhập và mật khẩu MySQL trên máy. Không đăng mật khẩu lên nguồn công khai.
4. Mở thư mục dự án trong Visual Studio Code, IntelliJ IDEA hoặc NetBeans, dùng Maven để tải thư viện và chạy `com.clothingstore.Main`.
5. File `04_reports.sql` chứa các câu lệnh truy vấn báo cáo để thực hành và kiểm tra độc lập trong Workbench.

## Các khu vực trên giao diện

- **Bán hàng:** tìm biến thể, chọn size/màu, lập giỏ hàng, thanh toán, tạo hóa đơn và cập nhật tồn kho.
- **Sản phẩm, Kích cỡ – Màu sắc – Tồn kho, Danh mục, Nhà cung cấp, Khách hàng, Nhân viên:** tra cứu, thêm, sửa, xóa theo các khóa ngoại/ràng buộc của MySQL.
- **Hóa đơn:** xem danh sách hóa đơn và chi tiết mặt hàng theo hóa đơn đã chọn.
- **Báo cáo và thống kê:** doanh thu theo tháng, tồn kho, mặt hàng bán chạy, hàng sắp hết, kết quả theo nhân viên và khách hàng.

## Cấu trúc

- `database/`: mã SQL thiết kế, dữ liệu mẫu, view, báo cáo, procedure.
- `Main.java`: cửa sổ chính và thanh điều hướng (không có trang tổng quan).
- `DataSync.java`: tự làm mới 4 giây, cập nhật khi đổi mục hoặc sau thay đổi dữ liệu.
- `DataQueries.java`: tiện ích đọc ResultSet ở luồng nền.
- `CrudPanel.java`: màn hình quản lý thông tin sáu bảng, tự đồng bộ, CRUD.
- `SalePanel.java`: tìm kiếm, giỏ hàng, bán hàng có transaction.
- `InvoicePanel.java`: lịch sử và chi tiết hóa đơn, tự đồng bộ.
- `ReportPanel.java`: truy vấn thống kê, tự đồng bộ.
- `Db.java`: JDBC và cấu hình cơ sở dữ liệu.
- `Style.java`: giao diện chung.

## Kiểm tra nhanh

1. Tại tab Sản phẩm, thêm hoặc chỉnh sửa một sản phẩm. Danh sách phải cập nhật sau khi lưu.
2. Chuyển sang Bán hàng, tìm kiếm theo tên hoặc mã biến thể; thông tin sản phẩm vừa sửa phải được tải lại.
3. Trong MySQL Workbench, chỉnh số lượng một biến thể bằng `UPDATE` rồi quan sát tab Bán hàng. Tồn kho trên giao diện sẽ tự thay đổi sau một chu kỳ kiểm tra.
4. Thêm hàng vào giỏ rồi thay đổi tồn kho trên Workbench. Giỏ hàng không bị mất. Khi thanh toán, MySQL kiểm tra lại tồn kho bằng `SELECT ... FOR UPDATE` để chống bán vượt số lượng thực tế.
5. Thanh toán và chuyển sang Hóa đơn hoặc Báo cáo; dữ liệu mới được đọc lại tự động khi mở tab.

## Giới hạn

- Đây là bài tập lớn chạy desktop, chưa có cơ chế thông báo đẩy tức thì từ các máy khác.
- Giá hàng được lưu tại thời điểm lập hóa đơn; nghiệp vụ nhập hàng bằng phiếu, trả hàng, phân quyền và thanh toán ngân hàng chưa nằm trong phạm vi dự án.
- Tệp cấu hình mặc định có mật khẩu `CHANGE_ME`. Bạn phải thay bằng mật khẩu MySQL trên máy mình.
