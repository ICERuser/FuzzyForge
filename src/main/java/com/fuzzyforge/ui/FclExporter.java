package com.fuzzyforge.ui;

import com.fuzzyforge.model.*;

import java.util.List;
import java.util.Locale;

public final class FclExporter {
    private FclExporter() {}

    public static String export(FisProject p) {
        StringBuilder sb = new StringBuilder();
        sb.append("FUNCTION_BLOCK ").append(p.getName()).append("\n\n");

        sb.append("VAR_INPUT\n");
        for (FuzzyVariable v : p.getInputs())
            sb.append(String.format(Locale.ROOT, "  %s : REAL; (* %.3f .. %.3f *)\n",
                    v.getName(), v.getMin(), v.getMax()));
        sb.append("END_VAR\n\n");

        sb.append("VAR_OUTPUT\n");
        for (FuzzyVariable v : p.getOutputs())
            sb.append(String.format(Locale.ROOT, "  %s : REAL;\n", v.getName()));
        sb.append("END_VAR\n\n");

        for (FuzzyVariable v : p.getInputs())  emitFuzzify(sb, v);
        for (FuzzyVariable v : p.getOutputs()) emitFuzzify(sb, v);

        sb.append("RULE_BLOCK ").append(p.getName()).append("_RB\n");
        int n = 1;
        for (Rule r : p.getRules()) {
            sb.append("  RULE ").append(n++).append(" : IF ");
            int[] a = r.getAntecedentMfIndex();
            for (int i = 0; i < a.length; i++) {
                if (i > 0) sb.append(r.getConnective() == Connective.AND ? " AND " : " OR ");
                if (a[i] < 0) sb.append("TRUE");
                else sb.append(p.getInputs().get(i).getName()).append(" IS ")
                        .append(p.getInputs().get(i).getMfs().get(a[i]).getLabel());
            }
            sb.append(" THEN ").append(p.getOutputs().get(0).getName()).append(" IS ")
                    .append(p.getOutputs().get(0).getMfs().get(r.getConsequentIndex()).getLabel());
            sb.append(" WITH ").append(String.format(Locale.ROOT, "%.3f", r.getWeight())).append(";\n");
        }
        sb.append("END_RULE_BLOCK\n\n");
        sb.append("END_FUNCTION_BLOCK\n");
        return sb.toString();
    }

    private static void emitFuzzify(StringBuilder sb, FuzzyVariable v) {
        sb.append("FUZZIFY ").append(v.getName()).append("\n");
        for (MembershipFunction mf : v.getMfs()) {
            sb.append("  TERM ").append(mf.getLabel()).append(" := ");
            switch (mf.getType()) {
                case TRIANGULAR-> sb.append(String.format(Locale.ROOT,
                        "(%g, 0) (%g, 1) (%g, 0);",
                        mf.getParams()[0], mf.getParams()[1], mf.getParams()[2]));
                case TRAPEZOIDAL -> sb.append(String.format(Locale.ROOT,
                        "(%g, 0) (%g, 1) (%g, 1) (%g, 0);",
                        mf.getParams()[0], mf.getParams()[1], mf.getParams()[2], mf.getParams()[3]));
                case GAUSSIAN -> sb.append(String.format(Locale.ROOT,
                        "GAUSS %g %g ;", mf.getParams()[0], mf.getParams()[1]));
                case SINGLETON -> sb.append(String.format(Locale.ROOT,
                        "(%g, 1);", mf.getParams()[0]));
            }
            sb.append("\n");
        }
        sb.append("END_FUZZIFY\n\n");
    }
}