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
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.dishcovery.adaptors.FirestoreAdaptor;
import com.example.dishcovery.adaptors.ImagePagerAdaptor;
import com.example.dishcovery.adaptors.InstructionAdaptor;
import com.example.dishcovery.adaptors.LikedRecipesAdaptor;
import com.example.dishcovery.models.InstructionStep;
import com.example.dishcovery.databinding.ActivityDetailsBinding;
import com.example.dishcovery.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID   = "recipeId";

    private String recipeId;
    private String recipeName;

    private List<Integer> imageResIds;
    private ActivityDetailsBinding binding;
    private FirestoreAdaptor firestore;

    private Recipe recipe;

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
            // If no category was passed, just show a toast and finish
            Toast.makeText(this, "No category specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        firestore = new FirestoreAdaptor();

        firestore.updateViews(recipeId);

        firestore.getRecipeById(recipeId, recipe -> {
            if (recipe != null) {
                binding.tvRecipeTitle.setText(recipe.getName());
                binding.tvRecipeDescription.setText(recipe.getDescription());
                binding.tvRecipeDifficulty.setText(recipe.getDifficulty().substring(0, 1).toUpperCase() + recipe.getDifficulty().substring(1));
                binding.tvRecipeTime.setText(recipe.getTime() + " mins");
                List<String> imageNames = recipe.getImageNames();
                List<Integer> imageResIds = new ArrayList<>();

                for (String name : imageNames) {
                    String baseName = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
                    int resId = getResources().getIdentifier(baseName, "drawable", getPackageName());
                    if (resId != 0) {
                        imageResIds.add(resId);
                    }
                }

                this.imageResIds = imageResIds;

                ImagePagerAdaptor pagerAdapter = new ImagePagerAdaptor(this, imageResIds, v -> {
                    showFullscreenOverlay();
                });
                binding.imagePager.setAdapter(pagerAdapter);
                binding.imagePager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);
                        currentImagePosition = position;
                    }
                });
                binding.fullscreenOverlay.setOnClickListener(v -> hideFullscreenOverlay());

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
                dots[0].setImageResource(R.drawable.dot_active);

                binding.imagePager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        currentImagePosition = position;
                        for (int i = 0; i < dots.length; i++) {
                            dots[i].setImageResource(i == position
                                    ? R.drawable.dot_active
                                    : R.drawable.dot_inactive);
                        }
                    }
                });



                boolean isLiked = LikedRecipesAdaptor.isLiked(this, recipe.getId());
                updateLikeButton(isLiked);

                binding.imgLike.setOnClickListener(v -> {
                    boolean nowLiked = !LikedRecipesAdaptor.isLiked(this, recipe.getId());
                    if (nowLiked) {
                        LikedRecipesAdaptor.like(this, recipe.getId());
                    } else {
                        LikedRecipesAdaptor.unlike(this, recipe.getId());
                    }
                    updateLikeButton(nowLiked);
                });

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
        fullscreenDots[currentImagePosition].setImageResource(R.drawable.dot_active);

        fullscreenPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                for (int i = 0; i < fullscreenDots.length; i++) {
                    fullscreenDots[i].setImageResource(i == position
                            ? R.drawable.dot_active
                            : R.drawable.dot_inactive);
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
        if (liked) {
            binding.imgLike.setImageResource(R.drawable.filled_like);
        } else {
            binding.imgLike.setImageResource(R.drawable.empty_like);
        }
    }

}