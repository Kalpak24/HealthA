package com.example.healtha;

import java.util.List;

public class ScheduleModel {

    public List<String> days;
    public String time;
    public String activity;
    public boolean reminder;

    public ScheduleModel() {
        // Required for Firebase
    }

    public ScheduleModel(List<String> days, String time, String activity, boolean reminder) {
        this.days = days;
        this.time = time;
        this.activity = activity;
        this.reminder = reminder;
    }

    // Getters
    public List<String> getDays() {
        return days;
    }

    public String getTime() {
        return time;
    }

    public String getActivity() {
        return activity;
    }

    public boolean isReminder() {
        return reminder;
    }

    // Setters
    public void setDays(List<String> days) {
        this.days = days;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public void setReminder(boolean reminder) {
        this.reminder = reminder;
    }

    // Optional: for debugging/logging
    @Override
    public String toString() {
        return "ScheduleModel{" +
                "days=" + days +
                ", time='" + time + '\'' +
                ", activity='" + activity + '\'' +
                ", reminder=" + reminder +
                '}';
    }
}
