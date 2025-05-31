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

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_top_pick, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int pos) {
        Recipe r = recipes.get(pos);
        holder.title.setText(r.getName());
        // Load image into holder.image…
        // You could update UI state here if you had more fields

//        String name = r.getImageNames().get(0); // e.g. "butter_chicken_1"
//        int id = holder.image.getContext()
//                .getResources()
//                .getIdentifier(name, "drawable", holder.image.getContext().getPackageName());
//        holder.image.setImageResource(id);

    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
            implements View.OnClickListener {
        ImageView image;
        TextView  title;

        public ViewHolder(View itemView) {
            super(itemView);
            // cache your views
            image = itemView.findViewById(R.id.imgRecipe);
            title = itemView.findViewById(R.id.tvRecipeTitle);
            // wire up the click listener to the whole row
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                Recipe clicked = recipes.get(position);
                // e.g. show a toast or launch DetailsActivity
                Toast.makeText(context,
                        "Clicked: " + clicked.getName(),
                        Toast.LENGTH_SHORT).show();

                // or if you have a callback:
                // clickListener.onRecipeClicked(clicked);
            }
        }
    }
}
