package com.example.dishcovery;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dishcovery.adaptors.InstructionAdaptor;
import com.example.dishcovery.models.InstructionStep;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {
    private RecyclerView rvInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        rvInstructions = findViewById(R.id.rvInstructions);
        rvInstructions.setLayoutManager(new LinearLayoutManager(this));

        List<InstructionStep> steps = new ArrayList<>();
        steps.add(new InstructionStep(1, R.drawable.step1, "Soak the rice cakes in warm water for 10–15 minutes."));
        steps.add(new InstructionStep(2, R.drawable.step2, "Add gochujang, soy sauce, sugar, and boil."));
        steps.add(new InstructionStep(3, R.drawable.step3, "Add green onions and finish."));

        InstructionAdaptor adapter = new InstructionAdaptor(steps);
        rvInstructions.setAdapter(adapter);
    }

    public void onCategory1Clicked(View v) {

    }

    public void onCategory2Clicked(View v) {

    }

    public void onCategory3Clicked(View v) {

    }

    public void onCategory4Clicked(View v) {

    }

    public void onCategory5Clicked(View v) {

    }

}