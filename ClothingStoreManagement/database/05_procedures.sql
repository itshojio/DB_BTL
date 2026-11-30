USE clothing_store;
-- Ví dụ thủ tục xem tồn kho theo mã sản phẩm; giao dịch bán hàng được xử lý bằng JDBC
DROP PROCEDURE IF EXISTS sp_xem_ton_kho;
DELIMITER $$
CREATE PROCEDURE sp_xem_ton_kho(IN p_MaSP INT)
BEGIN
 SELECT bt.MaBienThe,sp.TenSP,bt.Size,bt.MauSac,bt.SoLuongTon
 FROM BIEN_THE_SAN_PHAM bt JOIN SAN_PHAM sp ON bt.MaSP=sp.MaSP
 WHERE sp.MaSP=p_MaSP;
END $$
DELIMITER ;
