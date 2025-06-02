package com.example.dishcovery.models;

import com.google.firebase.Timestamp;

import java.util.List;

public class Recipe {
    private String id;
    private String name;
    private String description;
    private List<String> ingredients;
    private List<String> steps;
    private List<String> imageNames;
    private String categoryId;
    private long views;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String difficulty;
    private int time;
    private boolean liked = false;

    public Recipe() { }

    public Recipe(
            String name,
            String description,
            List<String> ingredients,
            List<String> steps,
            List<String> imageNames,
            String categoryId,
            String difficulty,
            int time,
            long views
    ) {
        this.name = name;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
        this.imageNames = imageNames;
        this.categoryId = categoryId;
        this.views = views;
        this.createdAt = Timestamp.now();
        this.updatedAt = Timestamp.now();
        this.difficulty = difficulty;
        this.time = time;
    }

    // Getters and setters for all fields…
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }

    public List<String> getSteps() { return steps; }
    public void setSteps(List<String> steps) { this.steps = steps; }

    public List<String> getImageNames() { return imageNames; }
    public void setImageNames(List<String> imageNames) { this.imageNames = imageNames; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public long getViews() { return views; }
    public void setViews(long views) { this.views = views; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getDifficulty() {return difficulty;}

    public void setDifficulty(String difficulty) {this.difficulty = difficulty;}

    public int getTime() {return time;}

    public void setTime(int time) {this.time = time;}

    public boolean isLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }
}
