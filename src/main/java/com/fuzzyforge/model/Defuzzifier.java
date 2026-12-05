/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.model;

import com.fuzzyforge.model.DefuzzMethod;

public final class Defuzzifier {

    /** Discrete centroid over a precomputed aggregated μ(x) array. */
    public static double centroid(double[] mu, double xmin, double xmax) {
        double num = 0, den = 0;
        double dx = (xmax - xmin) / (mu.length - 1);
        for (int i = 0; i < mu.length; i++) {
            double x = xmin + i * dx;
            num += x * mu[i];
            den += mu[i];
        }
        return den == 0 ? (xmin + xmax) * 0.5 : num / den;
    }

    public static double bisector(double[] mu, double xmin, double xmax) {
        double total = 0;
        for (double v : mu) total += v;
        double half = total * 0.5;
        double acc = 0;
        for (int i = 0; i < mu.length; i++) {
            acc += mu[i];
            if (acc >= half) {
                double dx = (xmax - xmin) / (mu.length - 1);
                return xmin + i * dx;
            }
        }
        return (xmin + xmax) * 0.5;
    }

    /** Mean of Maximum */
    public static double mom(double[] mu, double xmin, double xmax) {
        double max = -1;
        for (double v : mu) if (v > max) max = v;
        double sum = 0; int n = 0;
        double dx = (xmax - xmin) / (mu.length - 1);
        for (int i = 0; i < mu.length; i++) {
            if (Math.abs(mu[i] - max) < 1e-9) { sum += xmin + i * dx; n++; }
        }
        return n == 0 ? (xmin + xmax) * 0.5 : sum / n;
    }

    /** Smallest of Maximum */
    public static double som(double[] mu, double xmin, double xmax) {
        double max = -1; int idx = 0;
        for (int i = 0; i < mu.length; i++) if (mu[i] > max) { max = mu[i]; idx = i; }
        double dx = (xmax - xmin) / (mu.length - 1);
        return xmin + idx * dx;
    }

    /** Largest of Maximum */
    public static double lom(double[] mu, double xmin, double xmax) {
        double max = -1; int idx = 0;
        for (int i = 0; i < mu.length; i++) if (mu[i] >= max) { max = mu[i]; idx = i; }
        double dx = (xmax - xmin) / (mu.length - 1);
        return xmin + idx * dx;
    }

    public static double defuzzify(DefuzzMethod m, double[] mu, double xmin, double xmax) {
        return switch (m) {
            case CENTROID -> centroid(mu, xmin, xmax);
            case BISECTOR -> bisector(mu, xmin, xmax);
            case MOM -> mom(mu, xmin, xmax);
            case SOM -> som(mu, xmin, xmax);
            case LOM -> lom(mu, xmin, xmax);
        };
    }
}