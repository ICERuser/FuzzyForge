/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.sim;



import com.fuzzyforge.engine.FuzzyEngine;
import com.fuzzyforge.model.FisProject;
import com.fuzzyforge.model.Defuzzifier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import com.fuzzyforge.engine.FuzzyEngine;

import com.fuzzyforge.engine.FuzzyEngine;

import com.fuzzyforge.engine.FuzzyEngine;

public final class ClosedLoopSimulator {

    public static final class Sample {
        public final double t, sp, y, u;
        public Sample(double t, double sp, double y, double u) {
            this.t = t; this.sp = sp; this.y = y; this.u = u;
        }
    }

    public static List<Sample> run(FisProject p, Plant plant,
                                   DoubleUnaryOperator setpoint,
                                   double duration, double dt) {
        plant.reset();
        List<Sample> out = new ArrayList<>();
        int steps = (int) Math.ceil(duration / dt);
        double t = 0;
        for (int k = 0; k < steps; k++) {
            double sp = setpoint.applyAsDouble(t);
            // For a single-input error-driven controller we feed [e] (or [e, de] if 2 inputs).
            double y = k == 0 ? 0 : out.get(out.size() - 1).y;
            double e = sp - y;
            double[] crisp;
            if (p.getInputs().size() == 1) {
                crisp = new double[]{e};
            } else if (p.getInputs().size() == 2) {
                double ePrev = out.isEmpty() ? e : (out.get(out.size() - 1).sp - out.get(out.size() - 1).y);
                crisp = new double[]{e, (e - ePrev) / dt};
            } else {
                crisp = new double[p.getInputs().size()];
                crisp[0] = e;
            }
            FuzzyEngine.Result r = FuzzyEngine.evaluate(p, crisp);
            double u = r.crispOutputs[0];
            double yNext = plant.step(u);
            out.add(new Sample(t, sp, yNext, u));
            t += dt;
        }
        return out;
    }
}