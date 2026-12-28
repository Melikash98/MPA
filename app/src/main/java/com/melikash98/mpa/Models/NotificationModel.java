package com.melikash98.mpa.Models;

public class NotificationModel {
    private String id;
    private String name;
    private String description;
    private String timeWrite;
    private  int bg;
    private  int image;
    private String code;
    private boolean havePopup;

    public NotificationModel() {
    }

    public NotificationModel(String id, String name, String description, String timeWrite, int bg, int image, boolean havePopup) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.timeWrite = timeWrite;
        this.bg = bg;
        this.image = image;
        this.havePopup = havePopup;
    }

    public NotificationModel(String id, String name, String description, String timeWrite, int bg, int image, String code, boolean havePopup) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.timeWrite = timeWrite;
        this.bg = bg;
        this.image = image;
        this.code = code;
        this.havePopup = havePopup;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTimeWrite() {
        return timeWrite;
    }

    public void setTimeWrite(String timeWrite) {
        this.timeWrite = timeWrite;
    }

    public int getBg() {
        return bg;
    }

    public void setBg(int bg) {
        this.bg = bg;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public boolean isHavePopup() {
        return havePopup;
    }

    public void setHavePopup(boolean havePopup) {
        this.havePopup = havePopup;
    }
}
