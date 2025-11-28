package com.example.healtha;

public class ExerciseModel {
    private String name;
    private String description;
    private String image;
    private String time;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    private String key;


    // ✅ Correct no-arg constructor
    public ExerciseModel() {
        // Required for Firebase
    }

    // ✅ Full constructor
    public ExerciseModel(String name, String description, String image, String time) {
        this.name = name;
        this.description = description;
        this.image = image;
        this.time = time;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImage() { return image; }
    public String getTime() { return time; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setImage(String image) { this.image = image; }
    public void setTime(String time) { this.time = time; }
}
