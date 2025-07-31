package com.example.quickcash3130.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quickcash3130.R;
import com.example.quickcash3130.controller.notification.AppNotificationManager;
import com.example.quickcash3130.model.JobData;
import com.example.quickcash3130.model.LocationData;
import com.example.quickcash3130.model.UserData;
import com.example.quickcash3130.model.userattribute.Role;
import com.example.quickcash3130.controller.firebase.FirebaseManager;
import com.example.quickcash3130.controller.location.LocationPermissionManager;
import com.example.quickcash3130.controller.firebase.PostJobManager;
import com.example.quickcash3130.controller.firebase.UserManager;
import com.google.android.gms.common.util.ArrayUtils;

public class PostJobActivity extends AppCompatActivity {

    private EditText inputTitle;
    private EditText inputDescription;
    private EditText inputDuration;
    private Spinner inputCategory;
    private Button postJobBtn;
    private Button btnAddLocation;
    private TextView locationDisplayText;
    private LocationData jobLocationData;
    private  Button search;
    private ActivityResultLauncher<String[]> permissionRequestLauncher;

    private static final String TAG = "PostJobActivity";
    private static final String CATEGORY_EMPTY_TEXT = "Select a Category";
    ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        inputDuration = findViewById(R.id.inputDuration);
        inputCategory = findViewById(R.id.inputCategory);
        postJobBtn = findViewById(R.id.postJobSubmitBtn);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        locationDisplayText = findViewById(R.id.locationDisplayText);
        search = findViewById(R.id.SearchLocation);

        CharSequence[] categories = getResources().getStringArray(R.array.categories);
        categories = ArrayUtils.concat(new String[] { CATEGORY_EMPTY_TEXT }, categories);
        ArrayAdapter<CharSequence> categoriesAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoriesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        inputCategory.setAdapter(categoriesAdapter);

        search = findViewById(R.id.SearchLocation);
        postJobBtn.setOnClickListener(v -> postJobToFirebase());
        btnAddLocation.setOnClickListener(v -> addCurrentLocation());
        setSearchingMaps();
        setupPermissionRequestLauncher();
        setupSearchBtn();
    }

    @Override
    protected void onResume() {
        super.onResume();

        FirebaseManager.getInstance().getUser(new UserManager.Callback() {
            @Override
            public void resolve(UserData user) {
                if (user.getRole() != Role.EMPLOYER) {
                    Toast.makeText(PostJobActivity.this, "Only employers can post jobs.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void reject(Exception e) {
                Toast.makeText(PostJobActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocationPermissionManager.getInstance(this).removeListener(getLocationListener);
    }

    private void postJobToFirebase() {
        String title = inputTitle.getText().toString().trim();
        String description = inputDescription.getText().toString().trim();
        String duration = inputDuration.getText().toString().trim();
        String category = inputCategory.getSelectedItem().toString().trim();

        if (title.isEmpty() || description.isEmpty() || duration.isEmpty() || category.equals(CATEGORY_EMPTY_TEXT) || jobLocationData == null) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseManager.getInstance().postJob(
            title,
            description,
            category,
            duration,
            jobLocationData,
            new PostJobManager.Callback() {
                @Override
                public void resolve(JobData job) {
                    Toast.makeText(PostJobActivity.this, "Job posted!", Toast.LENGTH_SHORT).show();
                    AppNotificationManager.getInstance(PostJobActivity.this)
                        .sendNotification(PostJobActivity.this, job, new AppNotificationManager.SendCallback() {
                            @Override
                            public void resolve() {
                                Toast.makeText(
                                    PostJobActivity.this,
                                    "Notification sent to nearby employees",
                                    Toast.LENGTH_SHORT
                                ).show();
                            }

                            @Override
                            public void reject(Exception e) {
                                Log.e(TAG, "Failed to send notification: " + e.getMessage());
                                Toast.makeText(
                                    PostJobActivity.this,
                                    "Failed to send notification: " + e.getMessage(),
                                    Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
                    finish();
                }

                @Override
                public void reject(Exception e) {
                    Toast.makeText(PostJobActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    /**
     * method sets up the permission request launcher, handling when the user
     *    accepts or rejects the permission
     */
    private void setupPermissionRequestLauncher() {
        permissionRequestLauncher = LocationPermissionManager.getInstance(this)
            .setupPermissionRequestLauncher(this, new LocationPermissionManager.PermissionCallback() {
                @Override
                public void resolve() {
                    addCurrentLocation();
                }

                @Override
                public void reject(Exception e) {
                    onGetLocationReject();
                    Toast.makeText(PostJobActivity.this, "Location permission not given", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Could not get location", e);
                }
            });
    }

    /**
     * method adds the employer's location to the job posting if successfully detected
     */
    private void addCurrentLocation() {
        btnAddLocation.setText("Getting location...");
        btnAddLocation.setEnabled(false);

        LocationPermissionManager.getInstance(this)
            .getLocationWithPermission(this, permissionRequestLauncher, getLocationListener);
    }

    /**
     * method called when the get location fails, and resets the text back to its initial state
     */
    private void onGetLocationReject() {
        btnAddLocation.setText("Add my location");
        btnAddLocation.setEnabled(true);
    }

    /**
     * the listener that is called every time the location is updated after adding it to the post
     */
    private final LocationPermissionManager.Listener getLocationListener = locationData -> {
        jobLocationData = locationData;

        // Update UI
        locationDisplayText.setText("📍 " + jobLocationData.getName());
        locationDisplayText.setVisibility(View.VISIBLE);
        btnAddLocation.setText("Update location");
        btnAddLocation.setEnabled(true);
    };
    private void setupSearchBtn(){
        search.setOnClickListener(view->{
            Intent intent = new Intent(this,SearchingMaps.class);
            launcher.launch(intent);
        });
    }
    private void setSearchingMaps(){
        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                         double latitude = result.getData().getDoubleExtra("la",0);
                         double longitude = result.getData().getDoubleExtra("lo",0);
                         String name = result.getData().getStringExtra("name");
                         jobLocationData = new LocationData(latitude, longitude,name);

                        locationDisplayText.setText("📍 " + jobLocationData.getName());
                        locationDisplayText.setVisibility(View.VISIBLE);
                        btnAddLocation.setText("Update location");
                    }
                });

    }
}