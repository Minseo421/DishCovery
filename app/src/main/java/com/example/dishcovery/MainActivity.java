package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.SearchView.OnQueryTextListener;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Category;
import com.example.dishcovery.models.Recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RecipeAdaptor adapter;
    private FirestoreAdaptor firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        firestore = new FirestoreAdaptor();

        binding.rvTopPicks.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );

        firestore.loadTopPicks(10, recipesList -> {

            binding.rvTopPicks.setVisibility(android.view.View.VISIBLE);

            adapter = new RecipeAdaptor(recipesList);

            binding.rvTopPicks.setAdapter(adapter);
        });

        binding.cardItalian.setOnClickListener(v ->
                openCategory("Italian", "CAT_Italian")
        );
        binding.cardKorean.setOnClickListener(v ->
                openCategory("Korean", "CAT_Korean")
        );
        binding.cardThai.setOnClickListener(v ->
                openCategory("Thai", "CAT_Thai")
        );
        binding.cardIndian.setOnClickListener(v ->
                openCategory("Indian", "CAT_Indian")
        );
        binding.cardDessert.setOnClickListener(v ->
                openCategory("Dessert", "CAT_Dessert")
        );

        binding.searchView.setOnQueryTextListener(
                new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        binding.searchBar.clearFocus();

                        Intent i = new Intent(MainActivity.this, ListActivity.class);
                        i.putExtra("searchQuery", query);
                        startActivity(i);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        // We are not doing live-filtering here, so do nothing.
                        return false;
                    }
                }
        );

        //TODO USE VIEWHOLDERS OR VIEWBINDING FOR THE BELOW

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.btnLiked).setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra(ListActivity.EXTRA_LIKED_MODE, true);
            startActivity(intent);
        });

    }

    private void openCategory(String categoryName, String categoryId) {
        if (categoryId == null) {
            Toast.makeText(
                    this,
                    "Category ID not set for " + categoryName,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        Intent i = new Intent(this, ListActivity.class);
        i.putExtra(ListActivity.EXTRA_CATEGORY_ID, categoryId);
        i.putExtra(ListActivity.EXTRA_CATEGORY_NAME, categoryName);
        startActivity(i);
    }

}