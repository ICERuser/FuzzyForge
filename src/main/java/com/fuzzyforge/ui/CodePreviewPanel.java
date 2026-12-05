package com.fuzzyforge.ui;

import com.fuzzyforge.codegen.CodeBundle;
import com.fuzzyforge.codegen.FreeRTOSCodeGenerator;
import com.fuzzyforge.model.FisProject;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class CodePreviewPanel extends JPanel {
    private final FisProject project;
    private final JTextArea code = new JTextArea();
    private final JTextArea lineNumbers = new JTextArea("1");
    private final JLabel status = new JLabel(" ");

    public CodePreviewPanel(FisProject project) {
        super(new BorderLayout());
        this.project = project;
        code.setEditable(false);
        code.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        lineNumbers.setEditable(false);
        lineNumbers.setFont(code.getFont());
        lineNumbers.setBackground(new Color(240, 240, 240));
        lineNumbers.setForeground(Color.GRAY);

        code.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateLines(); }
            @Override public void removeUpdate(DocumentEvent e) { updateLines(); }
            @Override public void changedUpdate(DocumentEvent e) { updateLines(); }
        });

        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(46, 0));
        left.add(new JScrollPane(lineNumbers), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, new JScrollPane(code));
        split.setDividerLocation(46);
        add(split, BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton gen = new JButton("Generate");
        gen.addActionListener(e -> generate());
        JButton copy = new JButton("Copy");
        copy.addActionListener(e -> {
            code.selectAll();
            code.copy();
            code.setCaretPosition(0);
        });
        JButton export = new JButton("Export sketch folder…");
        export.addActionListener(e -> exportSketch());
        top.add(gen); top.add(copy); top.add(export);
        add(top, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);
    }

    private void updateLines() {
        int lines = code.getDocument().getDefaultRootElement().getElementCount();
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lines; i++) sb.append(i).append('\n');
        lineNumbers.setText(sb.toString());
    }

    public void generate() {
        try {
            FreeRTOSCodeGenerator gen = new FreeRTOSCodeGenerator();
            CodeBundle b = gen.generate(project);
            code.setText(b.inoSource);
            code.setCaretPosition(0);
            status.setText("Generated " + b.sketchName + " (" + b.inoSource.length() + " chars)");
        } catch (Exception ex) {
            SwingUtil.error(this, ex.getMessage());
        }
    }

    private void exportSketch() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File dir = fc.getSelectedFile();
        try {
            FreeRTOSCodeGenerator gen = new FreeRTOSCodeGenerator();
            CodeBundle b = gen.generate(project);
            File sketchDir = new File(dir, b.sketchName);
            sketchDir.mkdirs();
            Files.writeString(new File(sketchDir, b.sketchName + ".ino").toPath(), b.inoSource);
            Files.writeString(new File(sketchDir, "README.md").toPath(), b.readme);
            status.setText("Exported to " + sketchDir.getAbsolutePath());
        } catch (IOException ex) {
            SwingUtil.error(this, ex.getMessage());
        }
    }
}