package com.fuzzyforge.ui;

import com.fuzzyforge.model.FisProject;
import com.fuzzyforge.model.HardwareConfig;

import javax.swing.*;
import java.awt.*;

public final class HardwareSettingsPanel extends JPanel {
    private final FisProject project;

    public HardwareSettingsPanel(FisProject project) {
        super(new GridLayout(0, 2, 6, 4));
        this.project = project;
        HardwareConfig h = project.getHardware();
        JComboBox<HardwareConfig.Target> target = new JComboBox<>(HardwareConfig.Target.values());
        target.setSelectedItem(h.getTarget());
        target.addActionListener(e -> { h.setTarget((HardwareConfig.Target) target.getSelectedItem()); });

        JSpinner spMs = SwingUtil.intSpinner(h.getSamplePeriodMs(), 1, 1000);
        spMs.addChangeListener(e -> h.setSamplePeriodMs(((Number) spMs.getValue()).intValue()));
        JSpinner cp = SwingUtil.intSpinner(h.getControlTaskPriority(), 0, 10);
        cp.addChangeListener(e -> h.setControlTaskPriority(((Number) cp.getValue()).intValue()));
        JSpinner serP = SwingUtil.intSpinner(h.getSerialTaskPriority(), 0, 10);
        serP.addChangeListener(e -> h.setSerialTaskPriority(((Number) serP.getValue()).intValue()));
        JSpinner cs = SwingUtil.intSpinner(h.getControlTaskStack(), 128, 8192);
        cs.addChangeListener(e -> h.setControlTaskStack(((Number) cs.getValue()).intValue()));
        JSpinner ss = SwingUtil.intSpinner(h.getSerialTaskStack(), 128, 8192);
        ss.addChangeListener(e -> h.setSerialTaskStack(((Number) ss.getValue()).intValue()));
        JSpinner qd = SwingUtil.intSpinner(h.getQueueDepth(), 1, 64);
        qd.addChangeListener(e -> h.setQueueDepth(((Number) qd.getValue()).intValue()));
        JSpinner baud = SwingUtil.intSpinner((int) h.getSerialBaud(), 9600, 3000000);
        baud.addChangeListener(e -> h.setSerialBaud(((Number) baud.getValue()).longValue()));
        JCheckBox fp = new JCheckBox("Fixed-point", h.isUseFixedPoint());
        fp.addActionListener(e -> h.setUseFixedPoint(fp.isSelected()));
        JSpinner fb = SwingUtil.intSpinner(h.getFixedPointFracBits(), 4, 24);
        fb.addChangeListener(e -> h.setFixedPointFracBits(((Number) fb.getValue()).intValue()));
        JCheckBox lut = new JCheckBox("Use MF LUTs", h.isUseLookupTable());
        lut.addActionListener(e -> h.setUseLookupTable(lut.isSelected()));
        JSpinner lutN = SwingUtil.intSpinner(h.getLutSizePerMf(), 16, 512);
        lutN.addChangeListener(e -> h.setLutSizePerMf(((Number) lutN.getValue()).intValue()));

        add(new JLabel("Target MCU")); add(target);
        add(new JLabel("Sample period (ms)")); add(spMs);
        add(new JLabel("Control task prio")); add(cp);
        add(new JLabel("Serial task prio")); add(serP);
        add(new JLabel("Control stack")); add(cs);
        add(new JLabel("Serial stack")); add(ss);
        add(new JLabel("Queue depth")); add(qd);
        add(new JLabel("Baud")); add(baud);
        add(fp); add(fb);
        add(lut); add(lutN);
    }
}