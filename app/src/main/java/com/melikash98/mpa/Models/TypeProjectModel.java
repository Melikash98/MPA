package com.melikash98.mpa.Models;

public class TypeProjectModel {
    private String id;
    private String type;
    private int image;

    public TypeProjectModel() {
    }

    public TypeProjectModel(String id, String type, int image) {
        this.id = id;
        this.type = type;
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }
}
