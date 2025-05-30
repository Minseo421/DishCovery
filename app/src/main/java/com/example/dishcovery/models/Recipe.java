package com.example.dishcovery.models;

import java.util.Collections;
import java.util.List;

public class Recipe {

    private String name;
    private String id;
    private String description;
    private List<String> ingredients;
    private List<String> steps;
    private List<String> imageUrls;

    public Recipe(String id, String name, String description, List<String> imageUrls) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.ingredients = Collections.emptyList();
        this.steps       = Collections.emptyList();
        this.imageUrls   = imageUrls;
    }

    public String getName() {
        return this.name;
    }

    public String getId() {
        return this.id;
    }

    public List<String> getImageUrls(){
        return this.imageUrls;
    }


}
