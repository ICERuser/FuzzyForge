/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.ui;

import com.fuzzyforge.engine.FuzzyEngine;
import com.fuzzyforge.model.FisProject;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public final class ControlSurfacePanel extends JPanel {
    private final FisProject project;
    private int inA = 0, inB = 1, samples = 64;

    public ControlSurfacePanel(FisProject project) {
        this.project = project;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(520, 520));
    }

    public void refresh() { repaint(); }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int W = getWidth(), H = getHeight();
        if (project.getInputs().size() < 2 || project.getOutputs().isEmpty()) {
            g.drawString("Need ≥2 inputs and 1 output", 20, 30);
            return;
        }
        double[][] grid = FuzzyEngine.controlSurface(project, inA, inB, samples);
        BufferedImage img = new BufferedImage(samples, samples, BufferedImage.TYPE_INT_RGB);
        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
        for (double[] row : grid) for (double v : row) { if (v < min) min = v; if (v > max) max = v; }
        double span = Math.max(1e-9, max - min);
        for (int i = 0; i < samples; i++) {
            for (int j = 0; j < samples; j++) {
                double t = (grid[i][j] - min) / span;
                img.setRGB(i, samples - 1 - j, heatColor(t).getRGB());
            }
        }
        g.drawImage(img, 40, 20, W - 60, H - 60, null);

        g.setColor(Color.BLACK);
        g.drawString(project.getInputs().get(inA).getName(), W / 2 - 30, H - 10);
        g.drawString(project.getInputs().get(inB).getName(), 4, H / 2);
        g.drawString(String.format("min=%.3f  max=%.3f", min, max), W - 180, 14);
    }

    private static Color heatColor(double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (255 * Math.min(1, 1.5 * t));
        int g = (int) (255 * Math.min(1, 1.5 * (1 - Math.abs(2 * t - 1))));
        int b = (int) (255 * Math.min(1, 1.5 * (1 - t)));
        return new Color(r, g, b);
    }
}