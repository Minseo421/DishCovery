package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;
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

/**
 * Main screen showing top picks, category cards, search, and navigation.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private RecipeAdaptor      adapter;
    private FirestoreAdaptor   firestore;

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

        initFirestore();
        setupTopPicksList();
        loadTopPicks(10);
        setupCategoryCards();
        setupSearch();
        setupNavButtons();
    }

    /** Initialize Firestore adaptor instance. */
    private void initFirestore() {
        firestore = new FirestoreAdaptor();
    }

    /** Configure RecyclerView layout. */
    private void setupTopPicksList() {
        binding.rvTopPicks.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        );
    }

    /** Request top picks from Firestore and display them. */
    private void loadTopPicks(int count) {
        firestore.loadTopPicks(count, recipes -> {
            binding.rvTopPicks.setVisibility(android.view.View.VISIBLE);
            adapter = new RecipeAdaptor(recipes);
            binding.rvTopPicks.setAdapter(adapter);
        });
    }

    /** Wire up each cuisine card to open its list. */
    private void setupCategoryCards() {
        binding.cardItalian.setOnClickListener(v -> openCategory("Italian", "CAT_Italian"));
        binding.cardKorean.setOnClickListener(v -> openCategory("Korean", "CAT_Korean"));
        binding.cardThai.setOnClickListener(v -> openCategory("Thai", "CAT_Thai"));
        binding.cardIndian.setOnClickListener(v -> openCategory("Indian", "CAT_Indian"));
        binding.cardDessert.setOnClickListener(v -> openCategory("Dessert", "CAT_Dessert"));
    }

    /** Launch ListActivity for the given category, or show error if ID missing. */
    private void openCategory(String name, String id) {
        if (id == null) {
            Toast.makeText(this, "Category ID not set for " + name, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ListActivity.class);
        intent.putExtra(ListActivity.EXTRA_CATEGORY_ID,   id);
        intent.putExtra(ListActivity.EXTRA_CATEGORY_NAME, name);
        startActivity(intent);
    }

    /** Configure search view to launch ListActivity on submit. */
    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(
                new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        binding.searchBar.clearFocus();
                        Intent intent = new Intent(MainActivity.this, ListActivity.class);
                        intent.putExtra("searchQuery", query);
                        startActivity(intent);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        // No live filtering
                        return false;
                    }
                }
        );
    }

    /** Wire up Home, Liked, and History navigation buttons. */
    private void setupNavButtons() {
        binding.taskbar.btnHome.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class))
        );

        binding.taskbar.btnLiked.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra(ListActivity.EXTRA_LIKED_MODE, true);
            startActivity(intent);
        });

        binding.taskbar.btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListActivity.class);
            intent.putExtra(ListActivity.EXTRA_HISTORY_MODE, true);
            startActivity(intent);
        });
    }
}
