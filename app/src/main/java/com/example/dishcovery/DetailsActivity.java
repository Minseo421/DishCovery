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
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.utils.HistoryStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays recipe details, images, instructions, and handles likes/history.
 */
public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipeId";

    private ActivityDetailsBinding binding;
    private FirestoreAdaptor firestore;
    private String recipeId;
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
        extractRecipeIdOrFinish();
        initFirestore();
        fetchAndDisplayRecipe();
        setupNavigationButtons();
    }

    /** Read the recipe ID from Intent; show toast and exit if missing */
    private void extractRecipeIdOrFinish() {
        recipeId = getIntent().getStringExtra(EXTRA_RECIPE_ID);
        if (recipeId == null) {
            Toast.makeText(this, "No recipe specified.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /** Initialize Firestore adaptor and bump view count */
    private void initFirestore() {
        firestore = new FirestoreAdaptor();
        firestore.updateViews(recipeId);
    }

    // ——— data fetch & UI populate ————————————————————————————————————————

    /** Fetch Recipe object and populate all UI sections */
    private void fetchAndDisplayRecipe() {
        firestore.getRecipeById(recipeId, recipe -> {
            if (recipe == null) {
                Toast.makeText(this, "Failed to load recipe", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // record in history
            HistoryStorage.addToHistory(this, recipe.getId());

            displayHeaderInfo(recipe);
            prepareImageGallery(recipe);
            setupLikeBehaviour(recipe);
            displayIngredients(recipe.getIngredients());
            setupInstructionsList(recipe.getSteps());
        });
    }

    /** Fill title/description/difficulty/time views */
    private void displayHeaderInfo(Recipe r) {
        binding.tvRecipeTitle.setText(r.getName());
        binding.tvRecipeDescription.setText(r.getDescription());
        binding.tvRecipeDifficulty.setText(capitalize(r.getDifficulty()));
        binding.tvRecipeTime.setText(r.getTime() + " mins");
    }

    /** Load images into a ViewPager + dot indicators */
    private void prepareImageGallery(Recipe r) {
        imageResIds = resolveDrawableIds(r.getImageNames());
        // main pager
        binding.imagePager.setAdapter(
                new ImagePagerAdaptor(this, imageResIds, v -> showFullscreenOverlay())
        );
        ImageView[] dots = createDots(binding.imageIndicatorLayout, imageResIds.size());
        setupPagerIndicator(binding.imagePager, dots);
    }

    /** Convert image-filename list to drawable resource IDs */
    private List<Integer> resolveDrawableIds(List<String> names) {
        List<Integer> ids = new ArrayList<>();
        for (String fullName : names) {
            String base = fullName.contains(".")
                    ? fullName.substring(0, fullName.lastIndexOf('.'))
                    : fullName;
            int res = getResources().getIdentifier(base, "drawable", getPackageName());
            if (res != 0) ids.add(res);
        }
        return ids;
    }

    /** Attach like/unlike logic and initial state */
    private void setupLikeBehaviour(Recipe r) {
        boolean liked = LikedRecipesAdaptor.isLiked(this, r.getId());
        updateLikeButton(liked);

        binding.imgLike.setOnClickListener(v -> {
            boolean nowLiked = !LikedRecipesAdaptor.isLiked(this, r.getId());
            if (nowLiked) LikedRecipesAdaptor.like(this, r.getId());
            else           LikedRecipesAdaptor.unlike(this, r.getId());
            updateLikeButton(nowLiked);
        });
    }

    /** Populate the vertical instructions RecyclerView */
    private void setupInstructionsList(List<String> steps) {
        binding.rvInstructions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvInstructions.setAdapter(new InstructionAdaptor(steps));
    }


    private void displayIngredients(List<String> ingredients) {
        binding.ingredientsBox.removeAllViews();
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
                // fill out second column if odd number of items
                TextView spacer = new TextView(this);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ));
                row.addView(spacer);
            }
            binding.ingredientsBox.addView(row);
        }
    }

    private TextView makeIngredientTextView(String text, boolean isLeft) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        p.setMargins(4, 4, 4, 4);
        tv.setLayoutParams(p);
        tv.setText("• " + text);
        tv.setTextSize(14);
        tv.setTextColor(Color.BLACK);
        tv.setGravity(Gravity.START);
        if (!isLeft) tv.setPadding(32, 0, 0, 0);
        return tv;
    }

    /**
     * Create an array of dot ImageViews (all inactive), add them to the container,
     * and return the array for later state updates.
     */
    private ImageView[] createDots(LinearLayout container, int count) {
        container.removeAllViews();
        ImageView[] dots = new ImageView[count];
        for (int i = 0; i < count; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageResource(R.drawable.dot_inactive);
            LinearLayout.LayoutParams m = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            m.setMargins(8, 0, 8, 0);
            dots[i].setLayoutParams(m);
            container.addView(dots[i]);
        }
        return dots;
    }

    /**
     * Wire up a ViewPager2 so that onPageSelected it toggles the corresponding dot active/inactive.
     */
    private void setupPagerIndicator(ViewPager2 pager, ImageView[] dots) {
        if (dots.length > 0) dots[0].setImageResource(R.drawable.dot_active);
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                currentImagePosition = position;
                for (int i = 0; i < dots.length; i++) {
                    dots[i].setImageResource(
                            i == position ? R.drawable.dot_active : R.drawable.dot_inactive
                    );
                }
            }
        });
    }

    private void showFullscreenOverlay() {
        if (imageResIds == null || imageResIds.isEmpty()) return;

        // set up full-screen pager & dots
        ViewPager2 fullscreenPager = findViewById(R.id.fullscreenPager);
        fullscreenPager.setAdapter(
                new ImagePagerAdaptor(this, imageResIds, v -> hideFullscreenOverlay())
        );
        fullscreenPager.setCurrentItem(currentImagePosition, false);

        LinearLayout dotLayout = findViewById(R.id.fullscreenDotIndicator);
        ImageView[] fullscreenDots = createDots(dotLayout, imageResIds.size());
        setupPagerIndicator(fullscreenPager, fullscreenDots);

        binding.fullscreenOverlay.bringToFront();
        binding.fullscreenOverlay.setVisibility(View.VISIBLE);
    }

    private void hideFullscreenOverlay() {
        binding.fullscreenOverlay.setVisibility(View.GONE);
    }

    private void setupNavigationButtons() {
        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class))
        );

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

    private void updateLikeButton(boolean liked) {
        binding.imgLike.setImageResource(
                liked ? R.drawable.filled_like : R.drawable.empty_like
        );
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }
}
