package com.carlocation.models;

public class Car {

    private int id;
    private String brand;
    private String model;
    private int year;
    private String plate;
    private double dailyRate;
    private String imagePath;
    private String status;

    public Car() {}

    public Car(String brand, String model, int year, String plate, double dailyRate) {
        this.brand = brand; this.model = model; this.year = year;
        this.plate = plate; this.dailyRate = dailyRate;
        this.status = "available";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() { return brand + " " + model + " (" + plate + ")"; }
}
