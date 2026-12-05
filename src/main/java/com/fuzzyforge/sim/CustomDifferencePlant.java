/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.sim;

/** y[k] = sum(a_i y[k-i]) + sum(b_i u[k-i]); arrays given oldest-first (a[0]=y[k-1], b[0]=u[k]). */
public final class CustomDifferencePlant implements Plant {
    private final double[] a, b;
    private final double[] yHist, uHist;

    public CustomDifferencePlant(double[] a, double[] b) {
        this.a = a; this.b = b;
        yHist = new double[a.length];
        uHist = new double[b.length];
    }

    @Override public double step(double u) {
        double y = 0;
        for (int i = 0; i < a.length; i++) y += a[i] * yHist[i];
        for (int i = 0; i < b.length; i++) y += b[i] * uHist[i];
        // shift histories
        for (int i = yHist.length - 1; i > 0; i--) yHist[i] = yHist[i - 1];
        yHist[0] = y;
        for (int i = uHist.length - 1; i > 0; i--) uHist[i] = uHist[i - 1];
        uHist[0] = u;
        return y;
    }
    @Override public void reset() {
        java.util.Arrays.fill(yHist, 0);
        java.util.Arrays.fill(uHist, 0);
    }
    @Override public String describe() { return "Custom difference equation"; }
}