package com.ww.core.enums;

public enum RateType {
    Residential("Residential"),
    SmallGeneralService("Small General Service"),
    Secondary("Secondary"),
    Primary("Primary"),
    SubTransmission("Sub-transmission"),
    Transmission("Transmission");

    private final String display;

    RateType(String display) {
        this.display = display;
    }

    @Override
    public String toString() {
        return display;
    }
}