package com.example.dishcovery.adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.DetailsActivity;
import com.example.dishcovery.LikedRecipesManager;
import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.R;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdaptor extends RecyclerView.Adapter<RecipeAdaptor.ViewHolder> {

    private List<Recipe> recipes;
    private Context context;

    public RecipeAdaptor(List<Recipe> data) {
        this.recipes = data;
    }

    public void setRecipes(List<Recipe> newList) {
        recipes.clear();
        recipes.addAll(newList);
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
        Recipe r = recipes.get(pos);
        String recipeId = r.getId();
        holder.bind(r);

        holder.title.setText(r.getName());
        holder.description.setText(r.getDescription());

        holder.difficulty.setText(r.getDifficulty().substring(0, 1).toUpperCase() + r.getDifficulty().substring(1));
        holder.time.setText(new StringBuilder().append(r.getTime()).append(" mins").toString());

        String fullName = r.getImageNames().get(0);
        int dotIndex = fullName.lastIndexOf('.');
        String baseName = dotIndex > 0 ? fullName.substring(0, dotIndex) : fullName;

        int drawableId = context.getResources().getIdentifier(
                baseName, "drawable", context.getPackageName());

        if (drawableId != 0) {
            holder.image.setImageResource(drawableId);
        }

        // Sync like state with SharedPreferences
        boolean liked = LikedRecipesManager.isLiked(context, recipeId);
        r.setLiked(liked);
        holder.imgLike.setImageResource(liked ? R.drawable.filled_like : R.drawable.empty_like);

        holder.imgLike.setOnClickListener(v -> {
            boolean newLikedState = !r.isLiked();
            r.setLiked(newLikedState);

            if (newLikedState) {
                LikedRecipesManager.like(context, recipeId);
                holder.imgLike.setImageResource(R.drawable.filled_like);
            } else {
                LikedRecipesManager.unlike(context, recipeId);
                holder.imgLike.setImageResource(R.drawable.empty_like);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView image;
        TextView  title;
        TextView  description;
        TextView difficulty;
        TextView time;

        Recipe recipe;
        ImageView imgLike;

        public ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgRecipe);
            title = itemView.findViewById(R.id.tvRecipeTitle);
            description = itemView.findViewById(R.id.tvRecipeDescription);
            difficulty = itemView.findViewById(R.id.tvRecipeDifficulty);
            time = itemView.findViewById(R.id.tvRecipeTime);
            imgLike = itemView.findViewById(R.id.imgLike);
            itemView.setOnClickListener(this);
        }
        public void bind(Recipe recipe) {
            this.recipe = recipe;
        }
        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
//                Recipe clicked = recipes.get(position);
//                Toast.makeText(context, clicked.getName(), Toast.LENGTH_SHORT).show();

                Context context = itemView.getContext();
                Intent i = new Intent(context, DetailsActivity.class);
                i.putExtra(DetailsActivity.EXTRA_RECIPE_ID, recipe.getId());
                context.startActivity(i);
            }
        }
    }
}
