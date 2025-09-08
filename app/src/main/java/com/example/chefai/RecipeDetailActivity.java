package com.example.chefai;


import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RecipeDetailActivity extends AppCompatActivity {

    private TextView titleText, summaryText, instructionsText, ingredientsText;

    private ImageView recipeImage;
    private String API_KEY = "59d559265ac04796b2e6df4807091353"; // Replace with your real Spoonacular API key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        titleText = findViewById(R.id.recipeTitleTextView);
        summaryText = findViewById(R.id.recipeSummaryTextView);
        instructionsText = findViewById(R.id.recipeInstructionsTextView);
        ingredientsText = findViewById(R.id.ingredientsListTextView);
        recipeImage = findViewById(R.id.recipeImageView);


        int recipeId = getIntent().getIntExtra("id", -1);

        if (recipeId != -1) {
            fetchRecipeDetails(recipeId);
        } else {
            Toast.makeText(this, "No recipe ID found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchRecipeDetails(int id) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.spoonacular.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        SpoonacularApi api = retrofit.create(SpoonacularApi.class);
        Call<Recipe> call = api.getRecipeDetails(id, API_KEY);

        call.enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(Call<Recipe> call, Response<Recipe> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Recipe recipe = response.body();
                    titleText.setText(recipe.getTitle());
                    summaryText.setText(Html.fromHtml(recipe.getSummary()));
                    instructionsText.setText(recipe.getInstructions());
                    List<Recipe.Ingredient> ingredientList = recipe.getIngredients();
                    StringBuilder ingredientsBuilder = new StringBuilder();
                    for (Recipe.Ingredient ingredient : ingredientList) {
                        ingredientsBuilder.append("• ").append(ingredient.getOriginal()).append("\n");
                    }
                    ingredientsText.setText(ingredientsBuilder.toString());

                    Glide.with(RecipeDetailActivity.this)
                            .load(recipe.getImage())
                            .into(recipeImage);
                } else {
                    Toast.makeText(RecipeDetailActivity.this, "No recipe data found!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Recipe> call, Throwable t) {
                Toast.makeText(RecipeDetailActivity.this, "Failed to load recipe details", Toast.LENGTH_SHORT).show();
                Log.e("API_ERROR", t.getMessage(), t);
            }
        });
    }
}
