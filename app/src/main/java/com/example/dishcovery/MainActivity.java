package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.widget.Toast;

import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Recipe;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RecipeAdaptor      adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1) Edge-to-edge
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        // 2) Wire up your category cards
        binding.cardItalian .setOnClickListener(v -> onCategorySelected("Italian"));
        binding.cardKorean  .setOnClickListener(v -> onCategorySelected("Korean"));
        binding.cardThai    .setOnClickListener(v -> onCategorySelected("Thai"));
        binding.cardIndian  .setOnClickListener(v -> onCategorySelected("Indian"));
        binding.cardDessert .setOnClickListener(v -> onCategorySelected("Dessert"));

        // 4) Dummy data to prove it works
        List<Recipe> dummy = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            dummy.add(new Recipe(
                    "id"+i,
                    "Dish " + i,
                    "A yummy sample dish #" + i,
                    Collections.singletonList("")  // placeholder imageUrl
            ));
        }
        adapter = new RecipeAdaptor(dummy);

        binding.rvTopPicks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTopPicks.setAdapter(adapter);
    }

    private void onCategorySelected(String categoryName) {
        // TODO: launch ListActivity with this category
        Toast.makeText(this, "Category: " + categoryName, Toast.LENGTH_SHORT).show();
    }
}