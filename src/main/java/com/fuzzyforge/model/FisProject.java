/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.model;

import java.util.ArrayList;
import java.util.List;

public final class FisProject {
    private String name = "untitled";
    private InferenceType inferenceType = InferenceType.MAMDANI;

    // Mamdani knobs
    private ImplicationMethod implication = ImplicationMethod.MIN;
    private AggregationMethod aggregation = AggregationMethod.MAX;
    private DefuzzMethod defuzzMethod = DefuzzMethod.CENTROID;
    private int defuzzSamples = 200;

    // TS knobs
    private TsOutputKind tsOutputKind = TsOutputKind.ZERO_ORDER;

    private final List<FuzzyVariable> inputs = new ArrayList<>();
    private final List<FuzzyVariable> outputs = new ArrayList<>();
    private final List<Rule> rules = new ArrayList<>();

    private HardwareConfig hardware = new HardwareConfig();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public InferenceType getInferenceType() { return inferenceType; }
    public void setInferenceType(InferenceType t) { this.inferenceType = t; }
    public ImplicationMethod getImplication() { return implication; }
    public void setImplication(ImplicationMethod m) { this.implication = m; }
    public AggregationMethod getAggregation() { return aggregation; }
    public void setAggregation(AggregationMethod m) { this.aggregation = m; }
    public DefuzzMethod getDefuzzMethod() { return defuzzMethod; }
    public void setDefuzzMethod(DefuzzMethod m) { this.defuzzMethod = m; }
    public int getDefuzzSamples() { return defuzzSamples; }
    public void setDefuzzSamples(int n) { this.defuzzSamples = n; }
    public TsOutputKind getTsOutputKind() { return tsOutputKind; }
    public void setTsOutputKind(TsOutputKind k) { this.tsOutputKind = k; }
    public List<FuzzyVariable> getInputs() { return inputs; }
    public List<FuzzyVariable> getOutputs() { return outputs; }
    public List<Rule> getRules() { return rules; }
    public HardwareConfig getHardware() { return hardware; }
    public void setHardware(HardwareConfig h) { this.hardware = h; }
}