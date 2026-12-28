package com.smartparking.model;

public record Spot(int id, String code, int floor, SpotSize size) {
    @Override
    public String toString() {
        return code + " (" + size + ")";
    }
}
