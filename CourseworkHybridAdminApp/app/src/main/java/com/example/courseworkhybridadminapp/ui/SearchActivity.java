package com.example.courseworkhybridadminapp.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.repository.ProjectRepository;
import com.example.courseworkhybridadminapp.model.Project;
import com.example.courseworkhybridadminapp.ui.manager.ProjectManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;

/**
 * Search & Filter Screen for Projects.
 *
 * Operational Flow:
 * 1. User enters keywords in SearchView → Real-time basic search.
 * 2. User clicks Filter icon → Advanced filter panel appears.
 * 3. User fills in filters → clicks "Apply" → Advanced Search execution.
 * 4. Chips display active filters; clicking 'X' removes individual filters.
 * 5. Clicking a result item → Navigates to ProjectDetailActivity.
 */
public class SearchActivity extends AppCompatActivity
        implements ProjectManager.OnProjectActionListener {

    // ===== UI Components =====
    private SearchView       searchView;
    private View             panelFilter;
    private View             scrollChips;
    private ChipGroup        chipGroupActiveFilters;
    private TextView         tvResultCount, tvEmpty;
    private RecyclerView     recyclerView;
    private AutoCompleteTextView actvFilterStatus;
    private TextInputEditText etFilterManager, etDateFrom, etDateTo;
    private MaterialButton    btnApplyFilter, btnResetFilter;

    // ===== Data & Adapter =====
    private ProjectRepository projectRepo;
    private ProjectManager    projectManager;

    // Currently applied filter parameters (null = no filter)
    private String filterQuery   = "";
    private String filterStatus  = null;
    private String filterManager = null;
    private String filterDateFrom= null;
    private String filterDateTo  = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        projectRepo = new ProjectRepository(this);

        initToolbar();
        initViews();
        setupStatusSpinner();
        setupRecyclerView();

        // Initial load (empty or all depending on requirements; currently empty)
        performSearch();
    }

    private void initToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Search Projects");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initViews() {
        searchView             = findViewById(R.id.searchView);
        panelFilter            = findViewById(R.id.panelFilter);
        scrollChips            = findViewById(R.id.scrollChips);
        chipGroupActiveFilters = findViewById(R.id.chipGroupActiveFilters);
        tvResultCount          = findViewById(R.id.tvResultCount);
        tvEmpty                = findViewById(R.id.tvEmpty);
        recyclerView           = findViewById(R.id.recyclerViewResults);

        actvFilterStatus       = findViewById(R.id.actvFilterStatus);
        etFilterManager        = findViewById(R.id.etFilterManager);
        etDateFrom             = findViewById(R.id.etDateFrom);
        etDateTo               = findViewById(R.id.etDateTo);

        btnApplyFilter         = findViewById(R.id.btnApplyFilter);
        btnResetFilter         = findViewById(R.id.btnResetFilter);

        /* The toggle button logic (e.g., btnToggleFilter) depends on the layout implementation.
           If the toggle button is placed on the Toolbar or as a separate View,
           it should trigger toggleFilterPanel().
        */

        // SearchView listener
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterQuery = query;
                performSearch();
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterQuery = newText;
                performSearch(); // Real-time search
                return true;
            }
        });

        // Date Pickers
        etDateFrom.setOnClickListener(v -> showDatePicker(etDateFrom, true));
        etDateTo.setOnClickListener(v -> showDatePicker(etDateTo, false));

        // Apply Button
        btnApplyFilter.setOnClickListener(v -> {
            filterStatus  = actvFilterStatus.getText().toString().trim();
            if (filterStatus.equals("All")) filterStatus = null;

            filterManager = etFilterManager.getText().toString().trim();
            if (filterManager.isEmpty()) filterManager = null;

            filterDateFrom = etDateFrom.getText().toString().trim();
            if (filterDateFrom.isEmpty()) filterDateFrom = null;

            filterDateTo = etDateTo.getText().toString().trim();
            if (filterDateTo.isEmpty()) filterDateTo = null;

            panelFilter.setVisibility(View.GONE); // Close panel after applying
            performSearch();
        });

        // Reset Button
        btnResetFilter.setOnClickListener(v -> clearAllFilters());
    }

    private void setupStatusSpinner() {
        String[] statuses = {"All", "Active", "Planning", "Completed", "On Hold"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, statuses);
        actvFilterStatus.setAdapter(adapter);
        actvFilterStatus.setText("All", false);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Use the existing ProjectManager (Adapter) from ProjectListActivity
        projectManager = new ProjectManager(this, null, this);
        recyclerView.setAdapter(projectManager);
    }

    private void toggleFilterPanel() {
        if (panelFilter.getVisibility() == View.VISIBLE) {
            panelFilter.setVisibility(View.GONE);
        } else {
            panelFilter.setVisibility(View.VISIBLE);
        }
    }

    private void clearAllFilters() {
        filterQuery = "";
        searchView.setQuery("", false);

        filterStatus = null;
        actvFilterStatus.setText("All", false);

        filterManager = null;
        etFilterManager.setText("");

        filterDateFrom = null;
        etDateFrom.setText("");

        filterDateTo = null;
        etDateTo.setText("");

        performSearch();
    }

    /**
     * Primary function to call the Repository and fetch data based on filter parameters.
     */
    private void performSearch() {
        // Call repository filter - Uses searchAdvanced from ProjectRepository
        List<Project> results = projectRepo.searchAdvanced(
                filterQuery, filterStatus, filterManager, filterDateFrom, filterDateTo
        );

        projectManager.updateData(results);

        // UI update
        tvResultCount.setText("Results: " + results.size());
        boolean isEmpty = results.isEmpty();
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        updateFilterChips();
    }

    /**
     * Displays Chips representing the currently active filters.
     */
    private void updateFilterChips() {
        chipGroupActiveFilters.removeAllViews();
        boolean hasActiveFilter = false;

        if (filterStatus != null) {
            addFilterChip("Status: " + filterStatus, () -> {
                filterStatus = null;
                actvFilterStatus.setText("All", false);
                performSearch();
            });
            hasActiveFilter = true;
        }

        if (filterManager != null) {
            addFilterChip("Manager: " + filterManager, () -> {
                filterManager = null;
                etFilterManager.setText("");
                performSearch();
            });
            hasActiveFilter = true;
        }

        if (filterDateFrom != null || filterDateTo != null) {
            String label = "Date: " + (filterDateFrom != null ? filterDateFrom : "...")
                    + " -> " + (filterDateTo != null ? filterDateTo : "...");
            addFilterChip(label, () -> {
                filterDateFrom = null;
                filterDateTo = null;
                etDateFrom.setText("");
                etDateTo.setText("");
                performSearch();
            });
            hasActiveFilter = true;
        }

        // Only show scrollChips if at least one filter is active
        scrollChips.setVisibility(hasActiveFilter ? View.VISIBLE : View.GONE);
    }

    /**
     * Creates and adds a Chip to the ChipGroup.
     *
     * @param label   Display text on the chip
     * @param onClose Runnable executed when the 'X' button on the chip is clicked
     */
    private void addFilterChip(String label, Runnable onClose) {
        Chip chip = new Chip(this);
        chip.setText(label);
        chip.setCloseIconVisible(true);    // Show 'X' button
        chip.setChipBackgroundColorResource(R.color.chip_background);
        chip.setTextColor(0xFFFFFFFF);
        chip.setOnCloseIconClickListener(v -> onClose.run()); // Trigger callback on click
        chipGroupActiveFilters.addView(chip);
    }

    // =========================================================
    //                  DATE PICKER
    // =========================================================

    private void showDatePicker(TextInputEditText targetField, boolean isDateFrom) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    String date = String.format("%02d/%02d/%04d", day, month + 1, year);
                    targetField.setText(date);
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    // =========================================================
    //              ADAPTER CALLBACKS (OnProjectActionListener)
    // =========================================================

    @Override
    public void onItemClick(Project project) {
        Intent intent = new Intent(this, ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.getId());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Project project) {
        Intent intent = new Intent(this, AddProjectActivity.class);
        intent.putExtra(AddProjectActivity.EXTRA_PROJECT_ID, project.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Project project) {
        /* Direct deletion may not be required on the search screen,
           or call the repo to delete and refresh the view.
        */
        if (projectRepo.removeProject(project.getId())) {
            performSearch();
        }
    }
}