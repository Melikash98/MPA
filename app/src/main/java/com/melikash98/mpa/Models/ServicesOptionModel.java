package com.melikash98.mpa.Models;

public class ServicesOptionModel {
    private String id;
    private  String text;

    public ServicesOptionModel() {
    }

    public ServicesOptionModel(String id, String text) {
        this.id = id;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
