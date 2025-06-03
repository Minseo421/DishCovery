package com.example.dishcovery.adaptors;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.R;

import java.util.List;

public class InstructionAdaptor extends RecyclerView.Adapter<InstructionAdaptor.ViewHolder> {
    private List<String> instructions;

    public InstructionAdaptor(List<String> instructions) {
        this.instructions = instructions;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStepNumber, tvStepDescription;

        public ViewHolder(View itemView) {
            super(itemView);
            tvStepNumber = itemView.findViewById(R.id.tvStepNumber);
            tvStepDescription = itemView.findViewById(R.id.tvStepDescription);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.instruction_details, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvStepNumber.setText("Step " + (position + 1) + ".");
        holder.tvStepDescription.setText(instructions.get(position));
    }

    @Override
    public int getItemCount() {
        return instructions.size();
    }
}
