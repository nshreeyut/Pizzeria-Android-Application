package com.example.project5;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.project5.pizzeria.Topping;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Order_Activity extends AppCompatActivity {
    private ListView availableToppingsListView;
    private ListView selectedToppingsListView;

    private List<Topping> availableToppings;  // Use Topping enum
    private List<Topping> selectedToppings;
    private ImageView pizzaImageView;


    private ArrayAdapter<Topping> availableToppingsAdapter;
    private ArrayAdapter<Topping> selectedToppingsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        availableToppingsListView = findViewById(R.id.availableToppingsListView);
        selectedToppingsListView = findViewById(R.id.selectedToppingsListView);

        availableToppings = new ArrayList<>(Arrays.asList(Topping.values())); // Populate from Topping enum
        selectedToppings = new ArrayList<>();
        availableToppingsAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1, // Built-in Android layout for list items
                availableToppings
        );
        selectedToppingsAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1, // Built-in Android layout for list items
                selectedToppings
        );
        availableToppingsListView.setAdapter(availableToppingsAdapter);
        selectedToppingsListView.setAdapter(selectedToppingsAdapter);

        pizzaImageView = findViewById(R.id.pizzaImageView);

        setupListeners();
        setupSpinners();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupListeners() {
        // Add topping from available to selected
        availableToppingsListView.setOnItemClickListener((parent, view, position, id) -> {
            Topping topping = availableToppings.get(position);
            availableToppings.remove(topping);
            selectedToppings.add(topping);

            // Notify adapters about data changes
            availableToppingsAdapter.notifyDataSetChanged();
            selectedToppingsAdapter.notifyDataSetChanged();
        });

        // Remove topping from selected to available
        selectedToppingsListView.setOnItemClickListener((parent, view, position, id) -> {
            Topping topping = selectedToppings.get(position);
            selectedToppings.remove(topping);
            availableToppings.add(topping);

            // Notify adapters about data changes
            availableToppingsAdapter.notifyDataSetChanged();
            selectedToppingsAdapter.notifyDataSetChanged();
        });
    }

    private void setupSpinners() {
        Spinner pizzaStyleSpinner = findViewById(R.id.pizzaStyleSpinner);
        Spinner pizzaSizeSpinner = findViewById(R.id.pizzaSizeSpinner);
        Spinner pizzaTypeSpinner = findViewById(R.id.pizzaTypeSpinner);

        pizzaStyleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePizzaImage();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        pizzaSizeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePizzaImage();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        pizzaTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePizzaImage();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updatePizzaImage() {
        // Get selected items from spinners
        Spinner pizzaStyleSpinner = findViewById(R.id.pizzaStyleSpinner);
        Spinner pizzaSizeSpinner = findViewById(R.id.pizzaSizeSpinner);
        Spinner pizzaTypeSpinner = findViewById(R.id.pizzaTypeSpinner);

        String style = pizzaStyleSpinner.getSelectedItem() != null ? pizzaStyleSpinner.getSelectedItem().toString() : "";
        String size = pizzaSizeSpinner.getSelectedItem() != null ? pizzaSizeSpinner.getSelectedItem().toString() : "";
        String type = pizzaTypeSpinner.getSelectedItem() != null ? pizzaTypeSpinner.getSelectedItem().toString() : "";

        // Generate resource name dynamically
        String imageName = style + "_" + type + "_" + size; // e.g., "Chicago_Deluxe_Large"
        imageName = imageName.toLowerCase().replace(" ", "_"); // Ensure it matches resource naming convention

        // Get the resource ID for the image
        int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());

        // Update the ImageView with the selected pizza image
        if (resId != 0) { // If image exists
            pizzaImageView.setImageResource(resId);
        } else {
            pizzaImageView.setImageResource(R.drawable.default_image); // Fallback image
        }
    }

}