package com.smartparking.model;

public record Vehicle(int id, String plate, int modelYear, int heightCm, SpotSize size) {
    @Override
    public String toString() {
        return plate + " (" + size + ")";
    }
}
