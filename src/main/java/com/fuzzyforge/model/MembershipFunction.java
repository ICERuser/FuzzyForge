package com.fuzzyforge.model;

import java.util.Arrays;

public final class MembershipFunction {

    private String label = "MF";
    private MFType type = MFType.TRIANGULAR;
    private double[] params = {0.0, 0.5, 1.0};

    public MembershipFunction() {}

    public MembershipFunction(String label, MFType type, double... params) {
        this.label = label;
        this.type = type;
        this.params = Arrays.copyOf(params, params.length);
    }

    public static int paramCount(MFType t) {
        return switch (t) {
            case TRIANGULAR -> 3;
            case TRAPEZOIDAL -> 4;
            case GAUSSIAN -> 2;
            case SINGLETON -> 1;
        };
    }

    public static double[] defaultParams(MFType t, double lo, double hi) {
        double mid = 0.5 * (lo + hi);
        double span = hi - lo;
        return switch (t) {
            case TRIANGULAR -> new double[]{lo, mid, hi};
            case TRAPEZOIDAL -> new double[]{lo, lo + 0.25 * span, lo + 0.75 * span, hi};
            case GAUSSIAN -> new double[]{Math.max(1e-6, span / 6.0), mid};
            case SINGLETON -> new double[]{mid};
        };
    }

    public double evaluate(double x) {
        return switch (type) {
            case TRIANGULAR -> params.length >= 3 ? triangular(x, params[0], params[1], params[2]) : 0.0;
            case TRAPEZOIDAL -> params.length >= 4 ? trapezoidal(x, params[0], params[1], params[2], params[3]) : 0.0;
            case GAUSSIAN -> params.length >= 2 ? gaussian(x, params[0], params[1]) : 0.0;
            case SINGLETON -> params.length >= 1 && Math.abs(x - params[0]) < 1e-9 ? 1.0 : 0.0;
        };
    }

    private static double clamp01(double v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }

    private static double triangular(double x, double a, double b, double c) {
        double left = (b > a) ? (x - a) / (b - a) : (x >= b ? 1.0 : 0.0);
        double right = (c > b) ? (c - x) / (c - b) : (x <= b ? 1.0 : 0.0);
        return clamp01(Math.min(left, right));
    }

    private static double trapezoidal(double x, double a, double b, double c, double d) {
        double up = (b > a) ? (x - a) / (b - a) : (x >= b ? 1.0 : 0.0);
        double down = (d > c) ? (d - x) / (d - c) : (x <= c ? 1.0 : 0.0);
        return clamp01(Math.min(up, down));
    }

    private static double gaussian(double x, double sigma, double center) {
        if (sigma <= 0) return 0.0;
        double z = (x - center) / sigma;
        return Math.exp(-0.5 * z * z);
    }

    public double center() {
        return switch (type) {
            case TRIANGULAR -> params[1];
            case TRAPEZOIDAL -> 0.5 * (params[1] + params[2]);
            case GAUSSIAN, SINGLETON -> params[type == MFType.GAUSSIAN ? 1 : 0];
        };
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public MFType getType() { return type; }
    public void setType(MFType type) { this.type = type; }
    public double[] getParams() { return params; }
    public void setParams(double[] params) { this.params = Arrays.copyOf(params, params.length); }
    public MembershipFunction copy() { return new MembershipFunction(label, type, params); }

    @Override public String toString() { return label; }
}