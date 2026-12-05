package com.fuzzyforge.ui;

import com.fuzzyforge.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class MainFrame extends JFrame {
    private final FisProject project = new FisProject();
    private final ControlSurfacePanel surface = new ControlSurfacePanel(project);
    private final CodePreviewPanel codePanel = new CodePreviewPanel(project);

    public MainFrame() {
        super("FuzzyForge — Mamdani / Takagi-Sugeno FIS Designer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1280, 820));

        // Seed a tiny example project so the UI is not empty on first run.
        seedExample();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inputs",  new VariableEditorPanel(project, true,  this::refreshAll));
        tabs.addTab("Outputs", new VariableEditorPanel(project, false, this::refreshAll));
        tabs.addTab("Rules",   new RuleEditorPanel(project));
        tabs.addTab("Surface", surface);
        tabs.addTab("Simulator", new SimulatorPanel(project));
        tabs.addTab("HIL Telemetry", new TelemetryPanel());
        tabs.addTab("Hardware", new HardwareSettingsPanel(project));
        tabs.addTab("Code", codePanel);

        // Inference settings bar
        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<InferenceType> inf = new JComboBox<>(InferenceType.values());
        inf.setSelectedItem(project.getInferenceType());
        inf.addActionListener(e -> {
            project.setInferenceType((InferenceType) inf.getSelectedItem());
            refreshAll();
        });
        JComboBox<ImplicationMethod> impl = new JComboBox<>(ImplicationMethod.values());
        impl.addActionListener(e -> project.setImplication((ImplicationMethod) impl.getSelectedItem()));
        JComboBox<AggregationMethod> agg = new JComboBox<>(AggregationMethod.values());
        agg.addActionListener(e -> project.setAggregation((AggregationMethod) agg.getSelectedItem()));
        JComboBox<DefuzzMethod> defuzz = new JComboBox<>(DefuzzMethod.values());
        defuzz.addActionListener(e -> project.setDefuzzMethod((DefuzzMethod) defuzz.getSelectedItem()));
        JComboBox<TsOutputKind> tsKind = new JComboBox<>(TsOutputKind.values());
        tsKind.addActionListener(e -> project.setTsOutputKind((TsOutputKind) tsKind.getSelectedItem()));

        settings.add(new JLabel("Inference")); settings.add(inf);
        settings.add(new JLabel("Implication")); settings.add(impl);
        settings.add(new JLabel("Aggregation")); settings.add(agg);
        settings.add(new JLabel("Defuzz")); settings.add(defuzz);
        settings.add(new JLabel("TS kind")); settings.add(tsKind);

        add(settings, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save JSON…");
        save.addActionListener(e -> saveJson());
        JMenuItem load = new JMenuItem("Load JSON…");
        load.addActionListener(e -> loadJson());
        JMenuItem fcl = new JMenuItem("Export FCL…");
        fcl.addActionListener(e -> exportFcl());
        file.add(save); file.add(load); file.addSeparator(); file.add(fcl);
        mb.add(file);
        setJMenuBar(mb);

        pack();
        setLocationRelativeTo(null);
    }

    private void refreshAll() {
        surface.refresh();
    }

    private void seedExample() {
        FuzzyVariable e = new FuzzyVariable("error", -1, 1, false);
        e.addMf(new MembershipFunction("NB", MFType.TRAPEZOIDAL, -1, -1, -0.7, -0.3));
        e.addMf(new MembershipFunction("Z",  MFType.TRIANGULAR,  -0.5, 0, 0.5));
        e.addMf(new MembershipFunction("PB", MFType.TRAPEZOIDAL, 0.3, 0.7, 1, 1));
        project.getInputs().add(e);

        FuzzyVariable de = new FuzzyVariable("d_error", -1, 1, false);
        de.addMf(new MembershipFunction("N", MFType.TRIANGULAR, -1, -0.5, 0));
        de.addMf(new MembershipFunction("Z", MFType.TRIANGULAR, -0.5, 0, 0.5));
        de.addMf(new MembershipFunction("P", MFType.TRIANGULAR, 0, 0.5, 1));
        project.getInputs().add(de);

        FuzzyVariable u = new FuzzyVariable("output", -1, 1, true);
        u.addMf(new MembershipFunction("NB", MFType.TRAPEZOIDAL, -1, -1, -0.7, -0.3));
        u.addMf(new MembershipFunction("Z",  MFType.TRIANGULAR,  -0.5, 0, 0.5));
        u.addMf(new MembershipFunction("PB", MFType.TRAPEZOIDAL, 0.3, 0.7, 1, 1));
        project.getOutputs().add(u);

        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                project.getRules().add(new Rule(new int[]{i, j}, (i + j) / 2));
    }

    private void saveJson() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".json")) f = new File(f.getAbsolutePath() + ".json");
        try {
            Gson g = new GsonBuilder().setPrettyPrinting().create();
            Files.writeString(f.toPath(), g.toJson(project));
        } catch (IOException ex) { SwingUtil.error(this, ex.getMessage()); }
    }

    private void loadJson() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String s = Files.readString(fc.getSelectedFile().toPath());
            FisProject loaded = new Gson().fromJson(s, FisProject.class);
            project.getInputs().clear();  project.getInputs().addAll(loaded.getInputs());
            project.getOutputs().clear(); project.getOutputs().addAll(loaded.getOutputs());
            project.getRules().clear();   project.getRules().addAll(loaded.getRules());
            project.setInferenceType(loaded.getInferenceType());
            project.setImplication(loaded.getImplication());
            project.setAggregation(loaded.getAggregation());
            project.setDefuzzMethod(loaded.getDefuzzMethod());
            project.setTsOutputKind(loaded.getTsOutputKind());
            project.setName(loaded.getName());
            refreshAll();
        } catch (IOException ex) { SwingUtil.error(this, ex.getMessage()); }
    }

    private void exportFcl() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".fcl")) f = new File(f.getAbsolutePath() + ".fcl");
        try {
            Files.writeString(f.toPath(), FclExporter.export(project));
        } catch (IOException ex) { SwingUtil.error(this, ex.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}