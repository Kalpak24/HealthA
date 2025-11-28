package com.example.healtha;

public class PhysicalInfoModel {
    public String dob, age, weight, height, gender, bmi;

    public PhysicalInfoModel() {
        // Default constructor required for Firebase
    }

    public PhysicalInfoModel(String dob, String age, String weight, String height, String gender, String bmi) {
        this.dob = dob;
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.gender = gender;
        this.bmi = bmi;
    }
}
