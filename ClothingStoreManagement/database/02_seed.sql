USE clothing_store;
INSERT INTO DANH_MUC(MaDM,TenDM,MoTa) VALUES (1,'Áo','Áo các loại'),(2,'Quần','Quần các loại'),(3,'Áo khoác','Áo khoác mùa lạnh'),(4,'Phụ kiện','Phụ kiện thời trang');
INSERT INTO NHA_CUNG_CAP(MaNCC,TenNCC,SDT,DiaChi) VALUES(1,'May mặc Bình Minh','0900000001','Hà Nội'),(2,'Thời trang An Phú','0900000002','TP. Hồ Chí Minh');
INSERT INTO SAN_PHAM(MaSP,MaDM,MaNCC,TenSP,GiaBan,MoTa) VALUES(1,1,1,'Áo thun basic',150000,'Cotton'),(2,2,2,'Quần jean xanh',300000,'Denim'),(3,3,1,'Áo khoác gió',400000,'Chống gió'),(4,4,2,'Mũ lưỡi trai',90000,'Unisex');
INSERT INTO BIEN_THE_SAN_PHAM(MaBienThe,MaSP,Size,MauSac,SoLuongTon) VALUES(1,1,'M','Đen',20),(2,1,'L','Đen',15),(3,1,'XL','Trắng',12),(4,2,'M','Xanh',14),(5,2,'L','Xanh',9),(6,3,'XL','Đen',7),(7,4,'Free','Be',25);
INSERT INTO KHACH_HANG(MaKH,HoTen,SDT,DiaChi) VALUES(1,'Nguyễn Văn A','0911111111','Hà Nội'),(2,'Trần Thị B','0922222222','Hải Phòng');
INSERT INTO NHAN_VIEN(MaNV,HoTen,GioiTinh,SDT,ChucVu) VALUES(1,'Lê Minh','Nam','0933333333','Thu ngân'),(2,'Phạm Mai','Nữ','0944444444','Quản lý');
