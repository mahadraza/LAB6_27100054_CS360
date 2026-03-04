package com.example.lab5_starter;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements CityDialogFragment.CityDialogListener {

    private Button addCityButton;
    private RecyclerView cityRecyclerView;
    private TextView emptyText;

    private ArrayList<City> cityArrayList;
    private CityRecyclerAdapter cityArrayAdapter;

    private FirebaseFirestore db;
    private CollectionReference citiesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addCityButton = findViewById(R.id.buttonAddCity);
        cityRecyclerView = findViewById(R.id.listviewCities);
        emptyText = findViewById(R.id.emptyText);

        cityArrayList = new ArrayList<>();
        cityArrayAdapter = new CityRecyclerAdapter(this, cityArrayList, city -> {
            CityDialogFragment cityDialogFragment = CityDialogFragment.newInstance(city);
            cityDialogFragment.show(getSupportFragmentManager(), "City Details");
        });

        cityRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cityRecyclerView.setAdapter(cityArrayAdapter);

        // Default empty state (so you never see a confusing blank black screen)
        emptyText.setText("No cities yet — tap Add City");
        emptyText.setVisibility(View.VISIBLE);

        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        citiesRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e("Firestore", "Listener error", error);
                emptyText.setText("Firestore error / no internet.\nCheck emulator network.");
                emptyText.setVisibility(View.VISIBLE);
                return;
            }

            cityArrayList.clear();

            if (value != null && !value.isEmpty()) {
                for (var snapshot : value) {
                    String name = snapshot.getString("name");
                    String province = snapshot.getString("province");


                    if (name != null && province != null) {
                        cityArrayList.add(new City(name, province));
                    }
                }
            }

            cityArrayAdapter.notifyDataSetChanged();

            if (cityArrayList.isEmpty()) {
                emptyText.setText("No cities yet — tap Add City");
                emptyText.setVisibility(View.VISIBLE);
            } else {
                emptyText.setVisibility(View.GONE);
            }
        });

        addCityButton.setOnClickListener(view -> {
            CityDialogFragment cityDialogFragment = new CityDialogFragment();
            cityDialogFragment.show(getSupportFragmentManager(), "Add City");
        });

        // Swipe to delete with red background
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();

                // Safety check
                if (position < 0 || position >= cityArrayList.size()) {
                    cityArrayAdapter.notifyDataSetChanged();
                    return;
                }

                City city = cityArrayList.get(position);
                deleteCity(city);
            }

            @Override
            public void onChildDraw(@NonNull Canvas c,
                                    @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {

                View itemView = viewHolder.itemView;

                ColorDrawable background = new ColorDrawable(Color.RED);
                if (dX > 0) {
                    background.setBounds(itemView.getLeft(), itemView.getTop(),
                            itemView.getLeft() + (int) dX, itemView.getBottom());
                } else {
                    background.setBounds(itemView.getRight() + (int) dX, itemView.getTop(),
                            itemView.getRight(), itemView.getBottom());
                }
                background.draw(c);

                Paint paint = new Paint();
                paint.setColor(Color.WHITE);
                paint.setTextSize(50f);
                paint.setAntiAlias(true);

                float textY = itemView.getTop()
                        + (itemView.getBottom() - itemView.getTop()) / 2f + 18f;

                if (dX > 0) {
                    c.drawText("🗑 Delete", itemView.getLeft() + 40f, textY, paint);
                } else {
                    c.drawText("🗑 Delete", itemView.getRight() - 220f, textY, paint);
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        }).attachToRecyclerView(cityRecyclerView);
    }

    private void deleteCity(City city) {
        citiesRef.document(city.getName())
                .delete()
                .addOnSuccessListener(aVoid ->
                        Log.d("Firestore", "City deleted!"))
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error deleting city", e);
                    // refresh UI if delete failed
                    cityArrayAdapter.notifyDataSetChanged();
                });
    }

    @Override
    public void updateCity(City city, String title, String province) {
        // delete old doc by old name, then write new doc by new name
        citiesRef.document(city.getName()).delete();
        citiesRef.document(title).set(new City(title, province));
    }

    @Override
    public void addCity(City city) {
        citiesRef.document(city.getName())
                .set(city)
                .addOnSuccessListener(aVoid ->
                        Log.d("Firestore", "City added!"))
                .addOnFailureListener(e ->
                        Log.e("Firestore", "Error adding city", e));
    }
}
