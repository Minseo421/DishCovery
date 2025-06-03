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

        if (categoryName == null) {
            // If no category was passed, just show a toast and finish
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.categoryLabel.setText(categoryName);

        firestore = new FirestoreAdaptor();

        binding.rvResults.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );

        firestore.loadRecipes(categoryId, recipesList -> {
            binding.rvResults.setVisibility(android.view.View.VISIBLE);
            adapter = new RecipeAdaptor(recipesList);
            binding.rvResults.setAdapter(adapter);
        });

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

    }
}