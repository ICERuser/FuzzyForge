package com.fuzzyforge.ui;

import com.fuzzyforge.model.FuzzyVariable;
import com.fuzzyforge.model.MFType;
import com.fuzzyforge.model.MembershipFunction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/** Overlapping MF plots with draggable control points. */
public final class MFEditorCanvas extends JPanel {

    private static final Color[] PALETTE = {
            new Color(0x1f77b4), new Color(0xff7f0e), new Color(0x2ca02c),
            new Color(0xd62728), new Color(0x9467bd), new Color(0x8c564b),
            new Color(0xe377c2), new Color(0x17becf)
    };
    private static final int M = 32;

    private final FuzzyVariable variable;
    private final Runnable onChange;
    private int dragMf = -1, dragParam = -1;

    public MFEditorCanvas(FuzzyVariable variable, Runnable onChange) {
        this.variable = variable;
        this.onChange = onChange;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(620, 260));
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { begin(e); }
            @Override public void mouseReleased(MouseEvent e) { dragMf = dragParam = -1; }
            @Override public void mouseDragged(MouseEvent e) { drag(e); }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private record Handle(int param, double x, double y) {}

    private List<Handle> handles(MembershipFunction mf) {
        List<Handle> hs = new ArrayList<>();
        double[] q = mf.getParams();
        switch (mf.getType()) {
            case TRIANGULAR, TRAPEZOIDAL -> {
                for (int i = 0; i < q.length; i++) hs.add(new Handle(i, q[i], mf.evaluate(q[i])));
            }
            case GAUSSIAN -> {
                if (q.length >= 2) {
                    hs.add(new Handle(1, q[1], 1.0));
                    hs.add(new Handle(0, q[1] + q[0], Math.exp(-0.5)));
                }
            }
            case SINGLETON -> { if (q.length >= 1) hs.add(new Handle(0, q[0], 1.0)); }
        }
        return hs;
    }

    private int toPx(double x, int w) {
        double lo = variable.getMin(), hi = variable.getMax();
        if (hi <= lo) return M;
        return (int) Math.round(M + (x - lo) / (hi - lo) * (w - 2.0 * M));
    }

    private int toPy(double mu, int h) {
        return (int) Math.round(h - M - Math.max(0, Math.min(1, mu)) * (h - 2.0 * M));
    }

    private double toX(int px, int w) {
        double lo = variable.getMin(), hi = variable.getMax();
        return lo + (px - M) * (hi - lo) / Math.max(1.0, w - 2.0 * M);
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setColor(new Color(250, 250, 250));
        g.fillRect(M, M, w - 2 * M, h - 2 * M);
        g.setColor(new Color(230, 230, 230));
        for (int i = 1; i < 4; i++) {
            int y = M + i * (h - 2 * M) / 4;
            g.drawLine(M, y, w - M, y);
        }
        g.setColor(Color.GRAY);
        g.drawRect(M, M, w - 2 * M, h - 2 * M);
        g.setColor(Color.DARK_GRAY);
        g.setFont(getFont().deriveFont(10f));
        g.drawString(String.format("%.3g", variable.getMin()), M, h - M + 14);
        g.drawString(String.format("%.3g", variable.getMax()), w - M - 34, h - M + 14);
        g.drawString("1.0", 6, M + 6);
        g.drawString("0.0", 6, h - M + 4);
        g.drawString(variable.getName() + (variable.isOutput() ? " (output)" : " (input)"), M + 4, M - 6);

        int samples = Math.max(64, w);
        List<MembershipFunction> mfs = variable.getMfs();
        for (int k = 0; k < mfs.size(); k++) {
            MembershipFunction mf = mfs.get(k);
            Color c = PALETTE[k % PALETTE.length];
            Path2D line = new Path2D.Double();
            Path2D fill = new Path2D.Double();
            fill.moveTo(M, h - M);
            for (int i = 0; i <= samples; i++) {
                double x = toX(M + i * (w - 2 * M) / samples, w);
                double mu = mf.evaluate(x);
                int px = toPx(x, w), py = toPy(mu, h);
                if (i == 0) line.moveTo(px, py); else line.lineTo(px, py);
                fill.lineTo(px, py);
            }
            fill.lineTo(w - M, h - M);
            fill.closePath();
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 45));
            g.fill(fill);
            g.setColor(c);
            g.setStroke(new BasicStroke(2f));
            g.draw(line);
            g.drawString(mf.getLabel(), toPx(mf.center(), w) - 6, M + 12 + (k % 3) * 12);

            g.setColor(Color.BLACK);
            for (Handle hd : handles(mf)) {
                int px = toPx(hd.x(), w), py = toPy(hd.y(), h);
                g.fillOval(px - 3, py - 3, 7, 7);
            }
        }
    }

    private void begin(MouseEvent e) {
        List<MembershipFunction> mfs = variable.getMfs();
        for (int k = 0; k < mfs.size(); k++) {
            for (Handle hd : handles(mfs.get(k))) {
                int px = toPx(hd.x(), getWidth()), py = toPy(hd.y(), getHeight());
                if (Math.hypot(e.getX() - px, e.getY() - py) < 8) {
                    dragMf = k;
                    dragParam = hd.param();
                    return;
                }
            }
        }
        dragMf = dragParam = -1;
    }

    private void drag(MouseEvent e) {
        if (dragMf < 0 || dragMf >= variable.getMfs().size()) return;
        MembershipFunction mf = variable.getMfs().get(dragMf);
        double[] q = mf.getParams().clone();
        if (dragParam >= q.length) return;
        double x = variable.clamp(toX(e.getX(), getWidth()));

        if (mf.getType() == MFType.GAUSSIAN) {
            if (dragParam == 1) q[1] = x;
            else q[0] = Math.max(1e-6, Math.abs(x - q[1]));
        } else {
            q[dragParam] = x;
            if (mf.getType() == MFType.TRIANGULAR || mf.getType() == MFType.TRAPEZOIDAL)
                for (int i = 1; i < q.length; i++) if (q[i] < q[i - 1]) q[i] = q[i - 1];
        }
        mf.setParams(q);
        repaint();
        if (onChange != null) onChange.run();
    }
}