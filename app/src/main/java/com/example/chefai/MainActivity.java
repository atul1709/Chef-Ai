package com.example.chefai;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST = 100;
    private ImageView imageView;
    private RecyclerView recipeList;
    private Uri imageUri;
    private List<Recipe> recipes = new ArrayList<>();
    private RecipeAdapter adapter;

    private ProgressBar progressBar;

    RelativeLayout loadingLayout;


    private String API_KEY = "59d559265ac04796b2e6df4807091353";// Add your key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        progressBar = findViewById(R.id.progressBar);
        loadingLayout = findViewById(R.id.loadingLayout);


        imageView = findViewById(R.id.imageView);
        recipeList = findViewById(R.id.recipeList);
        Button scanButton = findViewById(R.id.scanButton);
        EditText manualInput = findViewById(R.id.manualInput);
        Button manualSearchButton = findViewById(R.id.manualSearchButton);

        manualSearchButton.setOnClickListener(v -> {

            String ingredient = manualInput.getText().toString().trim();
            if (!ingredient.isEmpty()) {
                fetchRecipes(ingredient); // Call the same function you use after ML scan
            } else {
                Toast.makeText(MainActivity.this, "Please enter an ingredient", Toast.LENGTH_SHORT).show();
            }
        });


        recipeList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(this, recipes);
        recipeList.setAdapter(adapter);

        scanButton.setOnClickListener(v -> openCamera());
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {
            Bitmap photo = (Bitmap) data.getExtras().get("data");
            imageView.setImageBitmap(photo);
            detectIngredient(photo);
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void detectIngredient(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    if (!labels.isEmpty()) {
                        for (ImageLabel label : labels) {
                            String ingredient = label.getText().toLowerCase();
                            if (!ingredient.equals("food") && !ingredient.equals("ingredient") && !ingredient.equals("dish")) {
                                Toast.makeText(this, "Detected: " + ingredient, Toast.LENGTH_SHORT).show();
                                fetchRecipes(ingredient);
                                return;
                            }
                        }
                        askForManualIngredient(); // fallback
                    } else {
                        askForManualIngredient(); // fallback
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Detection failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }



    private void fetchRecipes(String ingredient) {
        loadingLayout.setVisibility(View.VISIBLE);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.spoonacular.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        SpoonacularApi api = retrofit.create(SpoonacularApi.class);
        Call<List<Recipe>> call = api.getRecipesByIngredient(ingredient, API_KEY, 10);
        call.enqueue(new Callback<List<Recipe>>() {
            @Override
            public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> response) {
                loadingLayout.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    recipes.clear();
                    recipes.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    Log.d("Recipes", "Fetched: " + recipes.size());
                    for (Recipe r : recipes) {
                        Log.d("Recipe", r.getTitle() + " | " + r.getImage());
                    }

                } else {
                    Log.e("API", "Empty or failed response");
                }
            }

            @Override
            public void onFailure(Call<List<Recipe>> call, Throwable t) {
                loadingLayout.setVisibility(View.GONE);
                Log.e("API Error", t.getMessage());
            }
        });
    }


    private void askForManualIngredient() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Ingredient");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String manualIngredient = input.getText().toString().trim();
            if (!manualIngredient.isEmpty()) {
                fetchRecipes(manualIngredient.toLowerCase());
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

}
