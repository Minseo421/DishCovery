package com.example.dishcovery;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class DetailsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Get a Firestore instance /let me see

        FirebaseFirestore db = FirebaseFirestore.getInstance();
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