/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.serial;



import com.fuzzyforge.model.TelemetryFrame;

public interface TelemetryListener {
    void onFrame(TelemetryFrame frame);
    void onLog(String line);
    void onError(Throwable t);
}