package com.example.rentaluapk;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class PostDetailActivity extends AppCompatActivity {

    private ImageView imageHouse, btnBack;
    private TextView textReferenceNumber, textPropertyType, textBedrooms, textDateTime,
            textRentPrice, textFurniture, textRemarks, textReporterName;

    private TextView btnEdit, btnDelete;
    private SharedPreferences sharedPreferences;
    private String userEmail;
    private  String reporterName;

    private String imagePath;
    private String referenceNumber;

    private DBHelper dbHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.post_detail_activity);

        dbHelper = new DBHelper(this);

        btnBack = findViewById(R.id.btnBack);
        imageHouse = findViewById(R.id.imageHouse);
        textReferenceNumber = findViewById(R.id.textReferenceNumber);
        textPropertyType = findViewById(R.id.textPropertyType);
        textBedrooms = findViewById(R.id.textBedrooms);
        textDateTime = findViewById(R.id.textDateTime);
        textRentPrice = findViewById(R.id.textRentPrice);
        textFurniture = findViewById(R.id.textFurniture);
        textRemarks = findViewById(R.id.textRemarks);
        textReporterName = findViewById(R.id.textReporterName);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Property Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        btnBack.setOnClickListener(v -> finish());

        if (getIntent() != null) {
            referenceNumber = getIntent().getStringExtra("referenceNumber");

            Cursor cursor = dbHelper.getRentalByReference(referenceNumber);
            if (cursor != null && cursor.moveToFirst()) {
                imagePath = cursor.getString(cursor.getColumnIndexOrThrow("image_path"));
                String propertyType = cursor.getString(cursor.getColumnIndexOrThrow("property_type"));
                String bedrooms = cursor.getString(cursor.getColumnIndexOrThrow("bedrooms"));
                String dateTime = cursor.getString(cursor.getColumnIndexOrThrow("date_time"));
                String rentPrice = cursor.getString(cursor.getColumnIndexOrThrow("rent_price"));
                String furnitureType = cursor.getString(cursor.getColumnIndexOrThrow("furniture_type"));
                String remark = cursor.getString(cursor.getColumnIndexOrThrow("remark"));
                reporterName = cursor.getString(cursor.getColumnIndexOrThrow("reporter_name"));

                if (imagePath != null && !imagePath.isEmpty()) {
                    imageHouse.setImageURI(Uri.parse(imagePath));
                } else {
                    imageHouse.setImageResource(R.drawable.home_sample);
                }

                textReferenceNumber.setText(referenceNumber);
                textPropertyType.setText(propertyType);
                textBedrooms.setText(bedrooms);
                textDateTime.setText(dateTime);
                textRentPrice.setText(rentPrice);
                textFurniture.setText(furnitureType);
                textRemarks.setText(remark);
                textReporterName.setText(reporterName);

                cursor.close();
            } else {
                Toast.makeText(this, "Failed to load post", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        String loggedInUser = getLoggedInUsername();
        if (!loggedInUser.equals(reporterName) || loggedInUser.isEmpty()) {
            btnEdit.setEnabled(false);
            btnDelete.setEnabled(false);
        } else {
            btnEdit.setEnabled(true);
            btnDelete.setEnabled(true);
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(PostDetailActivity.this, PostCreateActivity.class);

            intent.putExtra("imagePath", imagePath);
            intent.putExtra("referenceNumber", referenceNumber);
            intent.putExtra("propertyType", textPropertyType.getText().toString());
            intent.putExtra("bedrooms", textBedrooms.getText().toString());
            intent.putExtra("dateTime", textDateTime.getText().toString());
            intent.putExtra("rentPrice", textRentPrice.getText().toString());
            intent.putExtra("furniture", textFurniture.getText().toString());
            intent.putExtra("remarks", textRemarks.getText().toString());
            intent.putExtra("reporterName", textReporterName.getText().toString());

            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(PostDetailActivity.this)
                    .setTitle("Delete Post")
                    .setMessage("Are you sure you want to delete this post?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        deletePost();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void deletePost() {
        if (referenceNumber != null) {
            boolean success = dbHelper.deleteRental(referenceNumber);
            if (success) {
                Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to delete post", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Invalid reference number", Toast.LENGTH_SHORT).show();
        }
    }

    private String getLoggedInUsername() {
        sharedPreferences = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userEmail = sharedPreferences.getString("user_email", null);
        if (userEmail != null) {
            String userName = dbHelper.getUserName(userEmail);
            return userName;
        };
        return "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
