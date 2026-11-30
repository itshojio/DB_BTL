package com.clothingstore;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Centralized visual theme. No database or business logic belongs here. */
public final class Style {
    private Style() { }

    // Palette: deliberately saturated action colors with readable white text.
    public static final Color BG = new Color(243, 246, 252);
    public static final Color WHITE = Color.WHITE;
    public static final Color INK = new Color(30, 41, 59);
    public static final Color MUTED = new Color(90, 105, 127);
    public static final Color BLUE = new Color(37, 99, 235);
    public static final Color GREEN = new Color(22, 163, 74);
    public static final Color PURPLE = new Color(124, 58, 237);
    public static final Color RED = new Color(220, 38, 38);
    public static final Color TEAL = new Color(8, 132, 144);
    public static final Color SLATE = new Color(71, 85, 105);
    public static final Color BORDER = new Color(208, 219, 233);
    private static final int RADIUS = 16;

    public static void install() {
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", new Color(216, 231, 255));
        UIManager.put("Table.selectionForeground", new Color(22, 47, 104));
        UIManager.put("Table.gridColor", new Color(231, 237, 245));
        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", BLUE);
        UIManager.put("TextField.selectionBackground", new Color(190, 214, 255));
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("Spinner.background", WHITE);
        UIManager.put("TabbedPane.background", BG);
        UIManager.put("TabbedPane.foreground", INK);
        UIManager.put("OptionPane.background", BG);
        Font standard = new Font("Segoe UI", Font.PLAIN, 13);
        for (String key : new String[]{"Label.font", "TextField.font", "Button.font", "ComboBox.font",
                "Table.font", "TableHeader.font", "TabbedPane.font", "Spinner.font",
                "OptionPane.messageFont", "OptionPane.buttonFont"}) {
            UIManager.put(key, standard);
        }
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Rounded white card; inner padding prevents children from hiding the corners. */
    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(WHITE);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS * 2, RADIUS * 2);
                g.setColor(BORDER);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS * 2, RADIUS * 2);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 17, 15, 17));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 23));
        label.setForeground(INK);
        return label;
    }

    public static JLabel sub(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    /** Semantic colors without altering any existing event handlers or actions. */
    public static JButton button(String caption, boolean primary) {
        String text = caption.toLowerCase(java.util.Locale.ROOT);
        Color color;
        if (text.contains("xóa")) color = RED;
        else if (text.contains("chỉnh sửa") || text.contains("sửa")) color = PURPLE;
        else if (text.contains("làm mới") || text.contains("tải lại")) color = TEAL;
        else if (text.contains("thanh toán") || text.contains("xác nhận bán")) color = GREEN;
        else if (text.contains("thêm")) color = BLUE;
        else color = primary ? BLUE : SLATE;
        return new RoundedButton(caption, color);
    }

    private static final class RoundedButton extends JButton {
        private final Color fill;
        RoundedButton(String caption, Color fill) {
            super(caption);
            this.fill = fill;
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(WHITE);
            setBackground(fill);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            setMinimumSize(new Dimension(84, 37));
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color current = fill;
            if (!isEnabled()) current = new Color(145, 155, 171);
            else if (getModel().isPressed()) current = shade(fill, 0.82f);
            else if (getModel().isRollover()) current = shade(fill, 1.10f);
            int w = getWidth() - 1, h = getHeight() - 1;
            g.setColor(current);
            g.fillRoundRect(0, 0, w, h, 13, 13);
            g.setColor(shade(current, 0.88f));
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(0, 0, w, h, 13, 13);
            if (isFocusOwner()) {
                g.setColor(new Color(191, 219, 254));
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(2, 2, w - 4, h - 4, 10, 10);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static Color shade(Color source, float multiplier) {
        return new Color(Math.min(255, (int) (source.getRed() * multiplier)),
                Math.min(255, (int) (source.getGreen() * multiplier)),
                Math.min(255, (int) (source.getBlue() * multiplier)));
    }

    /** Reusable rounded outline for fields, scroll panes, and editor controls. */
    private static Border roundedOutline(int radius, int innerY, int innerX) {
        return new AbstractBorder() {
            @Override public Insets getBorderInsets(Component c) {
                return new Insets(innerY, innerX, innerY, innerX);
            }
            @Override public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(innerY, innerX, innerY, innerX);
                return insets;
            }
            @Override public void paintBorder(Component c, Graphics graphics, int x, int y, int w, int h) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(c.isFocusOwner() ? BLUE : BORDER);
                g.setStroke(new BasicStroke(c.isFocusOwner() ? 1.5f : 1f));
                g.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, radius, radius));
                g.dispose();
            }
        };
    }

    public static void textField(JTextField field) {
        field.setBorder(roundedOutline(12, 8, 12));
        field.setBackground(WHITE);
        field.setForeground(INK);
        field.setCaretColor(BLUE);
    }

    public static void combo(JComboBox<?> combo) {
        combo.setBackground(WHITE);
        combo.setForeground(INK);
        combo.setBorder(roundedOutline(12, 4, 5));
    }

    public static void spinner(JSpinner spinner) {
        spinner.setBorder(roundedOutline(12, 4, 8));
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.getTextField().setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        }
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(WHITE);
        scroll.getViewport().setBackground(WHITE);
        scroll.setBorder(roundedOutline(13, 1, 1));
        scroll.setViewportBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    public static void tabs(JTabbedPane tabs) {
        tabs.setBorder(BorderFactory.createEmptyBorder(7, 0, 0, 0));
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(11, 17, 11, 17);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                tabAreaInsets = new Insets(4, 12, 5, 12);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }
            @Override protected void paintTabBackground(Graphics graphics, int placement, int index,
                    int x, int y, int w, int h, boolean selected) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(selected ? BLUE : new Color(231, 236, 245));
                g.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 13, 13);
                g.dispose();
            }
            @Override protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean selected) { }
            @Override protected void paintContentBorder(Graphics g, int placement, int selectedIndex) { }
            @Override protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects,
                    int index, Rectangle iconRect, Rectangle textRect, boolean selected) { }
            @Override protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics,
                    int index, String title, Rectangle textRect, boolean selected) {
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(selected ? WHITE : INK);
                int baseline = textRect.y + metrics.getAscent();
                g.drawString(title, textRect.x, baseline);
            }
        });
    }

    public static void table(JTable table) {
        table.setRowHeight(39);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setGridColor(new Color(234, 239, 247));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setSelectionBackground(new Color(215, 230, 255));
        table.setSelectionForeground(new Color(20, 48, 100));
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 43));
        header.setBackground(new Color(226, 233, 246));
        header.setForeground(new Color(28, 46, 81));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);
    }

    public static JPanel heading(String text, String subtitle) {
        JPanel header = panel(new BorderLayout(0, 3));
        header.add(title(text), BorderLayout.CENTER);
        if (subtitle != null && !subtitle.isBlank()) header.add(sub(subtitle), BorderLayout.SOUTH);
        return header;
    }

    public static String money(Object value) {
        if (value == null) return "0 đ";
        try {
            return String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,.0f đ",
                    new java.math.BigDecimal(value.toString()));
        } catch (Exception e) {
            return value + " đ";
        }
    }
}
