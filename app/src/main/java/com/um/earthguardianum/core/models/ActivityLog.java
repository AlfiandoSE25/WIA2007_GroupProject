package com.um.earthguardianum.core.models;

public class ActivityLog {
    private String logId;
    private String userId;
    private String faculty;
    private String category;      
    private String actionTitle;
    private double quantity;
    private String unit;
    private double co2SavedKg;
    private int pointsEarned;
    private boolean aiVerified;
    private long timestamp;
    private String dateKey;       

    public ActivityLog() {
   
    }

    public ActivityLog(String logId, String userId, String faculty, String category,
                       String actionTitle, double quantity, String unit,
                       double co2SavedKg, int pointsEarned, boolean aiVerified,
                       long timestamp, String dateKey) {
        this.logId = logId;
        this.userId = userId;
        this.faculty = faculty;
        this.category = category;
        this.actionTitle = actionTitle;
        this.quantity = quantity;
        this.unit = unit;
        this.co2SavedKg = co2SavedKg;
        this.pointsEarned = pointsEarned;
        this.aiVerified = aiVerified;
        this.timestamp = timestamp;
        this.dateKey = dateKey;
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getActionTitle() { return actionTitle; }
    public void setActionTitle(String actionTitle) { this.actionTitle = actionTitle; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getCo2SavedKg() { return co2SavedKg; }
    public void setCo2SavedKg(double co2SavedKg) { this.co2SavedKg = co2SavedKg; }

    public int getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(int pointsEarned) { this.pointsEarned = pointsEarned; }

    public boolean isAiVerified() { return aiVerified; }
    public void setAiVerified(boolean aiVerified) { this.aiVerified = aiVerified; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getDateKey() { return dateKey; }
    public void setDateKey(String dateKey) { this.dateKey = dateKey; }
}