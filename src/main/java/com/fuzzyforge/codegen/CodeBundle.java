/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.fuzzyforge.codegen;

public final class CodeBundle {
    public final String sketchName;
    public final String inoSource;
    public final String readme;

    public CodeBundle(String sketchName, String inoSource, String readme) {
        this.sketchName = sketchName;
        this.inoSource = inoSource;
        this.readme = readme;
    }
}