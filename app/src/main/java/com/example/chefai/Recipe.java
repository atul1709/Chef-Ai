package com.example.chefai;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Recipe {
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("image")
    private String image;

    @SerializedName("extendedIngredients")
    private List<Ingredient> ingredients;

    private String summary;
    private String instructions;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getImage() { return image; }
    public String getSummary() { return summary; }
    public String getInstructions() { return instructions; }
    public List<Ingredient> getIngredients() { return ingredients; }

    public static class Ingredient {
        private String original;

        public String getOriginal() { return original; }
    }

    public Recipe(String title, String image) {
        this.title = title;
        this.image = image;
    }

}





