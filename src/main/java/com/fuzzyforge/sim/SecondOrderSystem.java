/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.sim;

/** Discretized 2nd order via Tustin: G(s)=K*wn^2/(s^2+2*zeta*wn*s+wn^2). */
public final class SecondOrderSystem implements Plant {
    private final double K, wn, zeta, dt;
    private double y1, y2, u1, u2;
    private final double b0, b1, b2, a1, a2;

    public SecondOrderSystem(double K, double wn, double zeta, double dt) {
        this.K = K; this.wn = wn; this.zeta = zeta; this.dt = dt;
        double D = 4 + 4 * zeta * wn * dt + wn * wn * dt * dt;
        b0 = 4 * K * wn * wn / D;
        b1 = 2 * b0;
        b2 = b0;
        a1 = (2 * wn * wn * dt * dt - 8) / D;
        a2 = (4 - 4 * zeta * wn * dt + wn * wn * dt * dt) / D;
    }

    @Override public double step(double u) {
        double y = b0 * u + b1 * u1 + b2 * u2 - a1 * y1 - a2 * y2;
        u2 = u1; u1 = u;
        y2 = y1; y1 = y;
        return y;
    }
    @Override public void reset() { y1 = y2 = u1 = u2 = 0; }
    @Override public String describe() {
        return String.format("SOS K=%.3f wn=%.3f zeta=%.3f dt=%.3f", K, wn, zeta, dt);
    }
}