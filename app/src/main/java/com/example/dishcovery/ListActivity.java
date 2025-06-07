package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.utils.HistoryStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Shows a filtered/sorted list of recipes: by category, search query,
 * liked recipes, or recently viewed history.
 */
public class ListActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID   = "categoryId";
    public static final String EXTRA_CATEGORY_NAME = "categoryName";
    public static final String EXTRA_LIKED_MODE    = "likedMode";
    public static final String EXTRA_HISTORY_MODE  = "historyMode";

    private ActivityListBinding binding;
    private FirestoreAdaptor       firestore;
    private RecipeAdaptor          adapter;

    private String  categoryId;
    private String  categoryName;
    private String  searchQuery;
    private boolean likedMode;
    private boolean historyMode;

    private final List<Recipe> recipeList = new ArrayList<>();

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

        // read Intent extras and init Firestore
        parseIntentExtras();
        initFirestore();

        // wire up navigation buttons (Home, Liked, History)
        setupNavigationButtons();

        // decide which list to show
        decideDisplayMode();
    }

    /** Read Intent extras into fields. */
    private void parseIntentExtras() {
        Intent intent = getIntent();
        likedMode    = intent.getBooleanExtra(EXTRA_LIKED_MODE, false);
        historyMode  = intent.getBooleanExtra(EXTRA_HISTORY_MODE, false);
        categoryId   = intent.getStringExtra(EXTRA_CATEGORY_ID);
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME);
        searchQuery  = intent.getStringExtra("searchQuery");
    }

    /** Initialize Firestore adaptor. */
    private void initFirestore() {
        firestore = new FirestoreAdaptor();
    }

    /** Wire up Home, Liked, and History buttons in the toolbar. */
    private void setupNavigationButtons() {
        binding.taskbar.btnHome.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class))
        );
        binding.taskbar.btnLiked.setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(EXTRA_LIKED_MODE, true);
            startActivity(i);
        });
        binding.taskbar.btnHistory.setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(EXTRA_HISTORY_MODE, true);
            startActivity(i);
        });
    }

    /** Choose which data set to display based on Intent flags. */
    private void decideDisplayMode() {
        if (likedMode) {
            handleLikedMode();
        } else if (historyMode) {
            handleHistoryMode();
        } else {
            handleCategoryOrSearchMode();
        }
    }

    /** Show only liked recipes, or a no-results placeholder. */
    private void handleLikedMode() {
        binding.categoryLabel.setText("Liked Recipes");
        initRecyclerView();
        List<String> ids = new ArrayList<>(LikedRecipesAdaptor.getAll(this));
        if (ids.isEmpty()) {
            showNoResults();
            return;
        }
        firestore.getRecipesByIds(ids, recipes -> {
            if (recipes.isEmpty()) showNoResults();
            else                   displayRecipes(recipes);
        });
    }

    /** Show recently viewed recipes in history order, or no-results. */
    private void handleHistoryMode() {
        binding.categoryLabel.setText("Recently Viewed");
        initRecyclerView();
        List<String> ids = new ArrayList<>(HistoryStorage.getHistory(this));
        if (ids.isEmpty()) {
            showNoResults();
            return;
        }
        firestore.getRecipesByIds(ids, recipes -> {
            if (recipes.isEmpty()) {
                showNoResults();
            } else {
                // preserve original history order
                List<Recipe> ordered = orderByIdList(recipes, ids);
                displayRecipes(ordered);
            }
        });
    }

    /** Show search results if query provided, otherwise category list. */
    private void handleCategoryOrSearchMode() {
        initRecyclerView();
        if (searchQuery != null) {
            validateQuery(searchQuery);
            String formatted = formatQuery(searchQuery);
            binding.categoryLabel.setText("Search: “" + formatted + "”");
            searchRecipes(formatted);
        }
        else if (categoryName != null) {
            binding.categoryLabel.setText(categoryName);
            loadCategoryRecipes();
        }
        else {
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /** Fetch and display all recipes in a category, sorted alphabetically. */
    private void loadCategoryRecipes() {
        firestore.loadRecipes(categoryId, recipes -> {
            displayRecipes(sortedByName(recipes));
        });
    }

    /** Perform a Firestore search, show results or no-results. */
    private void searchRecipes(String query) {
        firestore.searchRecipes(query, results -> {
            if (results.isEmpty()) showNoResults();
            else                   displayRecipes(sortedByName(results));
        });
    }

    /** Initialize RecyclerView layout manager. */
    private void initRecyclerView() {
        binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
    }

    /** Hide list and show a “no results” image. */
    private void showNoResults() {
        binding.imgNoResults.setVisibility(View.VISIBLE);
        binding.rvResults.setVisibility(View.GONE);
    }

    /**
     * Sort, set adapter, wire up sorting buttons, and show list.
     * @param recipes list of Recipe objects to display
     */
    private void displayRecipes(List<Recipe> recipes) {
        recipeList.clear();
        recipeList.addAll(recipes);
        adapter = new RecipeAdaptor(recipeList);
        binding.rvResults.setAdapter(adapter);
        setupSortingButtons();
        binding.imgNoResults.setVisibility(View.GONE);
        binding.rvResults.setVisibility(View.VISIBLE);
    }

    /** Wire up the three sort buttons with initial states. */
    private void setupSortingButtons() {
        // default: alphabet selected
        binding.btnSortAlphabet.setImageResource(R.drawable.o_selected_alphabet);
        binding.btnSortDifficulty.setImageResource(R.drawable.x_selected_difficulty);
        binding.btnSortTime.setImageResource(R.drawable.x_selected_time);

        binding.btnSortAlphabet.setOnClickListener(v -> sortAlphabet());
        binding.btnSortDifficulty.setOnClickListener(v -> sortDifficulty());
        binding.btnSortTime.setOnClickListener(v -> sortTime());
    }

    /** Sort by name (A→Z). */
    private void sortAlphabet() {
        Collections.sort(recipeList, Comparator.comparing(
                Recipe::getName, String.CASE_INSENSITIVE_ORDER));
        adapter.setRecipes(recipeList);
        updateSortIcons("alphabet");
    }

    /** Sort by difficulty (Easy→Hard). */
    private void sortDifficulty() {
        Collections.sort(recipeList, Comparator.comparingInt(r -> {
            switch (r.getDifficulty().toLowerCase()) {
                case "easy":   return 1;
                case "medium": return 2;
                case "hard":   return 3;
                default:       return 4;
            }
        }));
        adapter.setRecipes(recipeList);
        updateSortIcons("difficulty");
    }

    /** Sort by cooking time (shortest→longest). */
    private void sortTime() {
        Collections.sort(recipeList, Comparator.comparingInt(Recipe::getTime));
        adapter.setRecipes(recipeList);
        updateSortIcons("time");
    }

    /** Update sort button icons based on current sort. */
    private void updateSortIcons(String selected) {
        binding.btnSortAlphabet.setImageResource(
                selected.equals("alphabet")
                        ? R.drawable.o_selected_alphabet
                        : R.drawable.x_selected_alphabet
        );
        binding.btnSortDifficulty.setImageResource(
                selected.equals("difficulty")
                        ? R.drawable.o_selected_difficulty
                        : R.drawable.x_selected_difficulty
        );
        binding.btnSortTime.setImageResource(
                selected.equals("time")
                        ? R.drawable.o_selected_time
                        : R.drawable.x_selected_time
        );
    }

    /** If query is empty/null, abort. */
    private void validateQuery(String q) {
        if (q == null || q.isEmpty()) {
            Toast.makeText(this, "No search query provided", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /** Capitalize the first letter of each word in the query. */
    private String formatQuery(String query) {
        String[] words = query.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            sb.append(Character.toUpperCase(w.charAt(0)))
                    .append(w.substring(1));
            if (i < words.length - 1) sb.append(" ");
        }
        return sb.toString();
    }

    /** Sort a list of recipes by name (case-insensitive). */
    private List<Recipe> sortedByName(List<Recipe> list) {
        List<Recipe> copy = new ArrayList<>(list);
        Collections.sort(copy, Comparator.comparing(
                Recipe::getName, String.CASE_INSENSITIVE_ORDER));
        return copy;
    }

    /** Order recipes to match the given ID order. */
    private List<Recipe> orderByIdList(List<Recipe> recipes, List<String> idOrder) {
        List<Recipe> ordered = new ArrayList<>();
        for (String id : idOrder) {
            for (Recipe r : recipes) {
                if (r.getId().equals(id)) {
                    ordered.add(r);
                    break;
                }
            }
        }
        return ordered;
    }
}
