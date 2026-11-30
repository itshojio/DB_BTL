USE clothing_store;
CREATE OR REPLACE VIEW v_san_pham_ton_kho AS
SELECT sp.MaSP,sp.TenSP,dm.TenDM,ncc.TenNCC,sp.GiaBan,
COALESCE(SUM(bt.SoLuongTon),0) AS TongTon
FROM SAN_PHAM sp JOIN DANH_MUC dm ON dm.MaDM=sp.MaDM
JOIN NHA_CUNG_CAP ncc ON ncc.MaNCC=sp.MaNCC
LEFT JOIN BIEN_THE_SAN_PHAM bt ON bt.MaSP=sp.MaSP
GROUP BY sp.MaSP,sp.TenSP,dm.TenDM,ncc.TenNCC,sp.GiaBan;
CREATE OR REPLACE VIEW v_hoa_don AS
SELECT hd.MaHD,hd.NgayLap,COALESCE(kh.HoTen,'Khách lẻ') AS KhachHang,nv.HoTen AS NhanVien,hd.TongTien
FROM HOA_DON hd LEFT JOIN KHACH_HANG kh ON hd.MaKH=kh.MaKH
JOIN NHAN_VIEN nv ON nv.MaNV=hd.MaNV;
