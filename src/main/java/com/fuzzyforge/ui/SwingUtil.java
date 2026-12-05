package com.fuzzyforge.ui;

import javax.swing.*;
import java.awt.*;

public final class SwingUtil {

    private SwingUtil() {}

    public static JPanel row(Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        for (Component c : cs) p.add(c);
        return p;
    }

    public static JSpinner intSpinner(int v, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(v, min, max, 1));
        s.setPreferredSize(new Dimension(80, 24));
        return s;
    }

    public static JSpinner doubleSpinner(double v, double min, double max, double step) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(v, min, max, step));
        s.setPreferredSize(new Dimension(90, 24));
        return s;
    }

    public static double num(Object value, double fallback) {
        if (value instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "FuzzyForge", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "FuzzyForge", JOptionPane.INFORMATION_MESSAGE);
    }
}