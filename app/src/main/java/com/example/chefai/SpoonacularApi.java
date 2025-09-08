package com.example.chefai;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface SpoonacularApi {
    @GET("recipes/findByIngredients")
    Call<List<Recipe>> getRecipesByIngredient(
            @Query("ingredients") String ingredient,
            @Query("apiKey") String apiKey,
            @Query("number") int number
    );
    @GET("recipes/{id}/information")
    Call<Recipe> getRecipeDetails(
            @Path("id") int id,
            @Query("apiKey") String apiKey
    );
}
