package com.example.dishcovery.models;

public class Category {

    private final String id;
    private final String name;

    // (optionally) private final String iconUrl;
    public Category(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
