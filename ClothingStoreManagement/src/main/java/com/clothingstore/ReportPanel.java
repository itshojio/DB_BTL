package com.clothingstore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportPanel extends JPanel implements DataSync.Refreshable {
    private final JComboBox<String> reports = new JComboBox<>(new String[]{
            "Tồn kho theo sản phẩm", "Doanh thu theo tháng", "Sản phẩm bán chạy",
            "Sản phẩm sắp hết hàng", "Doanh thu theo nhân viên", "Khách hàng mua nhiều"
    });
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final String[] queries = {
        "SELECT sp.MaSP AS 'Mã sản phẩm',sp.TenSP AS 'Tên sản phẩm',dm.TenDM AS 'Danh mục'," +
          "COALESCE(SUM(bt.SoLuongTon),0) AS 'Tổng tồn kho' FROM SAN_PHAM sp JOIN DANH_MUC dm " +
          "ON sp.MaDM=dm.MaDM LEFT JOIN BIEN_THE_SAN_PHAM bt ON sp.MaSP=bt.MaSP " +
          "GROUP BY sp.MaSP,sp.TenSP,dm.TenDM ORDER BY sp.MaSP",
        "SELECT DATE_FORMAT(NgayLap,'%Y-%m') AS 'Tháng', COUNT(*) AS 'Số hóa đơn'," +
          "SUM(TongTien) AS 'Doanh thu' FROM HOA_DON GROUP BY DATE_FORMAT(NgayLap,'%Y-%m') ORDER BY 1 DESC",
        "SELECT sp.TenSP AS 'Sản phẩm',bt.Size AS 'Kích cỡ',bt.MauSac AS 'Màu sắc'," +
          "SUM(ct.SoLuong) AS 'Số lượng đã bán' FROM CHI_TIET_HOA_DON ct JOIN BIEN_THE_SAN_PHAM bt " +
          "ON ct.MaBienThe=bt.MaBienThe JOIN SAN_PHAM sp ON bt.MaSP=sp.MaSP " +
          "GROUP BY bt.MaBienThe,sp.TenSP,bt.Size,bt.MauSac ORDER BY 4 DESC",
        "SELECT sp.TenSP AS 'Sản phẩm',bt.Size AS 'Kích cỡ',bt.MauSac AS 'Màu sắc'," +
          "bt.SoLuongTon AS 'Số lượng tồn' FROM BIEN_THE_SAN_PHAM bt JOIN SAN_PHAM sp " +
          "ON bt.MaSP=sp.MaSP WHERE bt.SoLuongTon<=5 ORDER BY bt.SoLuongTon",
        "SELECT nv.HoTen AS 'Nhân viên',COUNT(hd.MaHD) AS 'Số hóa đơn'," +
          "COALESCE(SUM(hd.TongTien),0) AS 'Doanh thu' FROM NHAN_VIEN nv " +
          "LEFT JOIN HOA_DON hd ON nv.MaNV=hd.MaNV GROUP BY nv.MaNV,nv.HoTen ORDER BY 3 DESC",
        "SELECT kh.HoTen AS 'Khách hàng',COUNT(hd.MaHD) AS 'Số hóa đơn'," +
          "SUM(hd.TongTien) AS 'Tổng chi tiêu' FROM KHACH_HANG kh JOIN HOA_DON hd " +
          "ON hd.MaKH=kh.MaKH GROUP BY kh.MaKH,kh.HoTen HAVING SUM(hd.TongTien)>500000 ORDER BY 3 DESC"
    };
    private boolean loading, pending;
    private int latestQuery = -1;
    private List<Object[]> lastRows;

    public ReportPanel() {
        super(new BorderLayout(12, 12));
        setBackground(Style.BG);
        setBorder(BorderFactory.createEmptyBorder(21, 23, 21, 23));
        JPanel top = Style.panel(new BorderLayout(0, 16));
        top.add(Style.heading("Báo cáo và thống kê", ""), BorderLayout.NORTH);
        JPanel controls = Style.card(new FlowLayout(FlowLayout.LEFT, 12, 3));
        controls.add(new JLabel("Loại báo cáo:"));
        Style.combo(reports);
        reports.setPreferredSize(new Dimension(405, 38));
        controls.add(reports);
        JButton reload = Style.button("Làm mới", false);
        controls.add(reload);
        top.add(controls, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        Style.table(table);
        JPanel content = Style.card(new BorderLayout());
        content.add(Style.scroll(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
        reports.addActionListener(e -> { lastRows = null; refreshData(); });
        reload.addActionListener(e -> refreshData());
    }

    private record ReportData(int index, String[] headers, List<Object[]> rows) { }

    @Override public void refreshData() {
        if (loading) { pending = true; return; }
        loading = true;
        int index = reports.getSelectedIndex();
        new SwingWorker<ReportData, Void>() {
            @Override protected ReportData doInBackground() throws Exception {
                try (Connection connection = Db.open();
                     PreparedStatement statement = connection.prepareStatement(queries[index]);
                     ResultSet result = statement.executeQuery()) {
                    ResultSetMetaData metadata = result.getMetaData();
                    String[] headings = new String[metadata.getColumnCount()];
                    for (int i = 0; i < headings.length; i++) headings[i] = metadata.getColumnLabel(i + 1);
                    List<Object[]> rows = new ArrayList<>();
                    while (result.next()) {
                        Object[] row = new Object[headings.length];
                        for (int i = 0; i < row.length; i++) row[i] = result.getObject(i + 1);
                        rows.add(row);
                    }
                    return new ReportData(index, headings, rows);
                }
            }
            @Override protected void done() {
                try {
                    ReportData data = get();
                    DataSync.online();
                    if (data.index() == reports.getSelectedIndex() &&
                            (latestQuery != data.index() || !DataSync.sameRows(lastRows, data.rows()))) {
                        model.setRowCount(0);
                        model.setColumnIdentifiers(data.headers());
                        for (Object[] row : data.rows()) model.addRow(row);
                        latestQuery = data.index();
                        lastRows = data.rows();
                    }
                } catch (Exception exception) {
                    Throwable reason = exception.getCause();
                    DataSync.failure(ReportPanel.this, reason instanceof Exception e ? e : exception);
                } finally {
                    loading = false;
                    if (pending) { pending = false; refreshData(); }
                }
            }
        }.execute();
    }
}
