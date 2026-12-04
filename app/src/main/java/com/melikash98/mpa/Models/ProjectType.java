package com.melikash98.mpa.Models;

public enum ProjectType {

    MOBILE("Mobile"),
    WEB("Web"),
    BACKEND("Backend"),
    LIBRARY("Library"),
    DESKTOP("Desktop"),
    API("API");

    private final String label;

    ProjectType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
