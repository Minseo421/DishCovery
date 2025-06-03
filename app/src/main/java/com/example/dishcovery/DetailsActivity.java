package com.example.dishcovery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.InstructionAdaptor;
import com.example.dishcovery.models.InstructionStep;
import com.example.dishcovery.databinding.ActivityDetailsBinding;
import com.example.dishcovery.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID   = "recipeId";

    private String recipeId;
    private String recipeName;
    private ActivityDetailsBinding binding;
    private FirestoreAdaptor firestore;

    private Recipe recipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        Intent intent = getIntent();
        recipeId = intent.getStringExtra(EXTRA_RECIPE_ID);

        if (recipeId == null) {
            // If no category was passed, just show a toast and finish
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        firestore = new FirestoreAdaptor();

        firestore.getRecipeById(recipeId, recipe -> {
            if (recipe != null) {
                binding.tvRecipeTitle.setText(recipe.getName());
                binding.tvRecipeDifficulty.setText(recipe.getDifficulty().substring(0, 1).toUpperCase() + recipe.getDifficulty().substring(1));
                binding.tvRecipeTime.setText(recipe.getTime() + " mins");
                String fullName = recipe.getImageNames().get(0);

                String baseName = fullName;
                int dotIndex = fullName.lastIndexOf('.');
                if (dotIndex > 0) {
                    baseName = fullName.substring(0, dotIndex);
                }
                int drawableId = getResources().getIdentifier(baseName, "drawable", getPackageName());
                binding.imgRecipe.setImageResource(drawableId);
            } else {
                Toast.makeText(this, "Failed to load recipe", Toast.LENGTH_SHORT).show();
                finish();
            }

            binding.tvRecipeTitle.setText(recipe.getName());
            binding.tvRecipeDifficulty.setText(recipe.getDifficulty().substring(0, 1).toUpperCase() + recipe.getDifficulty().substring(1));
            binding.tvRecipeTime.setText(recipe.getTime() + " mins");
            String fullName = recipe.getImageNames().get(0);

            String baseName = fullName;
            int dotIndex = fullName.lastIndexOf('.');
            if (dotIndex > 0) {
                baseName = fullName.substring(0, dotIndex);
            }
            int drawableId = getResources().getIdentifier(baseName, "drawable", getPackageName());
            binding.imgRecipe.setImageResource(drawableId);
        });

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.btnLiked).setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(ListActivity.EXTRA_LIKED_MODE, true);
            startActivity(i);
        });


    }


}