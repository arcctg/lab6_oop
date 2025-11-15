package org.arcctg.lab6_oop.lab6;

public record InputParameters(String n, String min, String max) {
    
    public String toDataString() {
        return n + ";" + min + ";" + max;
    }
}
