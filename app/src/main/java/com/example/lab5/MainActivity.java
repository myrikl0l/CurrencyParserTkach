package com.example.lab5;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import classes.DataLoader;

// Implements the updated interface for data loading callbacks
public class MainActivity extends AppCompatActivity implements DataLoader.OnDataLoadedListener {

    private ListView listViewCurrencies;
    private EditText editTextFilter;
    private ArrayAdapter<String> adapter;
    private List<String> allCurrencies = new ArrayList<>();
    private List<String> filteredCurrencies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listViewCurrencies = findViewById(R.id.listViewCurrencies);
        editTextFilter = findViewById(R.id.editTextFilter);

        // Initialize the adapter with the filtered list
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filteredCurrencies);
        listViewCurrencies.setAdapter(adapter);

        // Start loading data from the new URL
        String url = "http://www.floatrates.com/daily/usd.xml";
        // DataLoader takes 'this' (the activity) as the OnDataLoadedListener
        new DataLoader(this).execute(url);

        // Set up the TextWatcher for the filter EditText
        editTextFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Filter the list whenever the text changes
                filterCurrencies(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Method called upon successful data loading and parsing
    @Override
    public void onDataLoaded(List<String> data) {
        // Clear the existing list and add all new data
        allCurrencies.clear();
        allCurrencies.addAll(data);

        // Update the list displayed on the screen based on the current filter text
        filterCurrencies(editTextFilter.getText().toString());
    }

    // Method called when an error occurs during loading or parsing
    @Override
    public void onError() {
        Toast.makeText(this, "Failed to load or parse data.", Toast.LENGTH_LONG).show();
    }

    // Method to filter the currencies based on the input text
    private void filterCurrencies(String text) {
        filteredCurrencies.clear();
        if (text.isEmpty()) {
            // If the filter text is empty, show all currencies
            filteredCurrencies.addAll(allCurrencies);
        } else {
            // Otherwise, filter based on case-insensitive containment
            String lowerCaseFilter = text.toLowerCase();
            for (String currency : allCurrencies) {
                if (currency.toLowerCase().contains(lowerCaseFilter)) {
                    filteredCurrencies.add(currency);
                }
            }
        }
        // Notify the adapter that the underlying data has changed
        adapter.notifyDataSetChanged();
    }
}