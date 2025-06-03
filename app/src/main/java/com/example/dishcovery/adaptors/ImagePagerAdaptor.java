package com.example.dishcovery.adaptors;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.view.View;

import java.util.List;

public class ImagePagerAdaptor extends RecyclerView.Adapter<ImagePagerAdaptor.ImageViewHolder> {

    private List<Integer> imageResIds;
    private Context context;
    private View.OnClickListener imageClickListener;

    public ImagePagerAdaptor(Context context, List<Integer> imageResIds, View.OnClickListener imageClickListener) {
        this.context = context;
        this.imageResIds = imageResIds;
        this.imageClickListener = imageClickListener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ImageView imageView = new ImageView(context);
        imageView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return new ImageViewHolder(imageView);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        holder.imageView.setImageResource(imageResIds.get(position));
        holder.imageView.setOnClickListener(imageClickListener);
    }

    @Override
    public int getItemCount() {
        return imageResIds.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = (ImageView) itemView;
        }
    }
}