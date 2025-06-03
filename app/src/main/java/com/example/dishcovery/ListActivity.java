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
        categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID);
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME);

        if (categoryName == null) {
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.categoryLabel.setText(categoryName);

        firestore = new FirestoreAdaptor();

        binding.rvResults.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );

        firestore.loadRecipes(categoryId, recipes -> {
            recipeList = new ArrayList<>(recipes);  // store full list
            adapter = new RecipeAdaptor(recipeList);
            binding.rvResults.setAdapter(adapter);
        });

        // Default selection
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
                String d = r.getDifficulty().toLowerCase();
                switch (d) {
                    case "easy":
                        return 1;
                    case "medium":
                        return 2;
                    case "hard":
                        return 3;
                    default:
                        return 4;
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
}
