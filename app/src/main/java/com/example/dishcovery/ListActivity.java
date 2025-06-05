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
import com.example.dishcovery.utils.HistoryStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ListActivity extends AppCompatActivity {
    public static final String EXTRA_CATEGORY_ID = "categoryId";
    public static final String EXTRA_CATEGORY_NAME = "categoryName";
    public static final String EXTRA_LIKED_MODE = "likedMode";
    public static final String EXTRA_HISTORY_MODE = "historyMode";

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

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        boolean likedMode = intent.getBooleanExtra(EXTRA_LIKED_MODE, false);
        boolean historyMode = intent.getBooleanExtra(EXTRA_HISTORY_MODE, false);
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

        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(ListActivity.EXTRA_HISTORY_MODE, true);
            startActivity(i);
        });

        if (likedMode) {
            LikedMode();
            return;
        }

        if (historyMode) {
            HistoryMode();
            return;
        }

        if (query != null) {
            validateQuery(query);
            query = formatQuery(query);
            binding.categoryLabel.setText("Search: “" + query + "”");
            binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
            searchRecipes(query);
        } else if (categoryName != null) {
            binding.categoryLabel.setText(categoryName);
            binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
            firestore.loadRecipes(categoryId, recipes -> {
                recipeList = new ArrayList<>(recipes);
                Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();
            });
        } else {
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private String formatQuery(String query) {
        if (query == null || query.isEmpty()) return "";
        String[] words = query.split("\\s+");
        StringBuilder formattedQuery = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (!words[i].isEmpty()) {
                formattedQuery.append(Character.toUpperCase(words[i].charAt(0)))
                        .append(words[i].substring(1));
            }
            if (i < words.length - 1) formattedQuery.append(" ");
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
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
            } else {
                recipeList = results;
                Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
            }
        });
    }

    private void setupSorting() {
        binding.btnSortAlphabet.setImageResource(R.drawable.o_selected_alphabet);
        binding.btnSortDifficulty.setImageResource(R.drawable.x_selected_difficulty);
        binding.btnSortTime.setImageResource(R.drawable.x_selected_time);

        binding.btnSortAlphabet.setOnClickListener(v -> {
            Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
            adapter.setRecipes(recipeList);
            updateSortIcons("alphabet");
        });

        binding.btnSortDifficulty.setOnClickListener(v -> {
            Collections.sort(recipeList, Comparator.comparingInt(r -> {
                switch (r.getDifficulty().toLowerCase()) {
                    case "easy": return 1;
                    case "medium": return 2;
                    case "hard": return 3;
                    default: return 4;
                }
            }));
            adapter.setRecipes(recipeList);
            updateSortIcons("difficulty");
        });

        binding.btnSortTime.setOnClickListener(v -> {
            Collections.sort(recipeList, Comparator.comparingInt(Recipe::getTime));
            adapter.setRecipes(recipeList);
            updateSortIcons("time");
        });
    }

    private void updateSortIcons(String selected) {
        binding.btnSortAlphabet.setImageResource(
                selected.equals("alphabet") ? R.drawable.o_selected_alphabet : R.drawable.x_selected_alphabet);
        binding.btnSortDifficulty.setImageResource(
                selected.equals("difficulty") ? R.drawable.o_selected_difficulty : R.drawable.x_selected_difficulty);
        binding.btnSortTime.setImageResource(
                selected.equals("time") ? R.drawable.o_selected_time : R.drawable.x_selected_time);
    }

    public void LikedMode() {
        binding.categoryLabel.setText("Liked Recipes");
        binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
        List<String> likedIds = new ArrayList<>(LikedRecipesAdaptor.getAll(this));
        if (likedIds.isEmpty()) {
            binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
            binding.rvResults.setVisibility(android.view.View.GONE);
            return;
        }

        firestore.getRecipesByIds(likedIds, recipes -> {
            if (recipes.isEmpty()) {
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
            } else {
                recipeList = new ArrayList<>(recipes);
                Collections.sort(recipeList, Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
            }
        });
    }

    public void HistoryMode() {
        binding.categoryLabel.setText("Recently Viewed");
        binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
        List<String> historyIds = new ArrayList<>(HistoryStorage.getHistory(this));
        if (historyIds.isEmpty()) {
            binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
            binding.rvResults.setVisibility(android.view.View.GONE);
            return;
        }

        firestore.getRecipesByIds(historyIds, recipes -> {
            if (recipes.isEmpty()) {
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
            } else {
                List<Recipe> sorted = new ArrayList<>();
                for (String id : historyIds) {
                    for (Recipe r : recipes) {
                        if (r.getId().equals(id)) {
                            sorted.add(r);
                            break;
                        }
                    }
                }
                recipeList = sorted;
                adapter = new RecipeAdaptor(recipeList);
                binding.rvResults.setAdapter(adapter);
                setupSorting();
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
            }
        });
    }
}
