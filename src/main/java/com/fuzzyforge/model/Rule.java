/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.model;

import java.util.Arrays;

public final class Rule {
    /** Index of MF in each input variable (-1 = "don't care"). */
    private int[] antecedentMfIndex;
    private Connective connective = Connective.AND;
    /** For Mamdani: index of MF in the (single) output variable.
     *  For TS zero-order: index of the singleton constant in the output variable's MF list.
     *  For TS first-order: index of a linear-consequent entry (encoded as a TSConsequent). */
    private int consequentIndex;
    private double weight = 1.0;
    private double[] tsLinearCoeffs;   // length = inputs + 1 (a1..an, c) for first-order TS
    private String tsLinearExpr;        // human-readable "a1*x1 + a2*x2 + c"

    public Rule() {}

    public Rule(int[] antecedentMfIndex, int consequentIndex) {
        this.antecedentMfIndex = antecedentMfIndex == null ? new int[0]
                : Arrays.copyOf(antecedentMfIndex, antecedentMfIndex.length);
        this.consequentIndex = consequentIndex;
    }

    public int[] getAntecedentMfIndex() { return antecedentMfIndex; }
    public void setAntecedentMfIndex(int[] v) { this.antecedentMfIndex = v; }
    public Connective getConnective() { return connective; }
    public void setConnective(Connective c) { this.connective = c; }
    public int getConsequentIndex() { return consequentIndex; }
    public void setConsequentIndex(int i) { this.consequentIndex = i; }
    public double getWeight() { return weight; }
    public void setWeight(double w) { this.weight = w; }
    public double[] getTsLinearCoeffs() { return tsLinearCoeffs; }
    public void setTsLinearCoeffs(double[] c) { this.tsLinearCoeffs = c; }
    public String getTsLinearExpr() { return tsLinearExpr; }
    public void setTsLinearExpr(String s) { this.tsLinearExpr = s; }
}