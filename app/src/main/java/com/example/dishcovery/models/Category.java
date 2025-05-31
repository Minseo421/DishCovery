package com.example.dishcovery.models;

public class Category {

    private  String name;
//    private  String id;

    // (optionally) private final String iconUrl;
    public Category(String name) {
        this.name = name;
//        this.id = id;
    }

    public String getName() {
        return name;
    }

//    public String getId() {
//        return id;
//    }
}
