package com.clothingstore;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Refreshes the open screen periodically, and immediately after a successful change. */
final class DataSync {
    interface Refreshable { void refreshData(); }
    private static final int POLL_MILLISECONDS = 4000;
    private static JTabbedPane tabs;
    private static Timer timer;
    private static String lastError;

    private DataSync() { }

    static void start(JTabbedPane tabbedPane) {
        tabs = tabbedPane;
        tabs.addChangeListener(e -> refreshSelected());
        timer = new Timer(POLL_MILLISECONDS, e -> refreshSelected());
        timer.setCoalesce(true);
        timer.start();
        refreshSelected();
    }

    static void stop() {
        if (timer != null) timer.stop();
    }

    /** Called after INSERT, UPDATE, DELETE and committed sales. */
    static void changed() {
        if (SwingUtilities.isEventDispatchThread()) refreshSelected();
        else SwingUtilities.invokeLater(DataSync::refreshSelected);
    }

    static void refreshSelected() {
        if (tabs == null) return;
        java.awt.Component selected = tabs.getSelectedComponent();
        if (selected instanceof Refreshable refreshable) refreshable.refreshData();
    }

    static boolean sameRows(List<Object[]> previous, List<Object[]> next) {
        if (previous == null || previous.size() != next.size()) return false;
        for (int i = 0; i < next.size(); i++) {
            if (!Arrays.deepEquals(previous.get(i), next.get(i))) return false;
        }
        return true;
    }

    static void online() { lastError = null; }

    static void failure(java.awt.Component parent, Exception exception) {
        String text = Objects.toString(exception.getMessage(), exception.toString());
        if (!text.equals(lastError)) {
            lastError = text;
            JOptionPane.showMessageDialog(parent, "Không thể cập nhật dữ liệu: " + text,
                    "Kết nối cơ sở dữ liệu", JOptionPane.WARNING_MESSAGE);
        }
    }
}
