package com.clothingstore;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

/** Reusable management screen for the six simple data tables. */
public class CrudPanel extends JPanel implements DataSync.Refreshable {
    static final class Def {
        final String table, pk;
        final String[] cols, labels;
        Def(String table, String pk, String[] cols, String[] labels) {
            this.table = table; this.pk = pk; this.cols = cols; this.labels = labels;
        }
    }

    public static final Def CATEGORY = new Def("DANH_MUC", "MaDM",
            new String[]{"TenDM", "MoTa"}, new String[]{"Tên danh mục", "Mô tả"});
    public static final Def SUPPLIER = new Def("NHA_CUNG_CAP", "MaNCC",
            new String[]{"TenNCC", "SDT", "DiaChi"},
            new String[]{"Tên nhà cung cấp", "Số điện thoại", "Địa chỉ"});
    public static final Def PRODUCT = new Def("SAN_PHAM", "MaSP",
            new String[]{"MaDM", "MaNCC", "TenSP", "GiaBan", "MoTa"},
            new String[]{"Mã danh mục", "Mã nhà cung cấp", "Tên sản phẩm", "Giá bán", "Mô tả"});
    public static final Def VARIANT = new Def("BIEN_THE_SAN_PHAM", "MaBienThe",
            new String[]{"MaSP", "Size", "MauSac", "SoLuongTon"},
            new String[]{"Mã sản phẩm", "Kích cỡ", "Màu sắc", "Số lượng tồn"});
    public static final Def CUSTOMER = new Def("KHACH_HANG", "MaKH",
            new String[]{"HoTen", "SDT", "DiaChi"},
            new String[]{"Họ và tên", "Số điện thoại", "Địa chỉ"});
    public static final Def EMPLOYEE = new Def("NHAN_VIEN", "MaNV",
            new String[]{"HoTen", "GioiTinh", "SDT", "ChucVu"},
            new String[]{"Họ và tên", "Giới tính", "Số điện thoại", "Chức vụ"});

    private final Def definition;
    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField search = new JTextField(24);
    private List<Object[]> lastRows;
    private boolean loading, pending, editing;

    public CrudPanel(Def definition) {
        super(new BorderLayout(13, 13));
        this.definition = definition;
        setBackground(Style.BG);
        setBorder(BorderFactory.createEmptyBorder(21, 23, 21, 23));
        String[] headers = new String[definition.cols.length + 1];
        headers[0] = idTitle(definition.pk);
        for (int i = 0; i < definition.cols.length; i++) headers[i + 1] = definition.labels[i];
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        Style.table(table);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JPanel top = Style.panel(new BorderLayout(0, 15));
        top.add(Style.heading(title(definition), ""), BorderLayout.NORTH);
        JPanel actions = Style.card(new FlowLayout(FlowLayout.LEFT, 9, 2));
        JButton add = Style.button("Thêm mới", true);
        JButton edit = Style.button("Chỉnh sửa", false);
        JButton delete = Style.button("Xóa", false);
        JButton reload = Style.button("Làm mới", false);
        for (JButton button : new JButton[]{add, edit, delete, reload}) actions.add(button);
        actions.add(new JLabel("     Tìm kiếm:"));
        Style.textField(search);
        search.setPreferredSize(new Dimension(260, 38));
        actions.add(search);
        top.add(actions, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel list = Style.card(new BorderLayout());
        list.add(Style.scroll(table), BorderLayout.CENTER);
        add(list, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        reload.addActionListener(e -> refreshData());
        add.addActionListener(e -> editRow(false));
        edit.addActionListener(e -> editRow(true));
        delete.addActionListener(e -> deleteRow());
    }

    private static String idTitle(String pk) {
        return switch (pk) {
            case "MaDM" -> "Mã danh mục";
            case "MaNCC" -> "Mã nhà cung cấp";
            case "MaSP" -> "Mã sản phẩm";
            case "MaBienThe" -> "Mã biến thể";
            case "MaKH" -> "Mã khách hàng";
            case "MaNV" -> "Mã nhân viên";
            default -> "Mã";
        };
    }

    private static String title(Def d) {
        return switch (d.table) {
            case "DANH_MUC" -> "Danh mục sản phẩm";
            case "NHA_CUNG_CAP" -> "Nhà cung cấp";
            case "SAN_PHAM" -> "Sản phẩm";
            case "BIEN_THE_SAN_PHAM" -> "Kích cỡ, màu sắc và tồn kho";
            case "KHACH_HANG" -> "Khách hàng";
            default -> "Nhân viên";
        };
    }

    private void filter() {
        String s = search.getText().trim();
        if (s.isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(s)));
    }

    private Integer selectedId(boolean warn) {
        int row = table.getSelectedRow();
        if (row < 0) {
            if (warn) JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng dữ liệu.");
            return null;
        }
        Object value = table.getValueAt(row, 0);
        return value == null ? null : ((Number) value).intValue();
    }

    @Override public void refreshData() {
        if (editing) return;
        if (loading) { pending = true; return; }
        loading = true;
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                String cols = definition.pk + "," + String.join(",", definition.cols);
                return Db.query("SELECT " + cols + " FROM " + definition.table +
                        " ORDER BY " + definition.pk + " DESC");
            }
            @Override protected void done() {
                try {
                    List<Object[]> rows = get();
                    DataSync.online();
                    if (!DataSync.sameRows(lastRows, rows)) {
                        Integer selected = selectedId(false);
                        model.setRowCount(0);
                        for (Object[] row : rows) model.addRow(row);
                        lastRows = rows;
                        filter();
                        if (selected != null) for (int i = 0; i < model.getRowCount(); i++) {
                            if (selected.equals(((Number) model.getValueAt(i, 0)).intValue())) {
                                int viewRow = table.convertRowIndexToView(i);
                                if (viewRow >= 0) table.setRowSelectionInterval(viewRow, viewRow);
                                break;
                            }
                        }
                    }
                } catch (Exception exception) {
                    DataSync.failure(CrudPanel.this, unwrap(exception));
                } finally {
                    loading = false;
                    if (pending) { pending = false; refreshData(); }
                }
            }
        }.execute();
    }

    private static Exception unwrap(Exception exception) {
        Throwable cause = exception.getCause();
        return cause instanceof Exception e ? e : exception;
    }

    private void editRow(boolean updating) {
        Integer id = updating ? selectedId(true) : null;
        if (updating && id == null) return;
        int row = updating ? table.convertRowIndexToModel(table.getSelectedRow()) : -1;
        JPanel form = new JPanel(new GridLayout(definition.cols.length, 2, 8, 8));
        JTextField[] fields = new JTextField[definition.cols.length];
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new JTextField(22);
            Style.textField(fields[i]);
            if (updating) {
                Object value = model.getValueAt(row, i + 1);
                fields[i].setText(value == null ? "" : value.toString());
            }
            form.add(new JLabel(definition.labels[i] + ":"));
            form.add(fields[i]);
        }
        editing = true;
        try {
            String caption = (updating ? "Chỉnh sửa " : "Thêm mới ") + title(definition).toLowerCase();
            int result = JOptionPane.showConfirmDialog(this, form, caption,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            Object[] values = new Object[fields.length + (updating ? 1 : 0)];
            for (int i = 0; i < fields.length; i++) {
                String v = fields[i].getText().trim();
                if (v.isEmpty()) values[i] = null;
                else if (definition.cols[i].startsWith("Ma") || definition.cols[i].equals("SoLuongTon"))
                    values[i] = Integer.parseInt(v);
                else if (definition.cols[i].equals("GiaBan")) values[i] = new BigDecimal(v);
                else values[i] = v;
            }
            String sql;
            if (updating) {
                StringJoiner parts = new StringJoiner(",");
                for (String col : definition.cols) parts.add(col + "=?");
                sql = "UPDATE " + definition.table + " SET " + parts + " WHERE " + definition.pk + "=?";
                values[fields.length] = id;
            } else {
                sql = "INSERT INTO " + definition.table + "(" + String.join(",", definition.cols) +
                        ") VALUES (" + String.join(",", Collections.nCopies(fields.length, "?")) + ")";
            }
            Db.update(sql, values);
            lastRows = null;
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, "Không thể lưu dữ liệu: " + exception.getMessage(),
                    "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            editing = false;
        }
        DataSync.changed();
    }

    private void deleteRow() {
        Integer id = selectedId(true);
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xóa bản ghi có mã " + id + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Db.update("DELETE FROM " + definition.table + " WHERE " + definition.pk + "=?", id);
            lastRows = null;
            DataSync.changed();
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, "Không thể xóa dữ liệu: " + exception.getMessage(),
                    "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }
}
