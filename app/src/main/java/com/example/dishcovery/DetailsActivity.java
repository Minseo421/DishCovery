package com.example.dishcovery;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.TextView;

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

                List<String> ingredients = recipe.getIngredients();

                for (int i = 0; i < ingredients.size(); i += 2) {
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    ));

                    row.addView(makeIngredientTextView(ingredients.get(i), true));

                    if (i + 1 < ingredients.size()) {
                        row.addView(makeIngredientTextView(ingredients.get(i + 1), false));
                    } else {
                        // add empty slot to balance the row
                        TextView spacer = new TextView(this);
                        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                        row.addView(spacer);
                    }

                    binding.ingredientsBox.addView(row);
                }



                binding.rvInstructions.setLayoutManager(new LinearLayoutManager(this));
                InstructionAdaptor instructionAdaptor = new InstructionAdaptor(recipe.getSteps());
                binding.rvInstructions.setAdapter(instructionAdaptor);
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

    private TextView makeIngredientTextView(String text, boolean isLeft) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(4, 4, 4, 4);
        tv.setLayoutParams(params);
        tv.setText("• " + text);
        tv.setTextSize(14);
        tv.setTextColor(Color.BLACK);
        tv.setGravity(Gravity.START);
        if (!isLeft) {
            tv.setPadding(32, 0, 0, 0);
        }
        return tv;
    }




}