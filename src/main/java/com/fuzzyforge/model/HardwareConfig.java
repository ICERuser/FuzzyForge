/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.model;

public final class HardwareConfig {
    public enum Target { AVR_ATMEGA328P, AVR_ATMEGA2560, ESP32 }

    private Target target = Target.AVR_ATMEGA328P;
    private int samplePeriodMs = 10;
    private int controlTaskPriority = 3;
    private int serialTaskPriority = 1;
    private int controlTaskStack = 256;
    private int serialTaskStack = 512;
    private int queueDepth = 8;
    private long serialBaud = 115200;
    private int[] analogInputPins = new int[]{0};     // A0..An
    private int[] pwmOutputPins = new int[]{9};
    private boolean useFixedPoint = false;
    private int fixedPointFracBits = 12;
    private boolean useLookupTable = false;
    private int lutSizePerMf = 64;

    public Target getTarget() { return target; }
    public void setTarget(Target t) { this.target = t; }
    public int getSamplePeriodMs() { return samplePeriodMs; }
    public void setSamplePeriodMs(int ms) { this.samplePeriodMs = ms; }
    public int getControlTaskPriority() { return controlTaskPriority; }
    public void setControlTaskPriority(int p) { this.controlTaskPriority = p; }
    public int getSerialTaskPriority() { return serialTaskPriority; }
    public void setSerialTaskPriority(int p) { this.serialTaskPriority = p; }
    public int getControlTaskStack() { return controlTaskStack; }
    public void setControlTaskStack(int s) { this.controlTaskStack = s; }
    public int getSerialTaskStack() { return serialTaskStack; }
    public void setSerialTaskStack(int s) { this.serialTaskStack = s; }
    public int getQueueDepth() { return queueDepth; }
    public void setQueueDepth(int d) { this.queueDepth = d; }
    public long getSerialBaud() { return serialBaud; }
    public void setSerialBaud(long b) { this.serialBaud = b; }
    public int[] getAnalogInputPins() { return analogInputPins; }
    public void setAnalogInputPins(int[] p) { this.analogInputPins = p; }
    public int[] getPwmOutputPins() { return pwmOutputPins; }
    public void setPwmOutputPins(int[] p) { this.pwmOutputPins = p; }
    public boolean isUseFixedPoint() { return useFixedPoint; }
    public void setUseFixedPoint(boolean b) { this.useFixedPoint = b; }
    public int getFixedPointFracBits() { return fixedPointFracBits; }
    public void setFixedPointFracBits(int b) { this.fixedPointFracBits = b; }
    public boolean isUseLookupTable() { return useLookupTable; }
    public void setUseLookupTable(boolean b) { this.useLookupTable = b; }
    public int getLutSizePerMf() { return lutSizePerMf; }
    public void setLutSizePerMf(int n) { this.lutSizePerMf = n; }
}