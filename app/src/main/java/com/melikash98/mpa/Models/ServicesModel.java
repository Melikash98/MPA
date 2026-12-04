package com.melikash98.mpa.Models;

import java.util.List;

public class ServicesModel {
    private String id;
    private String tittle;
    private String description;
    private String owerView;
    private String textButten;
    private String price;
    private List<ServicesOptionModel> servicesOptions;

    public ServicesModel() {
    }

    public ServicesModel(String id, String tittle, String description, String owerView, String textButten, String price, List<ServicesOptionModel> servicesOptions) {
        this.id = id;
        this.tittle = tittle;
        this.description = description;
        this.owerView = owerView;
        this.textButten = textButten;
        this.price = price;
        this.servicesOptions = servicesOptions;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTittle() {
        return tittle;
    }

    public void setTittle(String tittle) {
        this.tittle = tittle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOwerView() {
        return owerView;
    }

    public void setOwerView(String owerView) {
        this.owerView = owerView;
    }

    public String getTextButten() {
        return textButten;
    }

    public void setTextButten(String textButten) {
        this.textButten = textButten;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public List<ServicesOptionModel> getServicesOptions() {
        return servicesOptions;
    }

    public void setServicesOptions(List<ServicesOptionModel> servicesOptions) {
        this.servicesOptions = servicesOptions;
    }
}
