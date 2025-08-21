package com.example.rentaluapk;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PostCreateActivity extends AppCompatActivity {

    private static final int REQUEST_READ_EXTERNAL_STORAGE = 100;

    private TextInputEditText inputReferenceNumber, inputDateTime, inputRentPrice, inputRemarks, inputReporterName;
    private Spinner spinnerPropertyType, spinnerBedrooms, spinnerFurniture;
    private ImageView imagePreview, backButton;
    private MaterialButton btnSelectImage, btnSubmit;

    private Uri selectedImageUri = null;
    private String imagePath = null;

    private SharedPreferences sharedPreferences;
    private String userEmail;
    private DBHelper dbHelper;

    private boolean isEditMode = false;
    private String originalReferenceNumber = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    imagePreview.setImageURI(selectedImageUri);
                    imagePath = getPathFromUri(selectedImageUri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_create_activity);

        backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        inputReferenceNumber = findViewById(R.id.inputReferenceNumber);
        inputDateTime = findViewById(R.id.inputDateTime);
        inputRentPrice = findViewById(R.id.inputRentPrice);
        inputRemarks = findViewById(R.id.inputRemarks);
        inputReporterName = findViewById(R.id.inputReporterName);

        spinnerPropertyType = findViewById(R.id.spinnerPropertyType);
        spinnerBedrooms = findViewById(R.id.spinnerBedrooms);
        spinnerFurniture = findViewById(R.id.spinnerFurniture);

        imagePreview = findViewById(R.id.imagePreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSubmit = findViewById(R.id.btnSubmit);

        dbHelper = new DBHelper(this);
        getLoggedInUsername();

        setupSpinners();
        setupDateTimePicker();
        setupImageSelector();

        // Check if this is edit mode
        if (getIntent() != null && getIntent().hasExtra("referenceNumber")) {
            isEditMode = true;
            originalReferenceNumber = getIntent().getStringExtra("referenceNumber");
            loadRentalDataFromIntent();
        }
        btnSubmit.setText(isEditMode ? "Edit Post" : "Post Rental");

        setupSubmitButton();

    }

    private void loadRentalDataFromIntent() {
        inputReferenceNumber.setText(originalReferenceNumber);
        inputReferenceNumber.setEnabled(false); // Prevent editing ref number

        imagePath = getIntent().getStringExtra("imagePath");
        if (imagePath != null && !imagePath.isEmpty()) {
            imagePreview.setImageURI(Uri.parse(imagePath));
        }

        setSpinnerSelection(spinnerPropertyType, getIntent().getStringExtra("propertyType"));
        setSpinnerSelection(spinnerBedrooms, getIntent().getStringExtra("bedrooms"));
        setSpinnerSelection(spinnerFurniture, getIntent().getStringExtra("furniture"));

        inputDateTime.setText(getIntent().getStringExtra("dateTime"));
        inputRentPrice.setText(getIntent().getStringExtra("rentPrice"));
        inputRemarks.setText(getIntent().getStringExtra("remarks"));
        inputReporterName.setText(getIntent().getStringExtra("reporterName"));
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null) return;
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (value.equalsIgnoreCase(adapter.getItem(i).toString())) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setupSpinners() {
        spinnerPropertyType.setAdapter(ArrayAdapter.createFromResource(
                this, R.array.property_type, android.R.layout.simple_spinner_item));
        spinnerBedrooms.setAdapter(ArrayAdapter.createFromResource(
                this, R.array.bedRoom_type, android.R.layout.simple_spinner_item));
        spinnerFurniture.setAdapter(ArrayAdapter.createFromResource(
                this, R.array.furniture_types, android.R.layout.simple_spinner_item));
    }

    private void setupDateTimePicker() {
        inputDateTime.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(PostCreateActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        new TimePickerDialog(PostCreateActivity.this,
                                (timeView, hourOfDay, minute) -> {
                                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                    calendar.set(Calendar.MINUTE, minute);
                                    String dateTimeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                                            .format(calendar.getTime());
                                    inputDateTime.setText(dateTimeStr);
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true).show();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void setupImageSelector() {
        btnSelectImage.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_READ_EXTERNAL_STORAGE);
                } else {
                    openImagePicker();
                }
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_READ_EXTERNAL_STORAGE);
                } else {
                    openImagePicker();
                }
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission denied to access images", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void setupSubmitButton() {
        btnSubmit.setOnClickListener(v -> {
            if (TextUtils.isEmpty(inputReferenceNumber.getText())) {
                inputReferenceNumber.setError("Reference Number is required");
                return;
            }

            if (spinnerPropertyType.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select a Property Type", Toast.LENGTH_SHORT).show();
                return;
            }

            if (spinnerBedrooms.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select Bedrooms", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(inputDateTime.getText())) {
                inputDateTime.setError("Date and Time is required");
                return;
            }

            if (TextUtils.isEmpty(inputRentPrice.getText())) {
                inputRentPrice.setError("Monthly Rent Price is required");
                return;
            }

            if (TextUtils.isEmpty(inputReporterName.getText())) {
                inputReporterName.setError("Reporter Name is required");
                return;
            }

            if (TextUtils.isEmpty(imagePath)) {
                Toast.makeText(this, "Please select a house image", Toast.LENGTH_SHORT).show();
                return;
            }

            String ref = inputReferenceNumber.getText().toString().trim();
            String propertyType = spinnerPropertyType.getSelectedItem().toString();
            String bedrooms = spinnerBedrooms.getSelectedItem().toString();
            String dateTime = inputDateTime.getText().toString().trim();
            double rentPrice = Double.parseDouble(inputRentPrice.getText().toString().trim());
            String furniture = spinnerFurniture.getSelectedItem().toString();
            String remarks = inputRemarks.getText().toString().trim();
            String reporter = inputReporterName.getText().toString().trim();

            boolean success;
            if (isEditMode) {
                success = dbHelper.updateRental(ref, propertyType, bedrooms, dateTime,
                        rentPrice, furniture, remarks, reporter, userEmail != null ? userEmail : "", imagePath);
            } else {
                success = dbHelper.addRental(ref, propertyType, bedrooms, dateTime,
                        rentPrice, furniture, remarks, reporter, userEmail != null ? userEmail : "", imagePath);
            }

            if (success) {
                Toast.makeText(this, isEditMode ? "Rental updated successfully!" : "Rental posted successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PostCreateActivity.this, HomeActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, isEditMode ? "Failed to update rental" : "Failed to post rental", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getPathFromUri(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        try (android.database.Cursor cursor = getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                return cursor.getString(index);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void getLoggedInUsername() {
        sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userEmail = sharedPreferences.getString("user_email", null);
        if (userEmail != null) {
            String userName = dbHelper.getUserName(userEmail);
            inputReporterName.setText(userName != null ? userName : "Unknown User");
        }
    }
}
