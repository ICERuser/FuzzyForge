/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fuzzyforge.engine;

import com.fuzzyforge.codegen.CodeBundle;
import com.fuzzyforge.codegen.FreeRTOSCodeGenerator;
import com.fuzzyforge.model.*;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class FreeRTOSCodeGeneratorTest {

    private static FisProject sample() throws Exception {
        Method m = FuzzyEngineTest.class.getDeclaredMethod("tipper");
        m.setAccessible(true);
        return (FisProject) m.invoke(null);
    }

    @Test
    void generatedSketchContainsExpectedRtosSymbols() throws Exception {
        CodeBundle b = new FreeRTOSCodeGenerator().generate(sample());
        String s = b.inoSource;
        for (String tok : new String[]{
                "Arduino_FreeRTOS.h", "xTaskCreate", "vTaskDelayUntil",
                "xQueueCreate", "xQueueSend", "xQueueReceive",
                "TaskFuzzyControl", "TaskSerialTelemetry",
                "SERIAL_BAUD", "SAMPLE_PERIOD_MS", "RULE_ANT",
                "fuzzify_and_infer", "checksum"
        }) {
            assertTrue(s.contains(tok), "Missing: " + tok);
        }
    }

    @Test
    void esp32TargetUsesNativeHeaders() throws Exception {
        FisProject p = sample();
        p.getHardware().setTarget(HardwareConfig.Target.ESP32);
        String s = new FreeRTOSCodeGenerator().generate(p).inoSource;
        assertTrue(s.contains("#include <FreeRTOS.h>"));
        assertFalse(s.contains("Arduino_FreeRTOS.h"));
    }

    @Test
    void fixedPointModeEmitsFpTypedef() throws Exception {
        FisProject p = sample();
        p.getHardware().setUseFixedPoint(true);
        p.getHardware().setFixedPointFracBits(14);
        String s = new FreeRTOSCodeGenerator().generate(p).inoSource;
        assertTrue(s.contains("FP_FRAC 14"));
        assertTrue(s.contains("typedef int32_t fp_t"));
        assertTrue(s.contains("fp_mul"));
    }

    @Test
    void tsFirstOrderEmitsCoeffTable() throws Exception {
        FisProject p = new FisProject();
        p.setInferenceType(InferenceType.TAKAGI_SUGENO);
        p.setTsOutputKind(TsOutputKind.FIRST_ORDER);
        FuzzyVariable x = new FuzzyVariable("x", 0, 10, false);
        x.addMf(new MembershipFunction("low",  MFType.TRIANGULAR, 0, 0, 10));
        x.addMf(new MembershipFunction("high", MFType.TRIANGULAR, 0, 10, 10));
        p.getInputs().add(x);
        p.getOutputs().add(new FuzzyVariable("y", 0, 10, true));
        Rule r0 = new Rule(new int[]{0}, 0); r0.setTsLinearCoeffs(new double[]{1.0, 0.0});
        Rule r1 = new Rule(new int[]{1}, 0); r1.setTsLinearCoeffs(new double[]{2.0, -1.0});
        p.getRules().add(r0); p.getRules().add(r1);
        String s = new FreeRTOSCodeGenerator().generate(p).inoSource;
        assertTrue(s.contains("TS_COEFF[N_RULES][N_INPUTS + 1]"));
    }
}