package com.example.dishcovery;

import android.app.Activity;
import android.app.ListActivity;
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
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityCategoryBinding;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {
    public static final String EXTRA_CATEGORY_ID   = "categoryId";
    public static final String EXTRA_CATEGORY_NAME = "categoryName";

    private RecipeAdaptor adapter;
    private String categoryId;
    private String categoryName;
    private com.example.dishcovery.databinding.ActivityCategoryBinding binding;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });
        Intent intent = getIntent();
        //categoryId   = intent.getStringExtra(EXTRA_CATEGORY_ID);
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME);

        if (categoryName == null) {
            // If no category was passed, just show a toast and finish
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.categoryLabel.setText(categoryName);

        //TODO SETUP REAL DATA THIS IS TEMPORARY
        List<Recipe> dummyRecipes = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            dummyRecipes.add(new Recipe(
                    "name"+i,
                    "A yummy sample dish #" + i,
                    Collections.singletonList(""),  // placeholder ingredients
                    Collections.singletonList(""),  // placeholder steps
                    Collections.singletonList(""),  // placeholder imageUrl
                    "category"+i,
                    "easy",
                    30,
                    i
            ));
        }

        adapter = new RecipeAdaptor(dummyRecipes);

        binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvResults.setAdapter(adapter);

        // 5) — LATER — Replace the dummy block with Firestore query:
        //    FirestoreAdapter firestore = new FirestoreAdapter();
        //    firestore.loadRecipes(categoryId, recipesList -> {
        //        runOnUiThread(() -> adapter.setRecipes(recipesList));
        //    });
    }
}