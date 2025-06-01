package com.example.dishcovery;

import android.app.Activity;
import android.app.ListActivity;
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

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Category;
import com.example.dishcovery.models.Recipe;
import com.google.firebase.firestore.FirebaseFirestore;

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

        /*
        * FOLLOWING IS JUST DUMMY DATA FOR TESTING
        * TODO: replace with firestore data
        * */
        List<Recipe> dummy = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            dummy.add(new Recipe(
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
//        adapter = new RecipeAdaptor(dummy);

        // 3) Configure the RecyclerView’s LayoutManager now (no adapter yet)
        binding.rvTopPicks.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );

        // 4) Fetch “Top Picks” from Firestore. Once they arrive, construct and set the adapter.
        firestore.loadTopPicks(10, recipesList -> {
            // This callback runs on the main thread. We now have a List<Recipe> in recipesList.

            binding.rvTopPicks.setVisibility(android.view.View.VISIBLE);

            // 5) Create the adapter now that we have data
            adapter = new RecipeAdaptor(recipesList);

            // 6) Give it to the RecyclerView
            binding.rvTopPicks.setAdapter(adapter);
        });

    }

    public void onCategoryClicked(View view) {
        String categoryName = view.getTag().toString();
        onCategorySelected(new Category(categoryName));
    }

    private void onCategorySelected(Category category) {
        // TODO: launch ListActivity with this category
        Toast.makeText(this, category.getName().toUpperCase(), Toast.LENGTH_SHORT).show();

        // 1. Create an Intent to start ListActivity
        Intent intent = new Intent(this, CategoryActivity.class);

        // 2. Put the Category’s ID (or name) as an extra
        //    For example, if Category has getId() (a String):
        //intent.putExtra("categoryId", category.getId());
        intent.putExtra("categoryName", category.getName());

        // 3. Launch ListActivity
        startActivity(intent);
    }
}