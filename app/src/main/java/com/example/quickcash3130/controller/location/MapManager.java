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
    private Context context;
    private Geocoder geocoder;
    Marker marker;
    private List<Address> addressList;


    public MapManager(GoogleMap googleMap, Context context) {
        this.mMap = googleMap;
        this.context = context;
        this.geocoder = new Geocoder(context);
    }
    public void geocoderLocationFetch(Location location){
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        Log.d("location","latitude" + latitude + "longitute" + longitude);
        try{
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            String address = addresses.get(0).getLocality() + ":";
            address += addresses.get(0).getCountryName();
            LatLng latLng = new LatLng(latitude, longitude);
            if (marker != null) {
                marker.remove();
            }
            marker = mMap.addMarker(new MarkerOptions().position(latLng).title(address));
            mMap.setMaxZoomPreference(15);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 20));


        }catch (IOException e) {
            e.printStackTrace();
        }


        }
    public void searchLocationAndMark(String location) {
        if (location == null || location.isEmpty()) {
            return;
        }

        Geocoder geocoder = new Geocoder(context);

        try{
            addressList = geocoder.getFromLocationName(location, 1);
            if (!addressList.isEmpty()) {
                Address address = addressList.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                mMap.addMarker(new MarkerOptions().position(latLng).title(location));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
            }


        }catch (IOException e) {
            e.printStackTrace();
        }



    }
    public Address getAddress(){
        return addressList.get(0);
    }




    }

