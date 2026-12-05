package com.fuzzyforge.engine;

import com.fuzzyforge.engine.FuzzyEngine;
import com.fuzzyforge.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FuzzyEngineTest {

    private static FisProject tipper() {
        FisProject p = new FisProject();
        p.setInferenceType(InferenceType.MAMDANI);
        p.setImplication(ImplicationMethod.MIN);
        p.setAggregation(AggregationMethod.MAX);
        p.setDefuzzMethod(DefuzzMethod.CENTROID);
        p.setDefuzzSamples(401);

        FuzzyVariable service = new FuzzyVariable("service", 0, 10, false);
        service.addMf(new MembershipFunction("poor",      MFType.TRIANGULAR, 0, 0, 5));
        service.addMf(new MembershipFunction("average",   MFType.TRIANGULAR, 0, 5, 10));
        service.addMf(new MembershipFunction("excellent", MFType.TRIANGULAR, 5, 10, 10));
        p.getInputs().add(service);

        FuzzyVariable food = new FuzzyVariable("food", 0, 10, false);
        food.addMf(new MembershipFunction("rancid",  MFType.TRAPEZOIDAL, 0, 0, 1, 3));
        food.addMf(new MembershipFunction("delicious", MFType.TRAPEZOIDAL, 7, 9, 10, 10));
        p.getInputs().add(food);

        FuzzyVariable tip = new FuzzyVariable("tip", 0, 30, true);
        tip.addMf(new MembershipFunction("cheap",    MFType.TRIANGULAR, 0, 0, 15));
        tip.addMf(new MembershipFunction("average",  MFType.TRIANGULAR, 0, 15, 30));
        tip.addMf(new MembershipFunction("generous", MFType.TRIANGULAR, 15, 30, 30));
        p.getOutputs().add(tip);

        p.getRules().add(new Rule(new int[]{0, 0}, 0)); // poor & rancid -> cheap
        p.getRules().add(new Rule(new int[]{1, -1}, 1)); // average -> average
        p.getRules().add(new Rule(new int[]{2, 1}, 2)); // excellent & delicious -> generous
        return p;
    }

    @Test
    void mamdaniMidRangeProducesMidTip() {
        FisProject p = tipper();
        FuzzyEngine.Result r = FuzzyEngine.evaluate(p, new double[]{5, 5});
        assertTrue(r.crispOutputs[0] > 10 && r.crispOutputs[0] < 22,
                "tip=" + r.crispOutputs[0]);
    }

    @Test
    void mamdaniExtremeLowProducesLowTip() {
        FuzzyEngine.Result r = FuzzyEngine.evaluate(tipper(), new double[]{0, 0});
        assertTrue(r.crispOutputs[0] < 10, "tip=" + r.crispOutputs[0]);
    }

    @Test
    void tsZeroOrderReturnsWeightedSingleton() {
        FisProject p = new FisProject();
        p.setInferenceType(InferenceType.TAKAGI_SUGENO);
        p.setTsOutputKind(TsOutputKind.ZERO_ORDER);
        FuzzyVariable x = new FuzzyVariable("x", 0, 10, false);
        x.addMf(new MembershipFunction("low",  MFType.TRIANGULAR, 0, 0, 5));
        x.addMf(new MembershipFunction("high", MFType.TRIANGULAR, 5, 10, 10));
        p.getInputs().add(x);
        FuzzyVariable y = new FuzzyVariable("y", 0, 10, true);
        y.addMf(new MembershipFunction("z0", MFType.SINGLETON, 2.0));
        y.addMf(new MembershipFunction("z1", MFType.SINGLETON, 8.0));
        p.getOutputs().add(y);
        p.getRules().add(new Rule(new int[]{0}, 0));
        p.getRules().add(new Rule(new int[]{1}, 1));

        FuzzyEngine.Result r = FuzzyEngine.evaluate(p, new double[]{5});
        assertEquals(5.0, r.crispOutputs[0], 1e-6);
    }

    @Test
    void tsFirstOrderLinearConsequent() {
        FisProject p = new FisProject();
        p.setInferenceType(InferenceType.TAKAGI_SUGENO);
        p.setTsOutputKind(TsOutputKind.FIRST_ORDER);
        FuzzyVariable x = new FuzzyVariable("x", 0, 10, false);
        x.addMf(new MembershipFunction("low",  MFType.TRIANGULAR, 0, 0, 10));
        x.addMf(new MembershipFunction("high", MFType.TRIANGULAR, 0, 10, 10));
        p.getInputs().add(x);
        FuzzyVariable y = new FuzzyVariable("y", 0, 10, true);
        p.getOutputs().add(y);
        Rule r0 = new Rule(new int[]{0}, 0); r0.setTsLinearCoeffs(new double[]{1.0, 0.0}); // y = x
        Rule r1 = new Rule(new int[]{1}, 0); r1.setTsLinearCoeffs(new double[]{1.0, 0.0});
        p.getRules().add(r0); p.getRules().add(r1);

        FuzzyEngine.Result r = FuzzyEngine.evaluate(p, new double[]{3});
        assertEquals(3.0, r.crispOutputs[0], 1e-6);
    }

    @Test
    void defuzzMethodsReturnInsideUniverse() {
        double[] mu = {0, 0.2, 0.8, 1.0, 0.8, 0.2, 0};
        for (DefuzzMethod m : DefuzzMethod.values()) {
            double v = Defuzzifier.defuzzify(m, mu, 0, 6);
            assertTrue(v >= 0 && v <= 6, m + " -> " + v);
        }
    }

    @Test
    void controlSurfaceShapeIsPlausible() {
        double[][] g = FuzzyEngine.controlSurface(tipper(), 0, 1, 16);
        assertEquals(16, g.length);
        // corners should differ
        assertTrue(g[0][0] != g[15][15]);
    }
}