package com.fuzzyforge.sim;

public interface Plant {
    /** Advance one step with control input u; return measured output y. */
    double step(double u);
    void reset();
    String describe();
}