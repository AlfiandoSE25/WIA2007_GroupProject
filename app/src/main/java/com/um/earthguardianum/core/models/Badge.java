package com.um.earthguardianum.core.models;

public class Badge {
    private String id;
    private String name;
    private String description;
    private String criteria;
    private int milestoneThreshold;
    private int iconResId;
    private boolean isUnlocked;

    public Badge() {
    }

    public Badge(String id, String name, String description, String criteria,
                 int milestoneThreshold, int iconResId, boolean isUnlocked) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.criteria = criteria;
        this.milestoneThreshold = milestoneThreshold;
        this.iconResId = iconResId;
        this.isUnlocked = isUnlocked;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCriteria() { return criteria; }
    public void setCriteria(String criteria) { this.criteria = criteria; }

    public int getMilestoneThreshold() { return milestoneThreshold; }
    public void setMilestoneThreshold(int milestoneThreshold) { this.milestoneThreshold = milestoneThreshold; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
}