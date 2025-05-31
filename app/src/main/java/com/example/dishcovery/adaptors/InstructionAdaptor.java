package com.example.dishcovery.adaptors;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.R;
import com.example.dishcovery.models.InstructionStep;

import java.util.List;

public class InstructionAdaptor extends RecyclerView.Adapter<InstructionAdaptor.InstructionViewHolder> {

    private List<InstructionStep> steps;

    public InstructionAdaptor(List<InstructionStep> steps) {
        this.steps = steps;
    }

    public static class InstructionViewHolder extends RecyclerView.ViewHolder {
        ImageView imgStep;
        TextView tvStepNumber;
        TextView tvStepDescription;

        public InstructionViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStep = itemView.findViewById(R.id.imgStep);
            tvStepNumber = itemView.findViewById(R.id.tvStepNumber);
            tvStepDescription = itemView.findViewById(R.id.tvStepDescription);
        }
    }

    @NonNull
    @Override
    public InstructionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.instruction_details, parent, false);
        return new InstructionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructionViewHolder holder, int position) {
        InstructionStep step = steps.get(position);
        holder.tvStepNumber.setText(step.getStepNumber() + ".");
        holder.tvStepDescription.setText(step.getDescription());
        holder.imgStep.setImageResource(step.getImageResId());
    }

    @Override
    public int getItemCount() {
        return steps.size();
    }
}
