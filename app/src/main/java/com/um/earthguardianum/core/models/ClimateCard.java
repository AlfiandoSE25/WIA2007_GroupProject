package com.um.earthguardianum.core.models;

public class ClimateCard {
    private int id;
    private String category;
    private String title;
    private String subtitle;
    private String description;
    private String tip;
    private String iconEmoji;

    public ClimateCard() {
    }

    public ClimateCard(int id, String category, String title, String subtitle,
                       String description, String tip, String iconEmoji) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.subtitle = subtitle;
        this.description = description;
        this.tip = tip;
        this.iconEmoji = iconEmoji;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }

    public String getIconEmoji() { return iconEmoji; }
    public void setIconEmoji(String iconEmoji) { this.iconEmoji = iconEmoji; }
}