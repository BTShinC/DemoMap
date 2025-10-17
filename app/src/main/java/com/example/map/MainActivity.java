package com.example.map;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    EditText etStartLocation, etDestination;
    Button btnDirection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        etStartLocation = findViewById(R.id.etStartLocation);
        etDestination = findViewById(R.id.etDestination);
        btnDirection = findViewById(R.id.btnDirection);

        btnDirection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String start = etStartLocation.getText().toString().trim();
                String destination = etDestination.getText().toString().trim();

                if (start.isEmpty() || destination.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập cả điểm đi và điểm đến", Toast.LENGTH_SHORT).show();
                } else {
                    Uri gmmIntentUri = Uri.parse("http://maps.google.com/maps?saddr=" + Uri.encode(start) + "&daddr=" + Uri.encode(destination));
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    mapIntent.setPackage("com.google.android.apps.maps");
                    if (mapIntent.resolveActivity(getPackageManager()) != null) {
                        startActivity(mapIntent);
                    } else {
                        Toast.makeText(MainActivity.this, "Google Maps không được cài đặt.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        Button btnShowMap = findViewById(R.id.btnShowMap);
        btnShowMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MapActivity.class);
                startActivity(intent);
            }
        });
        
        // ---- PHẦN CODE ĐƯỢC THÊM VÀO ----
        Button btnShowDirectionsMap = findViewById(R.id.btnShowDirectionsMap);
        btnShowDirectionsMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, DirectionsActivity.class);
                startActivity(intent);
            }
        });
        // ---- KẾT THÚC PHẦN THÊM VÀO ----

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
