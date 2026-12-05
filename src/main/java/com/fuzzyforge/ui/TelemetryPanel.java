/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.ui;

import com.fuzzyforge.model.TelemetryFrame;
import com.fuzzyforge.serial.TelemetryClient;
import com.fuzzyforge.serial.TelemetryListener;
import com.fazecast.jSerialComm.SerialPort;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class TelemetryPanel extends JPanel {
    private final TelemetryClient client = new TelemetryClient();
    private final JComboBox<String> ports = new JComboBox<>();
    private final JTextField baud = new JTextField("115200", 6);
    private final JTextField spField = new JTextField("0.0", 6);
    private final JTextArea log = new JTextArea(8, 40);
    private final LivePlot plot = new LivePlot();
    private final List<double[]> ring = new ArrayList<>(); // [t, sp, y]
    private final int ringMax = 500;

    public TelemetryPanel() {
        super(new BorderLayout());
        setPreferredSize(new Dimension(700, 420));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Port")); top.add(ports);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshPorts());
        top.add(refresh);
        top.add(new JLabel("Baud")); top.add(baud);
        JButton open = new JButton("Open");
        JButton close = new JButton("Close");
        open.addActionListener(e -> openPort());
        close.addActionListener(e -> client.close());
        top.add(open); top.add(close);
        top.add(new JLabel("SP")); top.add(spField);
        JButton sendSp = new JButton("Send SP");
        sendSp.addActionListener(e -> {
            try { client.sendSetpoint(Double.parseDouble(spField.getText())); }
            catch (Exception ex) { SwingUtil.error(this, ex.getMessage()); }
        });
        top.add(sendSp);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, plot, new JScrollPane(log));
        split.setDividerLocation(260);
        add(split, BorderLayout.CENTER);

        client.addListener(new TelemetryListener() {
            @Override public void onFrame(TelemetryFrame f) {
                SwingUtilities.invokeLater(() -> {
                    ring.add(new double[]{f.timestampMs * 1e-3, f.setpoint, f.output});
                    if (ring.size() > ringMax) ring.remove(0);
                    plot.repaint();
                });
            }
            @Override public void onLog(String line) {
                SwingUtilities.invokeLater(() -> {
                    log.append(line + "\n");
                    if (log.getLineCount() > 500) {
                        try { log.getDocument().remove(0, log.getDocument().getLength() / 2); }
                        catch (Exception ignored) {}
                    }
                });
            }
            @Override public void onError(Throwable t) {
                SwingUtilities.invokeLater(() -> log.append("ERR: " + t + "\n"));
            }
        });
        refreshPorts();
    }

    private void refreshPorts() {
        ports.removeAllItems();
        for (SerialPort p : client.listPorts()) ports.addItem(p.getSystemPortName());
    }

    private void openPort() {
        try {
            String p = (String) ports.getSelectedItem();
            if (p == null) return;
            client.open(p, Long.parseLong(baud.getText()));
        } catch (Exception ex) {
            SwingUtil.error(this, ex.getMessage());
        }
    }

    private final class LivePlot extends JPanel {
        LivePlot() { setBackground(Color.WHITE); setPreferredSize(new Dimension(600, 240)); }
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            List<double[]> ring = TelemetryPanel.this.ring;
            int W = getWidth(), H = getHeight(), m = 30;
            g.setColor(Color.LIGHT_GRAY);
            g.drawRect(m, m, W - 2 * m, H - 2 * m);
            if (ring.isEmpty()) return;
            double tmin = ring.get(0)[0], tmax = ring.get(ring.size() - 1)[0];
            double ymin = 0, ymax = 0;
            for (double[] r : ring) { ymin = Math.min(ymin, Math.min(r[1], r[2])); ymax = Math.max(ymax, Math.max(r[1], r[2])); }
            double span = Math.max(1e-9, ymax - ymin);
            double tspan = Math.max(1e-9, tmax - tmin);
            g.setColor(new Color(0x1f77b4));
            int lx = -1, ly = -1;
            for (double[] r : ring) {
                int x = (int) Math.round(m + (r[0] - tmin) / tspan * (W - 2.0 * m));
                int y = (int) Math.round(H - m - (r[1] - ymin) / span * (H - 2.0 * m));
                if (lx >= 0) g.drawLine(lx, ly, x, y);
                lx = x; ly = y;
            }
            g.setColor(new Color(0xd62728));
            lx = ly = -1;
            for (double[] r : ring) {
                int x = (int) Math.round(m + (r[0] - tmin) / tspan * (W - 2.0 * m));
                int y = (int) Math.round(H - m - (r[2] - ymin) / span * (H - 2.0 * m));
                if (lx >= 0) g.drawLine(lx, ly, x, y);
                lx = x; ly = y;
            }
        }
    }
}