package com.fuzzyforge.ui;

import com.fuzzyforge.model.*;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Collectors;

public final class RuleEditorPanel extends JPanel {
    private final FisProject project;
    private final AbstractTableModel model;
    private final JTable table;

    public RuleEditorPanel(FisProject project) {
        super(new BorderLayout());
        this.project = project;

        model = new AbstractTableModel() {
            @Override public int getRowCount() { return project.getRules().size(); }
            @Override public int getColumnCount() {
                return project.getInputs().size() + 2 /* connective, weight */ + project.getOutputs().size();
            }
            @Override public String getColumnName(int c) {
                int nIn = project.getInputs().size();
                int nOut = project.getOutputs().size();
                if (c < nIn) return project.getInputs().get(c).getName();
                if (c == nIn) return "Conn";
                if (c == nIn + 1) return "Weight";
                return project.getOutputs().get(c - nIn - 2).getName();
            }
            @Override public boolean isCellEditable(int r, int c) { return true; }
            @Override public Class<?> getColumnClass(int c) {
                int nIn = project.getInputs().size();
                if (c == nIn) return String.class;
                if (c == nIn + 1) return Double.class;
                return String.class;
            }
            @Override public Object getValueAt(int r, int c) {
                Rule rule = project.getRules().get(r);
                int nIn = project.getInputs().size();
                int nOut = project.getOutputs().size();
                if (c < nIn) {
                    int[] a = rule.getAntecedentMfIndex();
                    int mi = (a != null && c < a.length) ? a[c] : -1;
                    if (mi < 0) return "*";
                    return project.getInputs().get(c).getMfs().get(mi).getLabel();
                }
                if (c == nIn) return rule.getConnective().name();
                if (c == nIn + 1) return rule.getWeight();
                int oc = c - nIn - 2;
                if (oc >= nOut) return "";
                int ci = rule.getConsequentIndex();
                return project.getOutputs().get(oc).getMfs().get(ci).getLabel();
            }
            @Override public void setValueAt(Object val, int r, int c) {
                Rule rule = project.getRules().get(r);
                int nIn = project.getInputs().size();
                int nOut = project.getOutputs().size();
                if (c < nIn) {
                    String s = val.toString().trim();
                    int[] a = rule.getAntecedentMfIndex();
                    if (a == null || a.length != nIn) a = new int[nIn];
                    if (s.equals("*")) a[c] = -1;
                    else {
                        FuzzyVariable v = project.getInputs().get(c);
                        int idx = 0;
                        for (int k = 0; k < v.getMfs().size(); k++)
                            if (v.getMfs().get(k).getLabel().equalsIgnoreCase(s)) { idx = k; break; }
                        a[c] = idx;
                    }
                    rule.setAntecedentMfIndex(a);
                } else if (c == nIn) {
                    rule.setConnective(Connective.valueOf(val.toString().toUpperCase()));
                } else if (c == nIn + 1) {
                    rule.setWeight(((Number) val).doubleValue());
                } else {
                    int oc = c - nIn - 2;
                    if (oc < nOut) {
                        FuzzyVariable v = project.getOutputs().get(oc);
                        int idx = 0;
                        for (int k = 0; k < v.getMfs().size(); k++)
                            if (v.getMfs().get(k).getLabel().equalsIgnoreCase(val.toString())) { idx = k; break; }
                        rule.setConsequentIndex(idx);
                    }
                }
                fireTableDataChanged();
            }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton add = new JButton("+ Rule");
        JButton del = new JButton("− Rule");
        add.addActionListener(e -> {
            int nIn = project.getInputs().size();
            int[] a = new int[nIn];
            Arrays.fill(a, 0);
            Rule r = new Rule(a, 0);
            project.getRules().add(r);
            model.fireTableDataChanged();
        });
        del.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) { project.getRules().remove(r); model.fireTableDataChanged(); }
        });
        add(SwingUtil.row(add, del), BorderLayout.SOUTH);
    }
}