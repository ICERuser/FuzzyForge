/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.sim;

/** Discrete first-order lag: y[k] = a*y[k-1] + b*u[k-1], a = exp(-dt/tau), b = K*(1-a). */
public final class FirstOrderLag implements Plant {
    private final double K, tau, dt;
    private final double a, b;
    private double y;

    public FirstOrderLag(double K, double tau, double dt) {
        this.K = K; this.tau = tau; this.dt = dt;
        this.a = Math.exp(-dt / tau);
        this.b = K * (1 - a);
    }

    @Override public double step(double u) {
        y = a * y + b * u;
        return y;
    }
    @Override public void reset() { y = 0; }
    @Override public String describe() {
        return String.format("FOL K=%.3f tau=%.3f dt=%.3f", K, tau, dt);
    }
}