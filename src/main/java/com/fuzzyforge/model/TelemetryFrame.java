/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.model;

/**
 *
 * @author MarckTwain
 */


public final class TelemetryFrame {
    public long timestampMs;
    public double setpoint;
    public double[] inputs;
    public double output;
    public boolean valid;

    public TelemetryFrame() { this.inputs = new double[0]; }

    /** Parse "$T,SP,IN1,IN2,..,OUT*CS\r\n" */
    public static TelemetryFrame parse(String line) {
        TelemetryFrame f = new TelemetryFrame();
        if (line == null) return f;
        String s = line.trim();
        if (s.startsWith("$")) s = s.substring(1);
        int star = s.lastIndexOf('*');
        if (star < 0) return f;
        String payload = s.substring(0, star);
        String csStr = s.substring(star + 1);
        int expected = 0;
        for (int i = 0; i < payload.length(); i++) expected ^= payload.charAt(i);
        int got;
        try { got = Integer.parseInt(csStr, 16); } catch (Exception e) { return f; }
        if ((expected & 0xFF) != (got & 0xFF)) return f;

        String[] parts = payload.split(",");
        if (parts.length < 3) return f;
        try {
            f.timestampMs = Long.parseLong(parts[0]);
            f.setpoint = Double.parseDouble(parts[1]);
            f.inputs = new double[parts.length - 3];
            for (int i = 2; i < parts.length - 1; i++) {
                f.inputs[i - 2] = Double.parseDouble(parts[i]);
            }
            f.output = Double.parseDouble(parts[parts.length - 1]);
            f.valid = true;
        } catch (Exception e) {
            return f;
        }
        return f;
    }
}