/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.serial;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortEvent;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortInvalidPortException;
import com.fuzzyforge.model.TelemetryFrame;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * jSerialComm wrapper that reads framed packets of the form
 *   $T,SP,IN1,...,OUT*CS\r\n
 * and dispatches parsed TelemetryFrames to listeners. Also supports sending
 * setpoint / tuning commands.
 */
public final class TelemetryClient {

    private final CopyOnWriteArrayList<TelemetryListener> listeners = new CopyOnWriteArrayList<>();
    private SerialPort port;
    private final StringBuilder buf = new StringBuilder();
    private final AtomicBoolean running = new AtomicBoolean(false);

    public void addListener(TelemetryListener l) { listeners.add(l); }
    public void removeListener(TelemetryListener l) { listeners.remove(l); }

    public SerialPort[] listPorts() { return SerialPort.getCommPorts(); }

    public synchronized void open(String portName, long baud) throws IOException {
        close();
        try {
            port = SerialPort.getCommPort(portName);
        } catch (SerialPortInvalidPortException e) {
            throw new IOException("Invalid port: " + portName, e);
        }
        port.setBaudRate((int) baud);
        port.setNumDataBits(8);
        port.setNumStopBits(1);
        port.setParity(SerialPort.NO_PARITY);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 100, 0);
        if (!port.openPort()) throw new IOException("Cannot open " + portName);
        running.set(true);
        port.addDataListener(new SerialPortDataListener() {
            @Override public int getListeningEvents() { return SerialPort.LISTENING_EVENT_DATA_AVAILABLE; }
            @Override public void serialEvent(SerialPortEvent e) {
                if (e.getEventType() != SerialPort.LISTENING_EVENT_DATA_AVAILABLE) return;
                int n = port.bytesAvailable();
                if (n <= 0) return;
                byte[] data = new byte[n];
                port.readBytes(data, n);
                for (byte b : data) {
                    char c = (char) (b & 0xFF);
                    if (c == '\n') {
                        String line = buf.toString().trim();
                        buf.setLength(0);
                        if (!line.isEmpty()) dispatch(line);
                    } else if (c != '\r') {
                        buf.append(c);
                    }
                }
            }
        });
    }

    public synchronized void close() {
        running.set(false);
        if (port != null && port.isOpen()) port.closePort();
        port = null;
    }

    public boolean isOpen() { return port != null && port.isOpen(); }

    public void send(String text) throws IOException {
        if (port == null || !port.isOpen()) throw new IOException("Port closed");
        OutputStream os = port.getOutputStream();
        os.write(text.getBytes(StandardCharsets.US_ASCII));
        os.flush();
    }

    /** Send a setpoint command: "SP=<value>\r\n" */
    public void sendSetpoint(double sp) throws IOException { send(String.format("SP=%.4f\r\n", sp)); }

    /** Send a tuning command: "TUNE=<Kp>,<Ki>,<Kd>\r\n" (interpreted by firmware). */
    public void sendTuning(double kp, double ki, double kd) throws IOException {
        send(String.format("TUNE=%.4f,%.4f,%.4f\r\n", kp, ki, kd));
    }

    private void dispatch(String line) {
        for (TelemetryListener l : listeners) l.onLog(line);
        TelemetryFrame f = TelemetryFrame.parse(line);
        if (f.valid) {
            for (TelemetryListener l : listeners) l.onFrame(f);
        }
    }
}