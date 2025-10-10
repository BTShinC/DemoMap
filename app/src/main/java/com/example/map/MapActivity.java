package com.example.map;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.DirectionsApi;
import com.google.maps.GeoApiContext;
import com.google.maps.android.PolyUtil;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.TravelMode;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {
    private static final String TAG = MapActivity.class.getSimpleName();
    private GoogleMap mMap;
    private EditText etSearchLocation;
    private Button btnBack, btnDirections;
    private String startLocation, destinationLocation;
    private LatLng destinationLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        etSearchLocation = findViewById(R.id.etSearchLocation);
        btnBack = findViewById(R.id.btnBack);
        btnDirections = findViewById(R.id.btnDirections);

        Intent intent = getIntent();
        startLocation = intent.getStringExtra("startLocation");
        destinationLocation = intent.getStringExtra("destinationLocation");

        SupportMapFragment mapFragment = SupportMapFragment.newInstance();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.mapContainer, mapFragment)
                .commit();

        mapFragment.getMapAsync(this);

        etSearchLocation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                Toast.makeText(this, "Chức năng tìm kiếm không hoạt động khi đang hiển thị chỉ đường.", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });

        btnDirections.setOnClickListener(v -> {
            Log.d(TAG, "Nút chỉ đường đã được nhấp. Vị trí đích LatLng: " + destinationLatLng);
            if (destinationLatLng != null) {
                Uri gmmIntentUri = Uri.parse("geo:" + destinationLatLng.latitude + "," + destinationLatLng.longitude + "?q=" + Uri.encode(destinationLocation));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, "Google Maps không được cài đặt hoặc không thể xử lý yêu cầu này.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Không có vị trí đích để chỉ đường.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        if (startLocation != null && !startLocation.isEmpty() && destinationLocation != null && !destinationLocation.isEmpty()) {
            calculateDirections();
        } else {
            LatLng defaultLocation = new LatLng(10.7769, 106.7009); // Ho Chi Minh City
            mMap.addMarker(new MarkerOptions().position(defaultLocation).title("TP.HCM"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12));
        }
    }

    private void calculateDirections() {
        Log.d(TAG, "Calculating directions...");
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                GeoApiContext context = new GeoApiContext.Builder()
                        .apiKey(BuildConfig.MAPS_API_KEY)
                        .build();

                DirectionsResult result = DirectionsApi.newRequest(context)
                        .mode(TravelMode.DRIVING)
                        .origin(startLocation)
                        .destination(destinationLocation)
                        .await();

                handler.post(() -> {
                    if (result.routes != null && result.routes.length > 0) {
                        addMarkersToMap(result);
                        addPolyline(result);

                        com.google.maps.model.LatLng endLocation = result.routes[0].legs[0].endLocation;
                        destinationLatLng = new LatLng(endLocation.lat, endLocation.lng);

                        btnDirections.setVisibility(View.VISIBLE);
                    } else {
                        Toast.makeText(this, "Không tìm thấy đường đi!", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error calculating directions: " + e.getMessage());
                handler.post(() -> Toast.makeText(this, "Lỗi khi tính toán đường đi: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void addMarkersToMap(DirectionsResult result) {
        mMap.clear();
        mMap.addMarker(new MarkerOptions().position(new LatLng(result.routes[0].legs[0].startLocation.lat, result.routes[0].legs[0].startLocation.lng)).title(result.routes[0].legs[0].startAddress));
        mMap.addMarker(new MarkerOptions().position(new LatLng(result.routes[0].legs[0].endLocation.lat, result.routes[0].legs[0].endLocation.lng)).title(result.routes[0].legs[0].endAddress));
    }

    private void addPolyline(DirectionsResult result) {
        List<LatLng> decodedPath = PolyUtil.decode(result.routes[0].overviewPolyline.getEncodedPath());
        mMap.addPolyline(new PolylineOptions().addAll(decodedPath).color(Color.BLUE).width(10));

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        for(LatLng latLng : decodedPath) {
            builder.include(latLng);
        }
        LatLngBounds bounds = builder.build();
        int padding = 200; 
        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
    }
}
