package com.example.project5;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project5.pizzeria.*;
import com.example.project5.management.*;

import java.util.ArrayList;

public class Order_Activity extends AppCompatActivity {
    private Pizza currentPizza;
    private PizzaFactory currentFactory;
    private String selectedStyle;
    private String selectedType;
    private OrderManager orderManager; // OrderManager instance to manage orders

    private Spinner pizzaStyleSpinner, pizzaSizeSpinner, pizzaTypeSpinner;
    private ListView availableToppingsListView, selectedToppingsListView;
    private Button addToOrderButton, clearSelectionButton, viewOrderCartButton;
    private TextView pizzaTotalLabel;
    private ImageView pizzaImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        pizzaStyleSpinner = findViewById(R.id.pizzaStyleSpinner);
        pizzaSizeSpinner = findViewById(R.id.pizzaSizeSpinner);
        pizzaTypeSpinner = findViewById(R.id.pizzaTypeSpinner);
        availableToppingsListView = findViewById(R.id.availableToppingsListView);
        selectedToppingsListView = findViewById(R.id.selectedToppingsListView);
        addToOrderButton = findViewById(R.id.addToOrderButton);
        clearSelectionButton = findViewById(R.id.clearSelectionButton);
        viewOrderCartButton = findViewById(R.id.viewOrderCartButton);
        pizzaTotalLabel = findViewById(R.id.pizzaTotalLabel);
        pizzaImageView = findViewById(R.id.pizzaImageView);

        // Set default label
        pizzaTotalLabel.setText("Pizza Total: $0.00");

        // Initialize dropdowns with data
        initializeDropdowns();

        // Set up listeners
        setupListeners();
    }

    private void initializeDropdowns() {
        // Populate pizza style spinner
        ArrayAdapter<String> styleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"New York Style", "Chicago Style"});
        styleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pizzaStyleSpinner.setAdapter(styleAdapter);

        // Populate pizza type spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Deluxe", "BBQ Chicken", "Meatzza", "Build Your Own"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pizzaTypeSpinner.setAdapter(typeAdapter);

        // Populate pizza size spinner
        ArrayAdapter<Size> sizeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                Size.values());
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        pizzaSizeSpinner.setAdapter(sizeAdapter);

        // Populate available toppings
        ArrayAdapter<Topping> toppingAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                Topping.values());
        availableToppingsListView.setAdapter(toppingAdapter);
    }

    private void setupListeners() {
        // Set listener for pizzaStyleSpinner
        pizzaStyleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStyle = parent.getItemAtPosition(position).toString();
                onPizzaStyleSelected(selectedStyle);
                updatePizzaImage();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: Handle no selection
            }
        });

        // Set listener for pizzaTypeSpinner
        pizzaTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedType = parent.getItemAtPosition(position).toString();
                onPizzaTypeSelected(selectedType);
                updatePizzaImage();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: Handle no selection
            }
        });

        // Set listener for pizzaSizeSpinner
        pizzaSizeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (currentPizza != null) {
                    currentPizza.setSize(Size.valueOf(parent.getItemAtPosition(position).toString()));
                    updatePizzaPrice();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: Handle no selection
            }
        });

        // Set listener for Add to Order button
        addToOrderButton.setOnClickListener(v -> onAddToOrderClick());

        // Set listener for Clear Selection button
        clearSelectionButton.setOnClickListener(v -> clearSelection());

        // Set listener for View Order Cart button
        viewOrderCartButton.setOnClickListener(v -> viewOrderCart());
    }


    private void onPizzaTypeSelected(String pizzaType) {
        if (pizzaType == null || currentFactory == null) return;

        selectedToppingsListView.setAdapter(null);

        switch (pizzaType) {
            case "Deluxe":
                currentPizza = currentFactory.createDeluxe();
                break;
            case "BBQ Chicken":
                currentPizza = currentFactory.createBBQChicken();
                break;
            case "Meatzza":
                currentPizza = currentFactory.createMeatzza();
                break;
            case "Build Your Own":
                currentPizza = currentFactory.createBuildYourOwn();
                break;
            default:
                currentPizza = null;
                return; // Exit if no valid pizza type is selected
        }

        currentPizza.setSize(Size.SMALL);
        updatePizzaPrice(); // Update price based on default size
    }


    private void onPizzaStyleSelected(String style) {
        switch (style) {
            case "New York Style":
                currentFactory = new NYPizza();
                break;
            case "Chicago Style":
                currentFactory = new ChicagoPizza();
                break;
        }
        if (currentPizza == null && selectedType != null) {
            onPizzaTypeSelected(selectedType);
        }
    }

    private void updatePizzaPrice() {
        if (currentPizza == null || currentPizza.getSize() == null) {
            pizzaTotalLabel.setText("Pizza Total: $0.00");
            return;
        }

        double totalPrice = currentPizza.price();
        if (currentPizza instanceof BuildYourOwn) {
            int toppingCount = selectedToppingsListView.getCount();
            totalPrice += toppingCount * BuildYourOwn.getToppingCost();
        }

        pizzaTotalLabel.setText(String.format("Pizza Total: $%.2f", totalPrice));
    }

    private void updatePizzaImage() {
        if (selectedStyle == null || selectedType == null) return;

        String imagePath = selectedStyle.toLowerCase().replace(" ", "_")
                + "_" + selectedType.toLowerCase().replace(" ", "_") + ".png";
        int imageResId = getResources().getIdentifier(imagePath, "drawable", getPackageName());
        pizzaImageView.setImageResource(imageResId);
    }

    private void onAddToOrderClick() {
        if (currentPizza == null || pizzaSizeSpinner.getSelectedItem() == null) {
            Toast.makeText(this, "Please select a pizza type, style, and size.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentPizza instanceof BuildYourOwn) {
            ArrayList<Topping> selectedToppings = new ArrayList<>();
            for (int i = 0; i < selectedToppingsListView.getCount(); i++) {
                selectedToppings.add((Topping) selectedToppingsListView.getItemAtPosition(i));
            }
            ((BuildYourOwn) currentPizza).setToppings(selectedToppings);
        }

        orderManager.addPizzaToCurrentOrder(currentPizza);
        Toast.makeText(this, "Pizza added to order.", Toast.LENGTH_SHORT).show();
        clearSelection();
    }

    private void clearSelection() {
        pizzaStyleSpinner.setSelection(0);
        pizzaTypeSpinner.setSelection(0);
        pizzaSizeSpinner.setSelection(0);
        availableToppingsListView.clearChoices();
        selectedToppingsListView.clearChoices();
        pizzaTotalLabel.setText("Pizza Total: $0.00");
        pizzaImageView.setImageResource(0); // Reset image view
        currentPizza = null;
    }

    private void viewOrderCart() {
        // Navigate to Order Details Activity
        Toast.makeText(this, "Viewing Order Cart", Toast.LENGTH_SHORT).show();
    }
}
