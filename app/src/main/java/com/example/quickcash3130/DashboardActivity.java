package com.example.quickcash3130;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.quickcash3130.Core.UserAttributes.Role;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.List;
import java.util.Locale;


public class DashboardActivity extends AppCompatActivity {

    DatabaseReference userRef;
    String email;

    private TextView roleTextView;
    private TextView welcomeTextView;
    private TextView locationTextView;
    private Button settingsBtn;
    private FusedLocationProviderClient fusedLocationClient;

    final String TAG = "DASHBOARD";
    private ActivityResultLauncher<Intent> launcher;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    @Override
    protected void onStart() {
        super.onStart();

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");

        saveRoleInformation(role);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);
        roleTextView = findViewById(R.id.roleTextView);
        welcomeTextView = findViewById(R.id.welcomeTextView);
        locationTextView = findViewById(R.id.locationTextView);
        settingsBtn = findViewById(R.id.settingsBtn);

        Button myJobsBtn = findViewById(R.id.myJobs);
        myJobsBtn.setVisibility(View.GONE);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                        String role = prefs.getString("role", "");
                        updateInterface(role);
                        Toast.makeText(this, "role-switch successful!", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                    if (fineLocationGranted != null && fineLocationGranted) {
                        getCurrentLocation();
                    } else if (coarseLocationGranted != null && coarseLocationGranted) {
                        getCurrentLocation();
                    } else {
                        locationTextView.setText("📍 Location permission needed to find nearby jobs");
                    }
                }
        );

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "");
        updateInterface(role);

        loadUserRole();
        initSettingsBtn();
    }

    public void updateInterface(String Selected){
        saveRoleInformation(Selected);
        TextView welcomeTextView = findViewById(R.id.welcomeTextView);
        String message;
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String name = prefs.getString("name", "");
        message = " Welcome "+ name + " !";
        if(Selected.equals(Role.EMPLOYEE.toString())){
            Button post_button = findViewById(R.id.Post);
            Button find_button = findViewById(R.id.Find);
            find_button.setVisibility(View.VISIBLE);
            post_button.setVisibility(View.GONE);
            welcomeTextView.setText(message);

            // Show location for employees and request location permission
            locationTextView.setVisibility(View.VISIBLE);
            requestLocationPermission();

            find_button.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, FindJobsActivity.class);
                startActivity(intent);
            });

        } else if (Selected.equals(Role.EMPLOYER.toString())) {
            Button find_button = findViewById(R.id.Find);
            Button post_button = findViewById(R.id.Post);
            find_button.setVisibility(View.GONE);
            post_button.setVisibility(View.VISIBLE);
            welcomeTextView.setText(message);

            Button myJobsBtn = findViewById(R.id.myJobs);
            myJobsBtn.setVisibility(View.VISIBLE);

            // Hide location for employers
            locationTextView.setVisibility(View.GONE);

            post_button.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, PostJobActivity.class);
                startActivity(intent);
            });

            myJobsBtn.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, EmployerPostings.class);
                startActivity(intent);
            });
        }
    }
    public void saveRoleInformation(String role_name){

        if (role_name == null || role_name.isEmpty()) {
            Log.e(TAG, "Failed to set role information! Role isn't set!");
            return;
        }

        roleTextView = findViewById(R.id.roleTextView);
        roleTextView.setText(String.format("Your role is: %s", role_name));

        DatabaseReference roleRef;
        FirebaseDatabase database = FirebaseDatabase.getInstance();

        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        String uid = prefs.getString("uid", null);

        assert uid != null;

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("role", role_name);

        roleRef = database.getReference("users").child(uid).child("roles").child("0");
        roleRef.setValue(role_name);
    }


    private void loadUserRole() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = user.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    return;
                }
                String username = snapshot.child("username").getValue(String.class);
                String role = snapshot.child("roles").child("0").getValue(String.class);

                welcomeTextView = findViewById(R.id.welcomeTextView);
                welcomeTextView.setText("Welcome, " + username + "!");

                roleTextView = findViewById(R.id.roleTextView);
                roleTextView.setText("Your role is: " + role);

                SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("role", role);

                // Optional: Dynamically show content
                if (role.equals("EMPLOYER")) {
                    // show employer-specific UI
                } else if (role.equals("EMPLOYEE")) {
                    // show employee-specific UI
                }

            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Failed to load user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initSettingsBtn() {
        findViewById(R.id.settingsBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                launcher.launch(intent);
            }
        });
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        // Save location to SharedPreferences for use in FindJobsActivity
                        SharedPreferences prefs = getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putFloat("user_latitude", (float) latitude);
                        editor.putFloat("user_longitude", (float) longitude);
                        editor.apply();

                        // Convert coordinates to readable address
                        String locationText = getReadableLocation(latitude, longitude);
                        locationTextView.setText("📍 " + locationText);
                        Log.d(TAG, "Location detected: " + latitude + ", " + longitude);
                    } else {
                        locationTextView.setText("📍 Unable to detect location - jobs will show without distance");
                        Log.w(TAG, "Location is null");
                    }
                })
                .addOnFailureListener(this, e -> {
                    locationTextView.setText("📍 Location detection failed - jobs will show without distance");
                    Log.e(TAG, "Failed to get location", e);
                });
    }

    private String getReadableLocation(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                // Try to get a meaningful location string
                String locality = address.getLocality(); // City
                String subLocality = address.getSubLocality(); // Neighborhood
                String thoroughfare = address.getThoroughfare(); // Street name
                String adminArea = address.getAdminArea(); // State/Province

                // Build location string with available components
                if (thoroughfare != null && !thoroughfare.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return thoroughfare + ", " + locality;
                    }
                    return thoroughfare;
                } else if (subLocality != null && !subLocality.isEmpty()) {
                    if (locality != null && !locality.isEmpty()) {
                        return subLocality + ", " + locality;
                    }
                    return subLocality;
                } else if (locality != null && !locality.isEmpty()) {
                    if (adminArea != null && !adminArea.isEmpty()) {
                        return locality + ", " + adminArea;
                    }
                    return locality;
                } else if (adminArea != null && !adminArea.isEmpty()) {
                    return adminArea;
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder error: " + e.getMessage());
        }

        // Fallback to coordinates if geocoding fails
        return String.format("Location detected (%.4f, %.4f)", latitude, longitude);
    }

}
