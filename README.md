# Phân tích thuộc tính các tập thực thể MySQL

Phân tích dựa trên `database/01_schema.sql`, các view/báo cáo SQL và luồng bán hàng trong ứng dụng.

## Quy ước

- **Thuộc tính**: thuộc tính được lưu ở bảng; khóa chính (PK) và khóa ngoại (FK) được ghi chú rõ.
- **Thuộc tính dẫn xuất**: giá trị có thể tính từ thuộc tính khác hoặc từ các bản ghi liên quan. Một số giá trị dẫn xuất vẫn được lưu trong bảng để phục vụ nghiệp vụ.
- **Thuộc tính đa trị**: một thực thể có thể có nhiều giá trị cho thuộc tính đó. Lược đồ hiện tại không lưu thuộc tính đa trị trực tiếp trong một cột.
- **Thuộc tính phân biệt**: khóa bộ phận dùng để phân biệt các thực thể yếu thuộc cùng một thực thể chủ.

## Tổng hợp theo tập thực thể

| Tập thực thể | Thuộc tính (PK/FK được đánh dấu) | Thuộc tính dẫn xuất | Thuộc tính đa trị | Thực thể yếu / thuộc tính phân biệt |
|---|---|---|---|---|
| `DANH_MUC` | `MaDM` (PK), `TenDM` (duy nhất), `MoTa` | Không có | Không có | Không |
| `NHA_CUNG_CAP` | `MaNCC` (PK), `TenNCC`, `SDT`, `DiaChi` | Không có | Không có | Không |
| `SAN_PHAM` | `MaSP` (PK), `MaDM` (FK), `MaNCC` (FK), `TenSP`, `GiaBan`, `MoTa` | Không có trong lược đồ hiện tại | Không có | Không |
| `BIEN_THE_SAN_PHAM` | `MaBienThe` (PK), `MaSP` (FK), `Size`, `MauSac`, `SoLuongTon` | Có thể tính tổng tồn theo sản phẩm từ `SoLuongTon` của các biến thể; kết quả `TongTon` xuất hiện trong view `v_san_pham_ton_kho` | Không có cột đa trị. Một sản phẩm có nhiều size/màu được biểu diễn bằng nhiều bản ghi biến thể | Trong CSDL hiện tại **không phải thực thể yếu theo khóa**, vì có PK riêng `MaBienThe`. Nếu mô hình ER coi biến thể phụ thuộc sản phẩm, khóa bộ phận có thể là cặp (`Size`, `MauSac`) trong phạm vi `MaSP` (ràng buộc duy nhất theo `MaSP`, `Size`, `MauSac`) |
| `KHACH_HANG` | `MaKH` (PK), `HoTen`, `SDT`, `DiaChi` | Không có | Không có cột đa trị; chỉ có một `SDT` cho mỗi khách hàng theo lược đồ | Không |
| `NHAN_VIEN` | `MaNV` (PK), `HoTen`, `GioiTinh`, `SDT`, `ChucVu` | Không có | Không có cột đa trị; chỉ có một `SDT` cho mỗi nhân viên theo lược đồ | Không |
| `HOA_DON` | `MaHD` (PK), `MaKH` (FK, có thể NULL), `MaNV` (FK), `NgayLap`, `TongTien` | `TongTien` về nghiệp vụ là tổng `ThanhTien` của các dòng hóa đơn; ứng dụng tính và lưu giá trị này khi lập hóa đơn | Không có | Không |
| `CHI_TIET_HOA_DON` | `MaHD` (PK ghép, FK), `MaBienThe` (PK ghép, FK), `SoLuong`, `DonGia`, `ThanhTien` | `ThanhTien = SoLuong × DonGia`; ứng dụng tính rồi lưu giá trị | Không có | **Thực thể yếu phụ thuộc `HOA_DON`** trong cách diễn giải ER. Khóa bộ phận/thuộc tính phân biệt trong phạm vi hóa đơn là `MaBienThe`; khóa đầy đủ là (`MaHD`, `MaBienThe`) |

## Ghi chú diễn giải

1. `TongTon` không phải cột của `BIEN_THE_SAN_PHAM`; đây là giá trị tổng hợp trong view `v_san_pham_ton_kho`.
2. `TongTien` và `ThanhTien` là thuộc tính dẫn xuất về mặt nghiệp vụ nhưng được lưu vật lý. Lược đồ không khai báo chúng là cột generated và cũng không có constraint bảo đảm công thức luôn đúng.
3. `CHI_TIET_HOA_DON` được xem là yếu vì mã dòng không có khóa độc lập: dòng được nhận diện trong một hóa đơn bằng `MaBienThe`. Nếu mô hình khái niệm dùng một mã dòng riêng, cách phân loại yếu có thể thay đổi.
4. Không có thuộc tính đa trị được biểu diễn trực tiếp trong các bảng. Nếu một khách hàng/nhân viên/nhà cung cấp cần nhiều số điện thoại, cần mô hình hóa bằng bảng con thay vì lưu nhiều số trong một cột. Tương tự, size và màu sắc được lưu theo từng biến thể, không phải là cột đa trị.

## Sự tham gia của tập thực thể trong các liên kết

- **Tham gia đầy đủ (toàn phần)**: mọi thực thể trong tập phải tham gia ít nhất một lần vào liên kết.
- **Tham gia một phần**: thực thể có thể tồn tại mà không tham gia liên kết.
- Trong các bảng bên dưới, cột FK `NOT NULL` buộc thực thể ở phía chứa FK phải tham gia liên kết. Phía được tham chiếu thường là một phần vì MySQL không buộc mỗi bản ghi cha phải có bản ghi con.

### Theo từng liên kết

| Liên kết | Bội số | Tham gia đầy đủ | Tham gia một phần | Căn cứ / ghi chú |
|---|---|---|---|---|
| `DANH_MUC` — `SAN_PHAM` | Một danh mục có thể có nhiều sản phẩm; mỗi sản phẩm thuộc một danh mục | `SAN_PHAM` | `DANH_MUC` | `SAN_PHAM.MaDM` là FK `NOT NULL`; có thể tạo danh mục chưa có sản phẩm |
| `NHA_CUNG_CAP` — `SAN_PHAM` | Một nhà cung cấp có thể cung cấp nhiều sản phẩm; mỗi sản phẩm có một nhà cung cấp | `SAN_PHAM` | `NHA_CUNG_CAP` | `SAN_PHAM.MaNCC` là FK `NOT NULL`; nhà cung cấp có thể chưa được gán sản phẩm |
| `SAN_PHAM` — `BIEN_THE_SAN_PHAM` | Một sản phẩm có thể có nhiều biến thể; mỗi biến thể thuộc một sản phẩm | `BIEN_THE_SAN_PHAM` | `SAN_PHAM` | `BIEN_THE_SAN_PHAM.MaSP` là FK `NOT NULL`; CSDL không bắt sản phẩm phải có biến thể |
| `KHACH_HANG` — `HOA_DON` | Một khách hàng có thể có nhiều hóa đơn; hóa đơn có thể không gắn khách hàng | Không có phía nào được CSDL bắt buộc tham gia | `KHACH_HANG` và `HOA_DON` | `HOA_DON.MaKH` cho phép `NULL`, hỗ trợ khách lẻ; khách hàng cũng có thể chưa mua hàng |
| `NHAN_VIEN` — `HOA_DON` | Một nhân viên có thể lập nhiều hóa đơn; mỗi hóa đơn gắn một nhân viên | `HOA_DON` | `NHAN_VIEN` | `HOA_DON.MaNV` là FK `NOT NULL`; nhân viên có thể chưa lập hóa đơn |
| `HOA_DON` — `CHI_TIET_HOA_DON` | Một hóa đơn có thể có nhiều dòng; mỗi dòng thuộc một hóa đơn | `CHI_TIET_HOA_DON` | `HOA_DON` | `CHI_TIET_HOA_DON.MaHD` là FK `NOT NULL`; schema vẫn cho phép hóa đơn không có dòng |
| `BIEN_THE_SAN_PHAM` — `CHI_TIET_HOA_DON` | Một biến thể có thể xuất hiện trong nhiều dòng hóa đơn; mỗi dòng chỉ tham chiếu một biến thể | `CHI_TIET_HOA_DON` | `BIEN_THE_SAN_PHAM` | `CHI_TIET_HOA_DON.MaBienThe` là FK `NOT NULL`; biến thể có thể chưa từng được bán |

### Tóm tắt theo từng tập thực thể

| Tập thực thể | Tham gia đầy đủ | Tham gia một phần |
|---|---|---|
| `DANH_MUC` | Không có | Liên kết với `SAN_PHAM` |
| `NHA_CUNG_CAP` | Không có | Liên kết với `SAN_PHAM` |
| `SAN_PHAM` | Liên kết với `DANH_MUC`, `NHA_CUNG_CAP` | Liên kết với `BIEN_THE_SAN_PHAM` |
| `BIEN_THE_SAN_PHAM` | Liên kết với `SAN_PHAM` | Liên kết với `CHI_TIET_HOA_DON` |
| `KHACH_HANG` | Không có | Liên kết với `HOA_DON` |
| `NHAN_VIEN` | Không có | Liên kết với `HOA_DON` |
| `HOA_DON` | Liên kết với `NHAN_VIEN` | Liên kết với `KHACH_HANG`, `CHI_TIET_HOA_DON` |
| `CHI_TIET_HOA_DON` | Liên kết với `HOA_DON`, `BIEN_THE_SAN_PHAM` | Không có |

### Lưu ý về quy tắc ứng dụng

`SalePanel` không cho thanh toán khi giỏ hàng trống và tạo chi tiết trong cùng giao dịch với hóa đơn. Vì vậy hóa đơn được tạo qua luồng bán hàng bình thường sẽ có ít nhất một dòng. Tuy nhiên, đây là quy tắc của ứng dụng; riêng schema MySQL không áp đặt ràng buộc tối thiểu một `CHI_TIET_HOA_DON` cho mỗi `HOA_DON`, nên xét theo CSDL thì phía `HOA_DON` vẫn tham gia một phần vào liên kết này.

## Thuộc tính đơn và thuộc tính kép

- **Thuộc tính đơn**: không cần/không có ý nghĩa khi chia thành các thành phần nhỏ hơn trong mô hình đang xét.
- **Thuộc tính kép (phức hợp)**: có thể phân rã thành các thuộc tính thành phần có ý nghĩa riêng.
- Các cột MySQL bên dưới đều được lưu thành một giá trị trong một cột. Vì vậy, bảng “kép” liệt kê các thuộc tính **có thể xem là kép ở mức mô hình ER**, chứ không có nghĩa chúng đã được tách thành nhiều cột trong CSDL.

| Tập thực thể | Thuộc tính kép (cách phân rã gợi ý) | Thuộc tính đơn theo lược đồ |
|---|---|---|
| `DANH_MUC` | Không xác định thuộc tính kép từ lược đồ | `MaDM`, `TenDM`, `MoTa` |
| `NHA_CUNG_CAP` | `DiaChi` → số nhà/đường, phường-xã, quận-huyện, tỉnh-thành (nếu cần quản lý từng phần) | `MaNCC`, `TenNCC`, `SDT` |
| `SAN_PHAM` | Không xác định thuộc tính kép từ lược đồ | `MaSP`, `MaDM`, `MaNCC`, `TenSP`, `GiaBan`, `MoTa` |
| `BIEN_THE_SAN_PHAM` | Không xác định thuộc tính kép từ lược đồ | `MaBienThe`, `MaSP`, `Size`, `MauSac`, `SoLuongTon` |
| `KHACH_HANG` | `HoTen` → họ, tên đệm, tên; `DiaChi` → số nhà/đường, phường-xã, quận-huyện, tỉnh-thành (nếu cần quản lý từng phần) | `MaKH`, `SDT` |
| `NHAN_VIEN` | `HoTen` → họ, tên đệm, tên | `MaNV`, `GioiTinh`, `SDT`, `ChucVu` |
| `HOA_DON` | `NgayLap` có thể tách thành ngày và giờ nếu nghiệp vụ cần truy vấn riêng | `MaHD`, `MaKH`, `MaNV`, `TongTien` |
| `CHI_TIET_HOA_DON` | Không xác định thuộc tính kép từ lược đồ | `MaHD`, `MaBienThe`, `SoLuong`, `DonGia`, `ThanhTien` |

`MaHD` và `MaBienThe` cùng tạo **khóa chính ghép** của `CHI_TIET_HOA_DON`; đây là một khóa gồm nhiều thuộc tính đơn, không phải một thuộc tính kép. `Size` và `MauSac` cũng là hai thuộc tính riêng, không phải các thành phần của một thuộc tính đơn “biến thể”.

## Chuyên biệt hóa và tổng quát hóa

Chuyên biệt hóa/tổng quát hóa là cách tổ chức **tập thực thể** thành lớp con/lớp cha, không phải phép phân loại áp dụng trực tiếp cho từng thuộc tính. Đối chiếu với các bảng hiện có:

- **Trong schema hiện tại: không có phân cấp tổng quát hóa/chuyên biệt hóa được khai báo.** Tám bảng được định nghĩa độc lập bằng PK/FK; không có cấu trúc lớp cha–lớp con, khóa PK đồng thời là FK, hoặc ràng buộc loại thực thể để xác lập phân cấp.
- `DANH_MUC` với các giá trị như Áo, Quần, Áo khoác, Phụ kiện chỉ phân loại `SAN_PHAM` qua FK `MaDM`. Đây là quan hệ sản phẩm–danh mục, chưa phải các lớp con của `SAN_PHAM`, vì các loại này không có bảng/thuộc tính riêng trong schema.
- `HOA_DON.MaKH` cho phép `NULL` để hỗ trợ khách lẻ. Điều này thể hiện quan hệ khách hàng tùy chọn, không tạo hai lớp con hóa đơn “có khách” và “khách lẻ”.
- `BIEN_THE_SAN_PHAM` là tập thực thể riêng liên kết với `SAN_PHAM`, có thuộc tính size, màu sắc và tồn kho; schema không khai báo nó là lớp con của sản phẩm.
- `KHACH_HANG` và `NHAN_VIEN` có một số thuộc tính cùng tên, nhưng hiện là hai tập thực thể riêng. Có thể cân nhắc một siêu lớp `NGUOI` nếu nghiệp vụ yêu cầu định danh/chia sẻ dữ liệu chung, nhưng schema hiện tại không xác định họ có thể đồng thời là khách hàng và nhân viên hay phải thuộc riêng một loại. Vì vậy không thể kết luận phân cấp này là rời nhau hay chồng lấp, toàn phần hay bộ phận.

**Kết luận:** Với dữ liệu và ràng buộc hiện có, không nên gán một cấu trúc chuyên biệt hóa/tổng quát hóa như thể nó đã được triển khai. Nếu cần mô hình ER mở rộng, phải xác nhận quy tắc nghiệp vụ về các lớp con và tính toàn phần/rời nhau trước khi thêm phân cấp.
