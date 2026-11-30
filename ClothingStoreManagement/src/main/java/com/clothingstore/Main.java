package com.clothingstore;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            Style.install();

            JFrame frame = new JFrame("Quản lý cửa hàng quần áo");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(1040, 700));
            frame.setSize(1420, 850);
            frame.setLocationRelativeTo(null);

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(Style.BG);
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(new Color(26, 42, 70));
            header.setBorder(BorderFactory.createEmptyBorder(17, 23, 17, 23));
            JLabel title = new JLabel("QUẢN LÝ CỬA HÀNG QUẦN ÁO");
            title.setFont(new Font("Segoe UI", Font.BOLD, 17));
            title.setForeground(Color.WHITE);
            header.add(title, BorderLayout.WEST);
            root.add(header, BorderLayout.NORTH);

            JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
            tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
            tabs.addTab("Bán hàng", new SalePanel());
            tabs.addTab("Sản phẩm", new CrudPanel(CrudPanel.PRODUCT));
            tabs.addTab("Kích cỡ, màu sắc và tồn kho", new CrudPanel(CrudPanel.VARIANT));
            tabs.addTab("Danh mục", new CrudPanel(CrudPanel.CATEGORY));
            tabs.addTab("Nhà cung cấp", new CrudPanel(CrudPanel.SUPPLIER));
            tabs.addTab("Khách hàng", new CrudPanel(CrudPanel.CUSTOMER));
            tabs.addTab("Nhân viên", new CrudPanel(CrudPanel.EMPLOYEE));
            tabs.addTab("Hóa đơn", new InvoicePanel());
            tabs.addTab("Báo cáo và thống kê", new ReportPanel());
            Style.tabs(tabs);
            root.add(tabs, BorderLayout.CENTER);

            frame.setContentPane(root);
            frame.addWindowListener(new WindowAdapter() {
                @Override public void windowClosing(WindowEvent event) { DataSync.stop(); }
            });
            frame.setVisible(true);
            DataSync.start(tabs);
        });
    }
}
