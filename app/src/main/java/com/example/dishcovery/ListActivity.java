package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.LikedRecipesAdaptor;
import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityListBinding;
import com.example.dishcovery.models.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ListActivity extends AppCompatActivity {
    public static final String EXTRA_CATEGORY_ID = "categoryId";
    public static final String EXTRA_CATEGORY_NAME = "categoryName";
    public static final String EXTRA_LIKED_MODE = "likedMode";


    private RecipeAdaptor adapter;
    private String categoryId;
    private String categoryName;
    private ActivityListBinding binding;
    private FirestoreAdaptor firestore;

    private List<Recipe> recipeList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        Intent intent = getIntent();
        boolean likedMode = intent.getBooleanExtra(EXTRA_LIKED_MODE, false);
        categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID);
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME);
        String query = intent.getStringExtra("searchQuery");

        firestore = new FirestoreAdaptor();

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.btnLiked).setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(ListActivity.EXTRA_LIKED_MODE, true);
            startActivity(i);
        });

        if(likedMode){
            LikedMode();
            return;
        }

        if (query != null) {
            validateQuery(query);
            query = formatQuery(query);
            binding.categoryLabel.setText(new StringBuilder().append("Search: “").append(query).append("”").toString());
            binding.rvResults.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            );
            searchRecipes(query);
        } else if (categoryName != null) {
            binding.categoryLabel.setText(categoryName);


            binding.rvResults.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            );

            firestore.loadRecipes(categoryId, recipes -> {
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
                recipeList = new ArrayList<>(recipes);
                Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();
            });

        } else {
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

    }

    private String formatQuery(String query){
        if (query == null || query.isEmpty()) {
            return "";
        }

        String[] words = query.split("\\s+"); // Split the string by one or more spaces
        StringBuilder formattedQuery = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.length() > 0) {
                // Capitalize the first letter of the word
                formattedQuery.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1));
            }
            if (i < words.length - 1) {
                formattedQuery.append(" "); // Add space between words
            }
        }
        return formattedQuery.toString();
    }
    private void validateQuery(String query) {
        if (query == null || query.isEmpty()) {
            Toast.makeText(this, "No search query provided", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void searchRecipes(String query) {
        firestore.searchRecipes(query, results -> {
            if (results.isEmpty()) {
                Toast.makeText(
                        ListActivity.this,
                        "No results for “" + query + "”",
                        Toast.LENGTH_SHORT
                ).show();
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
            } else {
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
                recipeList = results;
                Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();

            }
        });
    }

    private void setupSorting() {
        binding.btnSortAlphabet.setImageResource(R.drawable.o_selected_alphabet);
        binding.btnSortDifficulty.setImageResource(R.drawable.x_selected_difficulty);
        binding.btnSortTime.setImageResource(R.drawable.x_selected_time);

        binding.btnSortAlphabet.setOnClickListener(v -> {
            binding.btnSortAlphabet.setImageResource(R.drawable.o_selected_alphabet);
            binding.btnSortDifficulty.setImageResource(R.drawable.x_selected_difficulty);
            binding.btnSortTime.setImageResource(R.drawable.x_selected_time);

            Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
            adapter.setRecipes(recipeList);
        });

        binding.btnSortDifficulty.setOnClickListener(v -> {
            binding.btnSortAlphabet.setImageResource(R.drawable.x_selected_alphabet);
            binding.btnSortDifficulty.setImageResource(R.drawable.o_selected_difficulty);
            binding.btnSortTime.setImageResource(R.drawable.x_selected_time);

            Collections.sort(recipeList, Comparator.comparingInt(r -> {
                switch (r.getDifficulty().toLowerCase()) {
                    case "easy": return 1;
                    case "medium": return 2;
                    case "hard": return 3;
                    default: return 4;
                }
            }));
            adapter.setRecipes(recipeList);
        });

        binding.btnSortTime.setOnClickListener(v -> {
            binding.btnSortAlphabet.setImageResource(R.drawable.x_selected_alphabet);
            binding.btnSortDifficulty.setImageResource(R.drawable.x_selected_difficulty);
            binding.btnSortTime.setImageResource(R.drawable.o_selected_time);

            Collections.sort(recipeList, Comparator.comparingInt(Recipe::getTime));
            adapter.setRecipes(recipeList);
        });
    }

    public void LikedMode(){
            binding.categoryLabel.setText("Liked Recipes");

            binding.rvResults.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            );

            List<String> likedIds = new ArrayList<>(LikedRecipesAdaptor.getAll(this));
            List<Recipe> likedRecipes = new ArrayList<>();

            if (likedIds.isEmpty()) {
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
                return;
            }

            final int total = likedIds.size();
            final int[] loaded = {0};

            for (String id : likedIds) {
                firestore.getRecipeById(id, recipe -> {
                    loaded[0]++;
                    if (recipe != null) likedRecipes.add(recipe);

                    if (loaded[0] == total) {
                        if (likedRecipes.isEmpty()) {
                            binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                            binding.rvResults.setVisibility(android.view.View.GONE);
                        } else {
                            recipeList = likedRecipes;
                            Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                            adapter = new RecipeAdaptor(recipeList);
                            binding.rvResults.setAdapter(adapter);
                            setupSorting();
                            binding.rvResults.setVisibility(android.view.View.VISIBLE);
                        }
                    }
                });
            }

    }


}