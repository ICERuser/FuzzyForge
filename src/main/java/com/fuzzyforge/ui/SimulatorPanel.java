/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.ui;

import com.fuzzyforge.model.FisProject;
import com.fuzzyforge.sim.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class SimulatorPanel extends JPanel {
    private final FisProject project;
    private final PlotPanel plot = new PlotPanel();
    private final JTextField duration = new JTextField("5", 5);
    private final JTextField dt = new JTextField("0.01", 5);
    private final JComboBox<String> plantKind = new JComboBox<>(new String[]{"FirstOrderLag", "SecondOrder", "Custom"});
    private final JTextField p1 = new JTextField("1.0");
    private final JTextField p2 = new JTextField("0.5");
    private final JTextField p3 = new JTextField("0.7");
    private final JTextField spText = new JTextField("step(1.0, 0.5)");

    public SimulatorPanel(FisProject project) {
        super(new BorderLayout());
        this.project = project;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Plant")); top.add(plantKind);
        top.add(new JLabel("p1")); top.add(p1);
        top.add(new JLabel("p2")); top.add(p2);
        top.add(new JLabel("p3")); top.add(p3);
        top.add(new JLabel("Duration")); top.add(duration);
        top.add(new JLabel("dt")); top.add(dt);
        top.add(new JLabel("SP")); top.add(spText);
        JButton run = new JButton("Run");
        run.addActionListener(e -> runSim());
        top.add(run);
        add(top, BorderLayout.NORTH);
        add(plot, BorderLayout.CENTER);
    }

    private void runSim() {
        try {
            Plant plant = buildPlant();
            double T = Double.parseDouble(duration.getText());
            double h = Double.parseDouble(dt.getText());
            String spExpr = spText.getText().trim();
            var sim = ClosedLoopSimulator.run(project, plant, t -> evalSp(spExpr, t), T, h);
            plot.setData(sim);
        } catch (Exception ex) {
            SwingUtil.error(this, ex.getMessage());
        }
    }

    private Plant buildPlant() {
        double a = Double.parseDouble(p1.getText());
        double b = Double.parseDouble(p2.getText());
        double c = Double.parseDouble(p3.getText());
        double h = Double.parseDouble(dt.getText());
        String k = (String) plantKind.getSelectedItem();
        return switch (k) {
            case "FirstOrderLag" -> new FirstOrderLag(a, b, h);
            case "SecondOrder" -> new SecondOrderSystem(a, b, c, h);
            default -> new CustomDifferencePlant(new double[]{a}, new double[]{b});
        };
    }

    private static double evalSp(String expr, double t) {
        // tiny SP language: step(amp, t0) | sine(amp, freq) | const(v)
        if (expr.startsWith("step(")) {
            String inner = expr.substring(5, expr.length() - 1);
            String[] p = inner.split(",");
            double amp = Double.parseDouble(p[0].trim());
            double t0 = p.length > 1 ? Double.parseDouble(p[1].trim()) : 0;
            return t >= t0 ? amp : 0;
        }
        if (expr.startsWith("sine(")) {
            String inner = expr.substring(5, expr.length() - 1);
            String[] p = inner.split(",");
            double amp = Double.parseDouble(p[0].trim());
            double f = p.length > 1 ? Double.parseDouble(p[1].trim()) : 1.0;
            return amp * Math.sin(2 * Math.PI * f * t);
        }
        if (expr.startsWith("const(")) {
            return Double.parseDouble(expr.substring(6, expr.length() - 1));
        }
        return Double.parseDouble(expr);
    }

    /* ----------------------- Plot ----------------------- */
    private static final class PlotPanel extends JPanel {
        private final List<ClosedLoopSimulator.Sample> data = new ArrayList<>();
        PlotPanel() { setPreferredSize(new Dimension(700, 360)); setBackground(Color.WHITE); }
        void setData(List<ClosedLoopSimulator.Sample> s) { data.clear(); data.addAll(s); repaint(); }
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            int W = getWidth(), H = getHeight(), m = 40;
            g.setColor(Color.LIGHT_GRAY);
            g.drawRect(m, m, W - 2 * m, H - 2 * m);
            if (data.isEmpty()) return;
            double tmax = data.get(data.size() - 1).t;
            double ymin = 0, ymax = 0;
            for (var s : data) {
                ymin = Math.min(ymin, Math.min(s.y, Math.min(s.sp, s.u)));
                ymax = Math.max(ymax, Math.max(s.y, Math.max(s.sp, s.u)));
            }
            double span = Math.max(1e-9, ymax - ymin);
            g.setColor(new Color(0x1f77b4));
            drawSeries(g, data, tmax, ymin, span, m, W, H, s -> s.sp);
            g.setColor(new Color(0xd62728));
            drawSeries(g, data, tmax, ymin, span, m, W, H, s -> s.y);
            g.setColor(new Color(0x2ca02c));
            drawSeries(g, data, tmax, ymin, span, m, W, H, s -> s.u);
            g.setColor(Color.BLACK);
            g.drawString("t [s]", W / 2, H - 8);
            g.drawString("SP / y / u", 8, 16);
        }
        private static void drawSeries(Graphics2D g, List<ClosedLoopSimulator.Sample> data,
                                       double tmax, double ymin, double span,
                                       int m, int W, int H,
                                       java.util.function.ToDoubleFunction<ClosedLoopSimulator.Sample> f) {
            int lastX = -1, lastY = -1;
            for (ClosedLoopSimulator.Sample s : data) {
                int x = (int) Math.round(m + (s.t / tmax) * (W - 2.0 * m));
                int y = (int) Math.round(H - m - (f.applyAsDouble(s) - ymin) / span * (H - 2.0 * m));
                if (lastX >= 0) g.drawLine(lastX, lastY, x, y);
                lastX = x; lastY = y;
            }
        }
    }
}