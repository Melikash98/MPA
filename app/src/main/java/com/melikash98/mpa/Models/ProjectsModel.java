package com.melikash98.mpa.Models;

import java.util.List;

public class ProjectsModel {
    private String id;
    private String title;
    private String subtitle;
    private String badge;

    private int coverImage;

    private double rating;
    private int reviewCount;

    private String overview;

    private List<String> features;
    private List<String> technologies;
    private List<ProjectScreenModel> screens;

    private List<ProjectTag> tags;
    private List<ProjectType> types;

    private String price;
    private String purchaseUrl;

    public ProjectsModel(String id, String title, String subtitle, String badge, int coverImage, double rating, int reviewCount, String overview, List<String> features, List<String> technologies, List<ProjectScreenModel> screens, List<ProjectTag> tags, List<ProjectType> types, String price, String purchaseUrl) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.badge = badge;
        this.coverImage = coverImage;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.overview = overview;
        this.features = features;
        this.technologies = technologies;
        this.screens = screens;
        this.tags = tags;
        this.types = types;
        this.price = price;
        this.purchaseUrl = purchaseUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public int getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(int coverImage) {
        this.coverImage = coverImage;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public List<String> getTechnologies() {
        return technologies;
    }

    public void setTechnologies(List<String> technologies) {
        this.technologies = technologies;
    }

    public List<ProjectScreenModel> getScreens() {
        return screens;
    }

    public void setScreens(List<ProjectScreenModel> screens) {
        this.screens = screens;
    }

    public List<ProjectTag> getTags() {
        return tags;
    }

    public void setTags(List<ProjectTag> tags) {
        this.tags = tags;
    }

    public List<ProjectType> getTypes() {
        return types;
    }

    public void setTypes(List<ProjectType> types) {
        this.types = types;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPurchaseUrl() {
        return purchaseUrl;
    }

    public void setPurchaseUrl(String purchaseUrl) {
        this.purchaseUrl = purchaseUrl;
    }
}
