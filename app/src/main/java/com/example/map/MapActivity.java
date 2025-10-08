package com.example.map;

import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        mMap.getUiSettings().setZoomControlsEnabled(true);     // Hiển thị nút + và -
        mMap.getUiSettings().setZoomGesturesEnabled(true);     // Cho phép zoom bằng cử chỉ, chuột, cuộn
        mMap.getUiSettings().setScrollGesturesEnabled(true);   // Cho phép di chuyển bản đồ
        mMap.getUiSettings().setTiltGesturesEnabled(true);     // Cho phép nghiêng bản đồ
        // Add a marker in Sydney and move the camera
        LatLng sydney = new LatLng(10.875792426748722, 106.80069529741789);
        mMap.addMarker(new MarkerOptions().position(sydney).title("Tư Bản"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sydney, 15)); // Zoom ban đầu
    }
}
