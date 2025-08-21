package com.example.rentaluapk;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RentalAdapter adapter;
    private List<Rental> rentalList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_activity);

        Button postButton = findViewById(R.id.postButton);
        ImageView profileIcon = findViewById(R.id.profileIcon);
        SearchView searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.recyclerView);

        dbHelper = new DBHelper(this);

        postButton.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, PostCreateActivity.class);
            startActivity(intent);
        });
        profileIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HomeActivity.this, UserProfileActivity.class);
                startActivity(intent);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        rentalList = new ArrayList<>();
        loadRentalsFromDatabase();

        adapter = new RentalAdapter(this, rentalList);
        adapter.setOnItemClickListener(rental -> {
            Intent intent = new Intent(HomeActivity.this, PostDetailActivity.class);
            intent.putExtra("referenceNumber", rental.getReferenceNumber());
            intent.putExtra("propertyType", rental.getPropertyType());
            intent.putExtra("reporterName", rental.getReporterName());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });
    }

    private void loadRentalsFromDatabase() {
        rentalList.clear();
        Cursor cursor = dbHelper.getAllRentals();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String referenceNumber = cursor.getString(cursor.getColumnIndexOrThrow("reference_number"));
                String propertyType = cursor.getString(cursor.getColumnIndexOrThrow("property_type"));
                String reporterName = cursor.getString(cursor.getColumnIndexOrThrow("reporter_name"));
                String imagePath = cursor.getString(cursor.getColumnIndexOrThrow("image_path"));

                Bitmap bitmap = null;
                if (imagePath != null && !imagePath.isEmpty()) {
                    bitmap = BitmapFactory.decodeFile(imagePath);
                }

                rentalList.add(new Rental(referenceNumber, propertyType, reporterName, bitmap));
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No rentals found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRentalsFromDatabase();
        if (adapter != null)
            adapter.notifyDataSetChanged();
    }
}