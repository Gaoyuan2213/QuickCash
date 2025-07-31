package com.example.quickcash3130.view;

import android.content.Intent;
import android.location.Address;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quickcash3130.R;
import com.example.quickcash3130.controller.location.MapManager;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;


public class SearchingMaps extends AppCompatActivity implements OnMapReadyCallback {
    private MapManager mapManager;
    private SearchView searchView;
    private double latitude;
    private double longitude;
    private Button upload;
    private String location;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_on_map);
        searchView = findViewById(R.id.search);
        upload = findViewById(R.id.upload);
        setBtn();
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {


            @Override
            public boolean onQueryTextSubmit(String query) {
                if (mapManager == null) { return false; }

                Address address = mapManager.searchLocationAndMark(query);
                if (address == null) { return false; }

                latitude = address.getLatitude();
                longitude = address.getLongitude();
                location = query;

                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mapManager = new MapManager(googleMap, this);

    }
    private void setBtn(){
        upload.setOnClickListener(view->{
            if (location != null) {
                Intent back = new Intent();
                back.putExtra("la", latitude);
                back.putExtra("lo", longitude);
                back.putExtra("name", location);
                setResult(RESULT_OK, back);
                finish();
            }
        });
    }
}