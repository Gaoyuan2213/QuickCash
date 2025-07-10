package com.example.quickcash3130.view;

import androidx.fragment.app.FragmentActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.example.quickcash3130.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.quickcash3130.databinding.ActivityViewOnMapsBinding;

import java.util.Locale;

/**
 * This activity is for showing the map for viewing job options for a user.
 */
public class ViewOnMapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityViewOnMapsBinding binding;
    private Button closeBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityViewOnMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        initCloseBtn();
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // if the intent is null, abort and go back to previous page
        Intent intent = getIntent();
        if (intent == null) {
            Toast.makeText(ViewOnMapsActivity.this, "Could not find location", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // if the latitude or longitude has not been passed through the intent correctly, abort
        double latitude = intent.getDoubleExtra("latitude", Double.NaN);
        double longitude = intent.getDoubleExtra("longitude", Double.NaN);
        if (Double.isNaN(latitude) || Double.isNaN(longitude)) {
            Toast.makeText(ViewOnMapsActivity.this, "Could not get location", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // if the location name has not been passed through the intent correctly, display the lat-lng coords
        String locationName = intent.getStringExtra("locationName");
        if (locationName == null) {
            locationName = String.format(Locale.getDefault(), "(%.2f, %.2f)", latitude, longitude);
        }

        // add a marker on the map at the location with the name as its title
        LatLng location = new LatLng(latitude, longitude);
        mMap.addMarker(new MarkerOptions().position(location).title(locationName));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15));
    }

    /**
     * method initializes the close button to exit out the map on click
     */
    private void initCloseBtn() {
        closeBtn = findViewById(R.id.mapCloseBtn);
        closeBtn.setOnClickListener(v -> finish());
    }
}
