package com.um.earthguardianum.modules.m2_tracker;

import java.util.Locale;

public final class Co2Calculator {

    public enum ActionType {
        SHUTTLE("🚌", "UM shuttle / public transport", "km", 0.08, 10,
                "bus", "vehicle", "public transport", "transport", "train"),
        WALK_CYCLE("🚲", "Walk / cycle", "km", 0.17, 10,
                "bicycle", "bike", "cycling", "shoe", "footwear", "sneaker", "walking"),
        POWER_SAVING("💡", "Power saving", "hours", 0.30, 8,
                "light", "lighting", "lamp", "switch", "electronics", "computer", "laptop"),
        RECYCLING("♻️", "Recycling / waste", "items", 0.10, 5,
                "bottle", "plastic", "recycling", "can", "paper", "cardboard", "container", "waste", "trash");

        public final String emoji;
        public final String label;
        public final String unit;
        public final double kgPerUnit;
        public final int points;
        public final String[] keywords;

        ActionType(String emoji, String label, String unit, double kgPerUnit, int points, String... keywords) {
            this.emoji = emoji;
            this.label = label;
            this.unit = unit;
            this.kgPerUnit = kgPerUnit;
            this.points = points;
            this.keywords = keywords;
        }
    }

    private Co2Calculator() {}

    /** Estimated kg CO2 saved (approximate factors, fine for a course project). */
    public static double carbonSaved(ActionType type, double quantity) {
        return Math.max(0, quantity) * type.kgPerUnit;
    }

    /** Fixed Eco-Points per logged action. */
    public static int ecoPoints(ActionType type) {
        return type.points;
    }

    /** True if an ML Kit label matches the action's keywords. */
    public static boolean labelMatches(ActionType type, String mlKitLabel) {
        String l = mlKitLabel.toLowerCase(Locale.ROOT);
        for (String k : type.keywords) {
            if (l.contains(k)) return true;
        }
        return false;
    }
}
