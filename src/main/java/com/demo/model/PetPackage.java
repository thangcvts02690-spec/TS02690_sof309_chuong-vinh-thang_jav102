package com.demo.model;

public class PetPackage {
    private int id;
    private String code;
    private String name;
    private double basePrice;
    private int dailySlots;
    private String petType;

    public PetPackage() {
    }

    public PetPackage(int id, String code, String name, double basePrice, int dailySlots, String petType) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.basePrice = basePrice;
        this.dailySlots = dailySlots;
        this.petType = petType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public int getDailySlots() {
        return dailySlots;
    }

    public void setDailySlots(int dailySlots) {
        this.dailySlots = dailySlots;
    }

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }
}
