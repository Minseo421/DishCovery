package com.example.dishcovery.adaptors;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.models.Recipe;
import com.example.dishcovery.R;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdaptor extends RecyclerView.Adapter<RecipeAdaptor.ViewHolder> {

    private List<Recipe> recipes;
    private Context   context;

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
        holder.title.setText(r.getName());
        holder.description.setText(r.getDescription());

        holder.difficulty.setText(r.getDifficulty().substring(0, 1).toUpperCase() + r.getDifficulty().substring(1));
        holder.time.setText(new StringBuilder().append(r.getTime()).append(" mins").toString());

        String fullName = r.getImageNames().get(0); // e.g. "image_italian6a.jpg"

        // Strip the file extension
        String baseName = fullName;
        int dotIndex = fullName.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = fullName.substring(0, dotIndex);
        }

        int drawableId = holder.image.getContext()
                .getResources()
                .getIdentifier(
                        baseName,
                        "drawable",
                        holder.image.getContext().getPackageName()
                );

        if (drawableId != 0) {
            holder.image.setImageResource(drawableId);
        }
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
            implements View.OnClickListener {
        ImageView image;
        TextView  title;
        TextView  description;
        TextView difficulty;
        TextView time;


        public ViewHolder(View itemView) {
            super(itemView);
            // cache your views
            image = itemView.findViewById(R.id.imgRecipe);
            title = itemView.findViewById(R.id.tvRecipeTitle);
            description = itemView.findViewById(R.id.tvRecipeDescription);
            difficulty = itemView.findViewById(R.id.tvRecipeDifficulty);
            time = itemView.findViewById(R.id.tvRecipeTime);

            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                Recipe clicked = recipes.get(position);

                Toast.makeText(context,
                        "Clicked: " + clicked.getName(),
                        Toast.LENGTH_SHORT).show();

                // or if you have a callback:
                // clickListener.onRecipeClicked(clicked);
            }
        }
    }
}
