package com.example.dishcovery.models;

public class Category {

    private  String name;

    // (optionally) private final String iconUrl;
    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
