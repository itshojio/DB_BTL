package com.clothingstore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InvoicePanel extends JPanel implements DataSync.Refreshable {
    private final DefaultTableModel invoices = new DefaultTableModel(
            new Object[]{"Mã hóa đơn", "Ngày lập", "Khách hàng", "Nhân viên", "Tổng tiền"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel details = new DefaultTableModel(
            new Object[]{"Sản phẩm", "Kích cỡ", "Màu sắc", "Số lượng", "Đơn giá", "Thành tiền"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable headerTable = new JTable(invoices);
    private final JTable detailTable = new JTable(details);
    private List<Object[]> lastRows;
    private boolean loading, pending;
    private int requestedDetailId = -1;

    public InvoicePanel() {
        super(new BorderLayout(12, 12));
        setBackground(Style.BG);
        setBorder(BorderFactory.createEmptyBorder(21, 23, 21, 23));
        JPanel top = Style.panel(new BorderLayout());
        top.add(Style.heading("Lịch sử hóa đơn", ""), BorderLayout.WEST);
        JButton reload = Style.button("Làm mới", false);
        reload.addActionListener(e -> refreshData());
        top.add(reload, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        Style.table(headerTable);
        Style.table(detailTable);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                Style.scroll(headerTable), Style.scroll(detailTable));
        split.setResizeWeight(0.58);
        split.setBorder(BorderFactory.createEmptyBorder(3,0,3,0));
        add(split, BorderLayout.CENTER);
        headerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Integer id = selectedInvoice();
                if (id != null) loadDetails(id);
                else { requestedDetailId = -1; details.setRowCount(0); }
            }
        });
    }

    private Integer selectedInvoice() {
        int r = headerTable.getSelectedRow();
        if (r < 0) return null;
        return ((Number) headerTable.getValueAt(r, 0)).intValue();
    }

    @Override public void refreshData() {
        if (loading) { pending = true; return; }
        loading = true;
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                return Db.query("SELECT hd.MaHD,hd.NgayLap,COALESCE(kh.HoTen,'Khách lẻ')," +
                        "nv.HoTen,hd.TongTien FROM HOA_DON hd " +
                        "LEFT JOIN KHACH_HANG kh ON hd.MaKH=kh.MaKH " +
                        "JOIN NHAN_VIEN nv ON hd.MaNV=nv.MaNV ORDER BY hd.MaHD DESC");
            }
            @Override protected void done() {
                try {
                    List<Object[]> rows = get();
                    DataSync.online();
                    if (!DataSync.sameRows(lastRows, rows)) {
                        Integer selectedId = selectedInvoice();
                        invoices.setRowCount(0);
                        for (Object[] row : rows) invoices.addRow(row);
                        lastRows = rows;
                        if (selectedId != null) for (int i = 0; i < invoices.getRowCount(); i++) {
                            if (selectedId.equals(((Number) invoices.getValueAt(i, 0)).intValue())) {
                                int displayRow = headerTable.convertRowIndexToView(i);
                                if (displayRow >= 0) headerTable.setRowSelectionInterval(displayRow, displayRow);
                                break;
                            }
                        }
                    }
                } catch (Exception exception) {
                    Throwable reason = exception.getCause();
                    DataSync.failure(InvoicePanel.this, reason instanceof Exception e ? e : exception);
                } finally {
                    loading = false;
                    if (pending) { pending = false; refreshData(); }
                }
            }
        }.execute();
    }

    private void loadDetails(int invoiceId) {
        requestedDetailId = invoiceId;
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                return Db.query("SELECT sp.TenSP,bt.Size,bt.MauSac,ct.SoLuong,ct.DonGia,ct.ThanhTien " +
                        "FROM CHI_TIET_HOA_DON ct " +
                        "JOIN BIEN_THE_SAN_PHAM bt ON bt.MaBienThe=ct.MaBienThe " +
                        "JOIN SAN_PHAM sp ON sp.MaSP=bt.MaSP WHERE ct.MaHD=?", invoiceId);
            }
            @Override protected void done() {
                if (requestedDetailId != invoiceId) return;
                try {
                    List<Object[]> rows = get();
                    DataSync.online();
                    details.setRowCount(0);
                    for (Object[] row : rows) details.addRow(row);
                } catch (Exception exception) {
                    Throwable reason = exception.getCause();
                    DataSync.failure(InvoicePanel.this, reason instanceof Exception e ? e : exception);
                }
            }
        }.execute();
    }
}
