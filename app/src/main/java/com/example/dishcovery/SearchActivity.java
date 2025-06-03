package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.databinding.ActivitySearchBinding;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private FirestoreAdaptor firestore;
    private RecipeAdaptor adapter;
    private ActivitySearchBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        String temp = getIntent().getStringExtra("searchQuery");
        validateQuery(temp);

        String query = formatQuery(temp);

        binding.tvSearchResults.setText(new StringBuilder().append("Search: “").append(query).append("”").toString());

        firestore = new FirestoreAdaptor();

        binding.rvSearchResults.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );

        searchRecipes(query);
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
                        SearchActivity.this,
                        "No results for “" + query + "”",
                        Toast.LENGTH_SHORT
                ).show();
                binding.imgNoResults.setVisibility(android.view.View.VISIBLE);
                binding.rvSearchResults.setVisibility(android.view.View.GONE);
            } else {
                binding.rvSearchResults.setVisibility(android.view.View.VISIBLE);
                adapter = new RecipeAdaptor(results);
                binding.rvSearchResults.setAdapter(adapter);
            }
        });

    }

}