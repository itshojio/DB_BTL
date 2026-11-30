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
