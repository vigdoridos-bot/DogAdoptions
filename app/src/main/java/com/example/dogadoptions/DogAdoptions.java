package com.example.dogadoptions;

public class DogAdoptions {
    private String name;
    private String race;
    private int height;
    private int age;
    private String id;

    public DogAdoptions(String name, String race, int age,int height) {
        this.name = name;
        this.race = race;
        this.age = age;
        this.height=height;
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRace() {
        return race;
    }

    public int getAge() {
        return age;
    }

    public int getHeight() {
        return height;
    }
}