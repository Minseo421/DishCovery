package com.example.dishcovery.adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.DetailsActivity;
import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.R;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying a list of Recipe items.
 */
public class RecipeAdaptor extends RecyclerView.Adapter<RecipeAdaptor.ViewHolder> {

    private List<Recipe> recipes;
    private Context context;

    public RecipeAdaptor(List<Recipe> data) {
        this.recipes = data;
    }

    public void setRecipes(List<Recipe> newList) {
        this.recipes = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_category_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        Recipe recipe = recipes.get(pos);
        holder.bind(recipe);

        populateTextFields(holder, recipe);
        loadRecipeImage(holder, recipe);
        syncLikeState(holder, recipe);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    /** Fill in title, description, difficulty and time fields. */
    private void populateTextFields(ViewHolder h, Recipe r) {
        h.title.setText(r.getName());
        h.description.setText(r.getDescription());
        h.difficulty.setText(formatDifficulty(r.getDifficulty()));
        h.time.setText(r.getTime() + " mins");
    }

    /** Capitalize first letter of the difficulty string. */
    private String formatDifficulty(String difficulty) {
        if (difficulty == null || difficulty.isEmpty()) return difficulty;
        return difficulty.substring(0,1).toUpperCase() + difficulty.substring(1);
    }

    /** Load the first image drawable by name, if it exists. */
    private void loadRecipeImage(ViewHolder h, Recipe r) {
        String fullName = r.getImageNames().get(0);
        String baseName = stripExtension(fullName);
        int drawableId = context.getResources()
                .getIdentifier(baseName, "drawable", context.getPackageName());
        if (drawableId != 0) {
            h.image.setImageResource(drawableId);
        }
    }

    /** Remove file extension from a filename. */
    private String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return (dot > 0) ? filename.substring(0, dot) : filename;
    }

    /** Initialize like icon state and click handler. */
    private void syncLikeState(ViewHolder h, Recipe r) {
        boolean liked = LikedRecipesAdaptor.isLiked(context, r.getId());
        r.setLiked(liked);
        h.imgLike.setImageResource(liked
                ? R.drawable.filled_like
                : R.drawable.empty_like
        );

        h.imgLike.setOnClickListener(v -> {
            boolean newState = !r.isLiked();
            r.setLiked(newState);

            if (newState) {
                LikedRecipesAdaptor.like(context, r.getId());
                h.imgLike.setImageResource(R.drawable.filled_like);
            } else {
                LikedRecipesAdaptor.unlike(context, r.getId());
                h.imgLike.setImageResource(R.drawable.empty_like);
            }
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView image, imgLike;
        TextView title, description, difficulty, time;
        Recipe recipe;

        public ViewHolder(View itemView) {
            super(itemView);
            image       = itemView.findViewById(R.id.imgRecipe);
            title       = itemView.findViewById(R.id.tvRecipeTitle);
            description = itemView.findViewById(R.id.tvRecipeDescription);
            difficulty  = itemView.findViewById(R.id.tvRecipeDifficulty);
            time        = itemView.findViewById(R.id.tvRecipeTime);
            imgLike     = itemView.findViewById(R.id.imgLike);
            itemView.setOnClickListener(this);
        }

        public void bind(Recipe recipe) {
            this.recipe = recipe;
        }

        @Override
        public void onClick(View v) {
            int pos = getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Intent intent = new Intent(itemView.getContext(), DetailsActivity.class);
            intent.putExtra(DetailsActivity.EXTRA_RECIPE_ID, recipe.getId());
            itemView.getContext().startActivity(intent);
        }
    }
}
