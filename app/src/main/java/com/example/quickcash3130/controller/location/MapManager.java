package com.example.quickcash3130.controller.location;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.util.Log;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;

public class MapManager {
    private GoogleMap mMap;
    private Geocoder geocoder;
    public MapManager(GoogleMap googleMap, Context context) {
        this.mMap = googleMap;
        this.geocoder = new Geocoder(context);
    }

    public Address searchLocationAndMark(String location) {

        if (location == null || location.isEmpty()) {
            return null;
        }

        try {
            List<Address> addressList = geocoder.getFromLocationName(location, 1);
            if (!addressList.isEmpty()) {
                Address address = addressList.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                mMap.addMarker(new MarkerOptions().position(latLng).title(location));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                return address;
            }
            else {
                Log.d("MapManager", "Failed to get location! Location: " + location);
            }

        } catch (NullPointerException | IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}