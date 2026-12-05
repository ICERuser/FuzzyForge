package com.fuzzyforge.model;

import java.util.ArrayList;
import java.util.List;

public final class FuzzyVariable {

    private String name = "var";
    private double min = 0;
    private double max = 1;
    private boolean output;
    private List<MembershipFunction> mfs = new ArrayList<>();

    public FuzzyVariable() {}

    public FuzzyVariable(String name, double min, double max, boolean output) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.output = output;
    }

    public double clamp(double x) { 
        return Math.max(min, Math.min(max, x)); 
    }
    
    public double mid() { 
        return 0.5 * (min + max); 
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getMin() { return min; }
    public void setMin(double min) { this.min = min; }
    public double getMax() { return max; }
    public void setMax(double max) { this.max = max; }
    public boolean isOutput() { return output; }
    public void setOutput(boolean output) { this.output = output; }
    public List<MembershipFunction> getMfs() { return mfs; }
    public void setMfs(List<MembershipFunction> mfs) { this.mfs = mfs; }
    public void addMf(MembershipFunction mf) { mfs.add(mf); }
    public void removeMf(int i) { if (i >= 0 && i < mfs.size()) mfs.remove(i); }

    @Override public String toString() { return name; }
}