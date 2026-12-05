/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.ui;



import com.fuzzyforge.model.*;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;

import com.fuzzyforge.ui.SwingUtil;

public final class VariableEditorPanel extends JPanel {
    private final FisProject project;
    private final JList<FuzzyVariable> list = new JList<>();
    private final DefaultListModel<FuzzyVariable> listModel = new DefaultListModel<>();
    private final JPanel right;
    private final Runnable onChange;

    public VariableEditorPanel(FisProject project, boolean showInputs, Runnable onChange) {
        super(new BorderLayout());
        this.right = new JPanel(new BorderLayout());
        this.project = project;
        this.onChange = onChange;
        List<FuzzyVariable> vars = showInputs ? project.getInputs() : project.getOutputs();

        rebuildListModel(vars);
        list.setModel(listModel);
        list.addListSelectionListener(e -> refreshRight());

        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(180, 0));
        left.add(new JScrollPane(list), BorderLayout.CENTER);

        JButton add = new JButton("+");
        JButton del = new JButton("−");
        add.addActionListener(e -> {
            FuzzyVariable v = new FuzzyVariable("var" + (vars.size() + 1), 0, 1, !showInputs);
            vars.add(v);
            rebuildListModel(vars);
            fireChange();
        });
        del.addActionListener(e -> {
            int idx = list.getSelectedIndex();
            if (idx >= 0) { vars.remove(idx); rebuildListModel(vars); fireChange(); }
        });
        left.add(SwingUtil.row(add, del), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(180);
        add(split, BorderLayout.CENTER);
        refreshRight();
    }

    private void rebuildListModel(List<FuzzyVariable> vars) {
        listModel.clear();
        for (FuzzyVariable v : vars) listModel.addElement(v);
    }

    private void refreshRight() {
        right.removeAll();
        FuzzyVariable v = list.getSelectedValue();
        if (v == null) { right.revalidate(); right.repaint(); return; }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField name = new JTextField(v.getName(), 10);
        JSpinner min = SwingUtil.doubleSpinner(v.getMin(), -1e6, 1e6, 0.1);
        JSpinner max = SwingUtil.doubleSpinner(v.getMax(), -1e6, 1e6, 0.1);
        name.addActionListener(e -> { v.setName(name.getText()); fireChange(); });
        min.addChangeListener(e -> { v.setMin(((Number) min.getValue()).doubleValue()); fireChange(); });
        max.addChangeListener(e -> { v.setMax(((Number) max.getValue()).doubleValue()); fireChange(); });
        top.add(new JLabel("Name")); top.add(name);
        top.add(new JLabel("Min")); top.add(min);
        top.add(new JLabel("Max")); top.add(max);
        right.add(top, BorderLayout.NORTH);

        MFEditorCanvas canvas = new MFEditorCanvas(v, this::fireChange);
        right.add(canvas, BorderLayout.CENTER);

        // MF table
        String[] cols = {"Label", "Type", "Params"};
        AbstractTableModel tm = new AbstractTableModel() {
            @Override public int getRowCount() { return v.getMfs().size(); }
            @Override public int getColumnCount() { return cols.length; }
            @Override public String getColumnName(int c) { return cols[c]; }
            @Override public boolean isCellEditable(int r, int c) { return true; }
            @Override public Object getValueAt(int r, int c) {
                MembershipFunction mf = v.getMfs().get(r);
                return switch (c) {
                    case 0 -> mf.getLabel();
                    case 1 -> mf.getType();
                    case 2 -> java.util.Arrays.toString(mf.getParams());
                    default -> "";
                };
            }
            @Override public void setValueAt(Object val, int r, int c) {
                MembershipFunction mf = v.getMfs().get(r);
                if (c == 0) mf.setLabel((String) val);
                else if (c == 1) mf.setType(MFType.valueOf(val.toString()));
                else {
                    String s = val.toString().replaceAll("[^\\d.eE+-]", " ").trim();
                    String[] parts = s.split("\\s+");
                    double[] p = new double[parts.length];
                    for (int i = 0; i < parts.length; i++) p[i] = Double.parseDouble(parts[i]);
                    mf.setParams(p);
                }
                fireChange();
            }
        };
        JTable table = new JTable(tm);
        table.setPreferredScrollableViewportSize(new Dimension(400, 120));
        JButton addMf = new JButton("+ MF");
        JButton delMf = new JButton("− MF");
        addMf.addActionListener(e -> {
            v.addMf(new MembershipFunction("mf" + (v.getMfs().size() + 1), MFType.TRIANGULAR,
                    v.getMin(), (v.getMin() + v.getMax()) / 2, v.getMax()));
            tm.fireTableDataChanged(); canvas.repaint(); fireChange();
        });
        delMf.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) { v.removeMf(r); tm.fireTableDataChanged(); canvas.repaint(); fireChange(); }
        });
        JPanel south = new JPanel(new BorderLayout());
        south.add(SwingUtil.row(addMf, delMf), BorderLayout.NORTH);
        south.add(new JScrollPane(table), BorderLayout.CENTER);
        right.add(south, BorderLayout.SOUTH);

        right.revalidate(); right.repaint();
    }

    private void fireChange() { if (onChange != null) onChange.run(); }
}