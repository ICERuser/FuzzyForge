/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.fuzzyforge.engine;
import com.fuzzyforge.model.*;
import com.fuzzyforge.model.Defuzzifier;

import java.util.Arrays;

public final class FuzzyEngine {

    public static final class Result {
        public double[] crispOutputs;
        public double[][] firingStrengths; // [rule][output]
        public double[] aggregatedMu;      // for single-output Mamdani, sampled over output universe
        public Result(int nOut) { crispOutputs = new double[nOut]; }
    }

    public static Result evaluate(FisProject p, double[] crispInputs) {
        if (crispInputs.length != p.getInputs().size())
            throw new IllegalArgumentException("Input count mismatch");

        int nRules = p.getRules().size();
        int nOut = p.getOutputs().size();
        Result r = new Result(nOut);
        r.firingStrengths = new double[nRules][nOut];

        if (p.getInferenceType() == InferenceType.MAMDANI) {
            evaluateMamdani(p, crispInputs, r);
        } else {
            evaluateTs(p, crispInputs, r);
        }
        return r;
    }

    private static void evaluateMamdani(FisProject p, double[] crispInputs, Result r) {
        int nOut = p.getOutputs().size();
        int N = Math.max(8, p.getDefuzzSamples());

        for (int o = 0; o < nOut; o++) {
            FuzzyVariable out = p.getOutputs().get(o);
            double[] mu = new double[N];
            double xmin = out.getMin(), xmax = out.getMax();
            double dx = (xmax - xmin) / (N - 1);

            for (int ri = 0; ri < p.getRules().size(); ri++) {
                Rule rule = p.getRules().get(ri);
                double fs = firingStrength(p, rule, crispInputs);
                if (fs <= 0) continue;
                fs *= rule.getWeight();
                r.firingStrengths[ri][o] = fs;

                MembershipFunction cmf = out.getMfs().get(rule.getConsequentIndex());
                for (int i = 0; i < N; i++) {
                    double x = xmin + i * dx;
                    double m = cmf.evaluate(x);
                    double imp = (p.getImplication() == ImplicationMethod.MIN)
                            ? Math.min(fs, m) : fs * m;
                    mu[i] = (p.getAggregation() == AggregationMethod.MAX)
                            ? Math.max(mu[i], imp) : mu[i] + imp;
                }
            }
            r.aggregatedMu = mu; // last-output only; kept for single-output convenience
            r.crispOutputs[o] = Defuzzifier.defuzzify(p.getDefuzzMethod(), mu, xmin, xmax);
        }
    }

    private static void evaluateTs(FisProject p, double[] crispInputs, Result r) {
        double num = 0, den = 0;
        for (int ri = 0; ri < p.getRules().size(); ri++) {
            Rule rule = p.getRules().get(ri);
            double fs = firingStrength(p, rule, crispInputs) * rule.getWeight();
            r.firingStrengths[ri][0] = fs;
            if (fs <= 0) continue;
            double z;
            if (p.getTsOutputKind() == TsOutputKind.ZERO_ORDER) {
                MembershipFunction cmf = p.getOutputs().get(0).getMfs().get(rule.getConsequentIndex());
                z = cmf.getParams()[0];
            } else {
                double[] c = rule.getTsLinearCoeffs();
                if (c == null || c.length != crispInputs.length + 1) continue;
                z = c[c.length - 1];
                for (int i = 0; i < crispInputs.length; i++) z += c[i] * crispInputs[i];
            }
            num += fs * z;
            den += fs;
        }
        r.crispOutputs[0] = den == 0 ? 0 : num / den;
    }

    private static double firingStrength(FisProject p, Rule rule, double[] crispInputs) {
        int[] idx = rule.getAntecedentMfIndex();
        if (idx == null || idx.length == 0) return 0;
        double acc = (rule.getConnective() == Connective.AND) ? 1.0 : 0.0;
        for (int i = 0; i < idx.length; i++) {
            int mi = idx[i];
            if (mi < 0) continue; // don't care
            double m = p.getInputs().get(i).getMfs().get(mi).evaluate(crispInputs[i]);
            if (rule.getConnective() == Connective.AND) acc = Math.min(acc, m);
            else acc = Math.max(acc, m);
        }
        return acc;
    }

    /** Build a 2D control surface for (inA, inB) -> first output, freezing other inputs at mid-range. */
    public static double[][] controlSurface(FisProject p, int inA, int inB, int samples) {
        if (p.getInputs().size() < 2) return new double[0][0];
        double[] mid = new double[p.getInputs().size()];
        for (int i = 0; i < mid.length; i++) {
            FuzzyVariable v = p.getInputs().get(i);
            mid[i] = 0.5 * (v.getMin() + v.getMax());
        }
        double[][] grid = new double[samples][samples];
        FuzzyVariable va = p.getInputs().get(inA);
        FuzzyVariable vb = p.getInputs().get(inB);
        for (int i = 0; i < samples; i++) {
            double xa = va.getMin() + i * (va.getMax() - va.getMin()) / (samples - 1);
            for (int j = 0; j < samples; j++) {
                double xb = vb.getMin() + j * (vb.getMax() - vb.getMin()) / (samples - 1);
                double[] x = Arrays.copyOf(mid, mid.length);
                x[inA] = xa; x[inB] = xb;
                grid[i][j] = evaluate(p, x).crispOutputs[0];
            }
        }
        return grid;
    }
}