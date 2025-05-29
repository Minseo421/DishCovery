package com.example.dishcovery;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;

import com.example.dishcovery.databinding.ActivityMainBinding;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ViewHolder viewHolder;


    class ViewHolder {
        CardView italianCardView;
        CardView koreanCardView;
        CardView thaiCardView;
        CardView indianCardView;
        CardView dessertCardView;

        public ViewHolder() {
            italianCardView = findViewById(R.id.cardItalian);
            koreanCardView = findViewById(R.id.cardKorean);
            thaiCardView = findViewById(R.id.cardThai);
            indianCardView = findViewById(R.id.cardIndian);
            dessertCardView = findViewById(R.id.cardDessert);

            italianCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Handle Italian card click
                }
            });

        }

    }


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

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewHolder = new ViewHolder();

        // Get a Firestore instance
        FirebaseFirestore db = FirebaseFirestore.getInstance();
    }

}