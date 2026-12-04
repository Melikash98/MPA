package com.melikash98.mpa.Models;

public enum ProjectTag  {
    PERSONAL("Personal"),
    CLIENT_WORK("Client Work"),
    FOR_SALE("For sale"),
    OPEN_SOURCE("Open source"),
    SHOWCASE("Showcase");

    private final String label;

    ProjectTag(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
