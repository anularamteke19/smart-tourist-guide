package com.SmartTouristGuide;

public class Place {
    private String placeName;
    private String description;
    private String activities;
    private int daysRequired;

    public Place(String placeName, String description, String activities, int daysRequired) {
        this.placeName = placeName;
        this.description = description;
        this.activities = activities;
        this.daysRequired = daysRequired;
    }

    public String getPlaceName() { return placeName; }
    public String getDescription() { return description; }
    public String getActivities() { return activities; }
    public int getDaysRequired() { return daysRequired; }
}
