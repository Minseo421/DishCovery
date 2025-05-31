package com.example.dishcovery.models;

public class InstructionStep {
    private int stepNumber;
    private int imageResId;
    private String description;

    public InstructionStep(int stepNumber, int imageResId, String description) {
        this.stepNumber = stepNumber;
        this.imageResId = imageResId;
        this.description = description;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getDescription() {
        return description;
    }
}
