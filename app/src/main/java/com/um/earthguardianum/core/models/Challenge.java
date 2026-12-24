package com.um.earthguardianum.core.models;

public class Challenge {
    private String id;
    private String title;
    private String description;
    private String type; // "daily" or "weekly"
    private int targetCount;
    private int currentProgress;
    private long expiryTimestamp;
    private int rewardPoints;
    private String iconEmoji;

    public Challenge() {
    }

    public Challenge(String id, String title, String description, String type,
                     int targetCount, int currentProgress, long expiryTimestamp,
                     int rewardPoints, String iconEmoji) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.targetCount = targetCount;
        this.currentProgress = currentProgress;
        this.expiryTimestamp = expiryTimestamp;
        this.rewardPoints = rewardPoints;
        this.iconEmoji = iconEmoji;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }

    public int getCurrentProgress() { return currentProgress; }
    public void setCurrentProgress(int currentProgress) { this.currentProgress = currentProgress; }

    public long getExpiryTimestamp() { return expiryTimestamp; }
    public void setExpiryTimestamp(long expiryTimestamp) { this.expiryTimestamp = expiryTimestamp; }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }

    public String getIconEmoji() { return iconEmoji; }
    public void setIconEmoji(String iconEmoji) { this.iconEmoji = iconEmoji; }

    public boolean isCompleted() {
        return currentProgress >= targetCount;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTimestamp;
    }
}