package com.example.dishcovery;

import android.app.Activity;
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

public class ListActivity extends AppCompatActivity {
    public static final String EXTRA_CATEGORY_ID   = "categoryId";
    public static final String EXTRA_CATEGORY_NAME = "categoryName";

    private RecipeAdaptor adapter;
    private String categoryId;
    private String categoryName;
    private ActivityListBinding binding;
    private FirestoreAdaptor firestore;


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
        String query = intent.getStringExtra("searchQuery");

        firestore = new FirestoreAdaptor();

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

            firestore.loadRecipes(categoryId, recipesList -> {
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
                adapter = new RecipeAdaptor(recipesList);
                binding.rvResults.setAdapter(adapter);
            });
        } else {
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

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
                //binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvResults.setVisibility(android.view.View.GONE);
            } else {
                binding.rvResults.setVisibility(android.view.View.VISIBLE);
                adapter = new RecipeAdaptor(results);
                binding.rvResults.setAdapter(adapter);
            }
        });

    }
}