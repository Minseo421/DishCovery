package com.example.dishcovery;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.ImagePagerAdaptor;
import com.example.dishcovery.adaptors.InstructionAdaptor;
import com.example.dishcovery.adaptors.LikedRecipesAdaptor;
import com.example.dishcovery.databinding.ActivityDetailsBinding;
import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.utils.HistoryStorage;

import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipeId";

    private String recipeId;
    private ActivityDetailsBinding binding;
    private FirestoreAdaptor firestore;
    private List<Integer> imageResIds;
    private int currentImagePosition = 0;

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
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        firestore = new FirestoreAdaptor();
        firestore.updateViews(recipeId);

        firestore.getRecipeById(recipeId, recipe -> {
            if (recipe != null) {
                HistoryStorage.addToHistory(this, recipe.getId());

                binding.tvRecipeTitle.setText(recipe.getName());
                binding.tvRecipeDescription.setText(recipe.getDescription());
                binding.tvRecipeDifficulty.setText(capitalize(recipe.getDifficulty()));
                binding.tvRecipeTime.setText(recipe.getTime() + " mins");

                List<String> imageNames = recipe.getImageNames();
                imageResIds = new ArrayList<>();
                for (String name : imageNames) {
                    String baseName = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
                    int resId = getResources().getIdentifier(baseName, "drawable", getPackageName());
                    if (resId != 0) imageResIds.add(resId);
                }

                ImagePagerAdaptor pagerAdapter = new ImagePagerAdaptor(this, imageResIds, v -> showFullscreenOverlay());
                binding.imagePager.setAdapter(pagerAdapter);
                setupImageDots();

                boolean isLiked = LikedRecipesAdaptor.isLiked(this, recipe.getId());
                updateLikeButton(isLiked);

                binding.imgLike.setOnClickListener(v -> {
                    boolean nowLiked = !LikedRecipesAdaptor.isLiked(this, recipe.getId());
                    if (nowLiked) LikedRecipesAdaptor.like(this, recipe.getId());
                    else LikedRecipesAdaptor.unlike(this, recipe.getId());
                    updateLikeButton(nowLiked);
                });

                displayIngredients(recipe.getIngredients());
                binding.rvInstructions.setLayoutManager(new LinearLayoutManager(this));
                binding.rvInstructions.setAdapter(new InstructionAdaptor(recipe.getSteps()));
            } else {
                Toast.makeText(this, "Failed to load recipe", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.btnLiked).setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(ListActivity.EXTRA_LIKED_MODE, true);
            startActivity(i);
        });

        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            Intent i = new Intent(this, ListActivity.class);
            i.putExtra(ListActivity.EXTRA_HISTORY_MODE, true);
            startActivity(i);
        });
    }

    private void displayIngredients(List<String> ingredients) {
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
                TextView spacer = new TextView(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(spacer);
            }

            binding.ingredientsBox.addView(row);
        }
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
        if (!isLeft) tv.setPadding(32, 0, 0, 0);
        return tv;
    }

    private void setupImageDots() {
        LinearLayout imageIndicatorLayout = binding.imageIndicatorLayout;
        imageIndicatorLayout.removeAllViews();

        ImageView[] dots = new ImageView[imageResIds.size()];
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageResource(R.drawable.dot_inactive);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            dots[i].setLayoutParams(params);
            imageIndicatorLayout.addView(dots[i]);
        }
        if (dots.length > 0) dots[0].setImageResource(R.drawable.dot_active);

        binding.imagePager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentImagePosition = position;
                for (int i = 0; i < dots.length; i++) {
                    dots[i].setImageResource(i == position ? R.drawable.dot_active : R.drawable.dot_inactive);
                }
            }
        });
    }

    private void showFullscreenOverlay() {
        if (imageResIds == null || imageResIds.isEmpty()) return;

        ViewPager2 fullscreenPager = findViewById(R.id.fullscreenPager);
        fullscreenPager.setAdapter(new ImagePagerAdaptor(this, imageResIds, v -> hideFullscreenOverlay()));
        fullscreenPager.setCurrentItem(currentImagePosition, false);

        LinearLayout dotLayout = findViewById(R.id.fullscreenDotIndicator);
        dotLayout.removeAllViews();

        ImageView[] fullscreenDots = new ImageView[imageResIds.size()];
        for (int i = 0; i < fullscreenDots.length; i++) {
            fullscreenDots[i] = new ImageView(this);
            fullscreenDots[i].setImageResource(R.drawable.dot_inactive);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            fullscreenDots[i].setLayoutParams(params);
            dotLayout.addView(fullscreenDots[i]);
        }
        if (fullscreenDots.length > 0)
            fullscreenDots[currentImagePosition].setImageResource(R.drawable.dot_active);

        fullscreenPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                for (int i = 0; i < fullscreenDots.length; i++) {
                    fullscreenDots[i].setImageResource(i == position ? R.drawable.dot_active : R.drawable.dot_inactive);
                }
            }
        });

        binding.fullscreenOverlay.bringToFront();
        binding.fullscreenOverlay.setVisibility(View.VISIBLE);
    }

    private void hideFullscreenOverlay() {
        binding.fullscreenOverlay.setVisibility(View.GONE);
    }

    private void updateLikeButton(boolean liked) {
        binding.imgLike.setImageResource(liked ? R.drawable.filled_like : R.drawable.empty_like);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
