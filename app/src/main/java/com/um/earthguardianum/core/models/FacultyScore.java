package com.um.earthguardianum.core.models;

public class FacultyScore {
    private String facultyName;
    private String facultyAbbr;
    private int totalEcoPoints;
    private double totalCo2Saved;
    private int studentCount;
    private int rank;

    public FacultyScore() {
    }

    public FacultyScore(String facultyName, String facultyAbbr, int totalEcoPoints,
                        double totalCo2Saved, int studentCount, int rank) {
        this.facultyName = facultyName;
        this.facultyAbbr = facultyAbbr;
        this.totalEcoPoints = totalEcoPoints;
        this.totalCo2Saved = totalCo2Saved;
        this.studentCount = studentCount;
        this.rank = rank;
    }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getFacultyAbbr() { return facultyAbbr; }
    public void setFacultyAbbr(String facultyAbbr) { this.facultyAbbr = facultyAbbr; }

    public int getTotalEcoPoints() { return totalEcoPoints; }
    public void setTotalEcoPoints(int totalEcoPoints) { this.totalEcoPoints = totalEcoPoints; }

    public double getTotalCo2Saved() { return totalCo2Saved; }
    public void setTotalCo2Saved(double totalCo2Saved) { this.totalCo2Saved = totalCo2Saved; }

    public int getStudentCount() { return studentCount; }
    public void setStudentCount(int studentCount) { this.studentCount = studentCount; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
}