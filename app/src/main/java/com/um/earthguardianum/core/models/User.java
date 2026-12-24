package com.um.earthguardianum.core.models;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String uid;
    private String name;
    private String email;
    private String faculty;
    private String livingStatus;
    private int ecoPoints;
    private double totalCo2Saved;
    private List<String> unlockedBadges;
    private String lastQuizDate;

    public User() {
        this.unlockedBadges = new ArrayList<>();
        this.lastQuizDate = "";
    }

    public User(String uid, String name, String email, String faculty,
                String livingStatus, int ecoPoints, double totalCo2Saved) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.faculty = faculty;
        this.livingStatus = livingStatus;
        this.ecoPoints = ecoPoints;
        this.totalCo2Saved = totalCo2Saved;
        this.unlockedBadges = new ArrayList<>();
        this.lastQuizDate = "";
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    // Alias for facultyName
    public String getFacultyName() { return faculty; }
    public void setFacultyName(String facultyName) { this.faculty = facultyName; }

    public String getLivingStatus() { return livingStatus; }
    public void setLivingStatus(String livingStatus) { this.livingStatus = livingStatus; }

    public int getEcoPoints() { return ecoPoints; }
    public void setEcoPoints(int ecoPoints) { this.ecoPoints = ecoPoints; }

    public double getTotalCo2Saved() { return totalCo2Saved; }
    public void setTotalCo2Saved(double totalCo2Saved) { this.totalCo2Saved = totalCo2Saved; }

    public List<String> getUnlockedBadges() {
        if (unlockedBadges == null) unlockedBadges = new ArrayList<>();
        return unlockedBadges;
    }
    public void setUnlockedBadges(List<String> unlockedBadges) { this.unlockedBadges = unlockedBadges; }

    public String getLastQuizDate() { return lastQuizDate; }
    public void setLastQuizDate(String lastQuizDate) { this.lastQuizDate = lastQuizDate; }
}