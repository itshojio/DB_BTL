USE clothing_store;
-- 1. Danh sách sản phẩm và tồn kho (cần chạy 03_views.sql trước)
SELECT * FROM v_san_pham_ton_kho ORDER BY MaSP;
-- 2. Doanh thu theo tháng
SELECT DATE_FORMAT(NgayLap,'%Y-%m') AS Thang, COUNT(*) AS SoHoaDon,SUM(TongTien) AS DoanhThu
FROM HOA_DON GROUP BY DATE_FORMAT(NgayLap,'%Y-%m') ORDER BY Thang DESC;
-- 3. Biến thể bán chạy
SELECT sp.TenSP,bt.Size,bt.MauSac,SUM(ct.SoLuong) AS DaBan
FROM CHI_TIET_HOA_DON ct JOIN BIEN_THE_SAN_PHAM bt ON ct.MaBienThe=bt.MaBienThe
JOIN SAN_PHAM sp ON sp.MaSP=bt.MaSP
GROUP BY bt.MaBienThe,sp.TenSP,bt.Size,bt.MauSac ORDER BY DaBan DESC;
-- 4. Hàng sắp hết
SELECT sp.TenSP,bt.Size,bt.MauSac,bt.SoLuongTon FROM BIEN_THE_SAN_PHAM bt
JOIN SAN_PHAM sp ON sp.MaSP=bt.MaSP WHERE bt.SoLuongTon<=5 ORDER BY bt.SoLuongTon;
-- 5. Khách mua nhiều (doanh thu trên 500000)
SELECT kh.HoTen,COUNT(hd.MaHD) AS SoLanMua,SUM(hd.TongTien) AS TongMua
FROM KHACH_HANG kh JOIN HOA_DON hd ON kh.MaKH=hd.MaKH
GROUP BY kh.MaKH,kh.HoTen HAVING SUM(hd.TongTien)>500000 ORDER BY TongMua DESC;
