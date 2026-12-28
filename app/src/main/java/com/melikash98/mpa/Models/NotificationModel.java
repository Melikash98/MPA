package com.melikash98.mpa.Models;

public class NotificationModel {
    private String id;
    private String name;
    private String description;
    private String timeWrite;
    private String code;
    private String linke;
    private  int bg;
    private  int image;
    private boolean havePopup;
    private boolean isRead;

    public NotificationModel() {
    }

    public NotificationModel(String id, String name, String description, String timeWrite, int bg, int image, String code, boolean havePopup, boolean isRead) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.timeWrite = timeWrite;
        this.bg = bg;
        this.image = image;
        this.code = code;
        this.havePopup = havePopup;
        this.isRead = isRead;
    }

    public NotificationModel(String code, int image, int bg, String timeWrite, String description, String name, String id) {
        this.code = code;
        this.image = image;
        this.bg = bg;
        this.timeWrite = timeWrite;
        this.description = description;
        this.name = name;
        this.id = id;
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

    public NotificationModel(String id, boolean isRead, String code, int image, int bg, String timeWrite, String description, String name) {
        this.id = id;
        this.isRead = isRead;
        this.code = code;
        this.image = image;
        this.bg = bg;
        this.timeWrite = timeWrite;
        this.description = description;
        this.name = name;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isHavePopup() {
        return havePopup;
    }

    public void setHavePopup(boolean havePopup) {
        this.havePopup = havePopup;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
