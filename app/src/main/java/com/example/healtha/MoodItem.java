package com.example.healtha;

public class MoodItem {
    private String key;
    private MoodModel model;

    public MoodItem(String key, MoodModel model) {
        this.key = key;
        this.model = model;
    }

    public String getKey() {
        return key;
    }

    public MoodModel getModel() {
        return model;
    }
}
