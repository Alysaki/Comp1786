package com.example.courseworkhybridadminapp.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.repository.ProjectRepository;
import com.example.courseworkhybridadminapp.model.Project;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

/**
 * Activity for creating a new project or editing an existing one.
 *
 * Operating modes:
 * ADD  mode — launched without EXTRA_PROJECT_ID; all fields are blank.
 * EDIT mode — launched with EXTRA_PROJECT_ID; fields are pre-filled from the database.
 *
 * Save workflow (per coursework specification):
 * 1. User fills in the form and taps "Review & Save".
 * 2. Input is validated; any error is displayed inline on the offending field.
 * 3. If validation passes, a confirmation AlertDialog summarises all entered details.
 * 4. On "Confirm", the record is persisted and the Activity finishes.
 * 5. On "Edit", the dialog is dismissed and the user can revise the form.
 */
public class AddProjectActivity extends AppCompatActivity {

    /** Intent extra key used to pass the project ID when opening in EDIT mode. */
    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    // UI components (Views from XML)
    // TextInputLayouts wrap the EditTexts to provide floating labels and inline error messages (the red text)
    private TextInputLayout   tilProjectCode, tilName, tilDescription, tilStartDate,
            tilEndDate, tilManager, tilStatus, tilBudget;

    // TextInputEditTexts are where the user actually types the text
    private TextInputEditText etProjectCode, etName, etDescription, etStartDate,
            etEndDate, etManager, etBudget,
            etSpecialReq, etClientDept, etCustomFields;

    // AutoCompleteTextView is used to create a Dropdown Menu for the Status field
    private AutoCompleteTextView actvStatus;

    // Data / State variables
    private ProjectRepository projectRepo; // Handles communication with SQLite
    private int     projectId  = -1;       // -1 means ADD mode. If > 0, it means EDIT mode.
    private boolean isEditMode = false;

    // Allowed status values for the dropdown
    private static final String[] STATUS_OPTIONS = {
            Project.STATUS_ACTIVE, Project.STATUS_COMPLETED, Project.STATUS_ON_HOLD
    };


    //  LIFECYCLE
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_project);

        // Check if a Project ID was passed from the previous screen.
        // If yes, we are Editing. If no (returns -1), we are Adding.
        projectId  = getIntent().getIntExtra(EXTRA_PROJECT_ID, -1);
        isEditMode = (projectId != -1);
        projectRepo = new ProjectRepository(this);

        // Setup the UI components
        initViews();
        setupStatusDropdown();
        setupDatePickers();

        // If we are editing, fetch the project from DB and fill the fields automatically
        if (isEditMode) {
            populateFormForEdit();
        }

        // Handle Save button click
        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> onSaveButtonClicked());
    }


    //  INITIALISATION & SETUP
    /** Binds all XML view references to their Java counterparts. */
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // Dynamically change the screen title based on the mode
            getSupportActionBar().setTitle(isEditMode ? "Edit Project" : "Add Project");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show back arrow
        }

        // Link TextInputLayouts
        tilProjectCode = findViewById(R.id.tilProjectCode);
        tilName        = findViewById(R.id.tilName);
        tilDescription = findViewById(R.id.tilDescription);
        tilStartDate   = findViewById(R.id.tilStartDate);
        tilEndDate     = findViewById(R.id.tilEndDate);
        tilManager     = findViewById(R.id.tilManager);
        tilStatus      = findViewById(R.id.tilStatus);
        tilBudget      = findViewById(R.id.tilBudget);

        // Link EditTexts
        etProjectCode  = findViewById(R.id.etProjectCode);
        etName         = findViewById(R.id.etName);
        etDescription  = findViewById(R.id.etDescription);
        etStartDate    = findViewById(R.id.etStartDate);
        etEndDate      = findViewById(R.id.etEndDate);
        etManager      = findViewById(R.id.etManager);
        etBudget       = findViewById(R.id.etBudget);
        etSpecialReq   = findViewById(R.id.etSpecialReq);
        etClientDept   = findViewById(R.id.etClientDept);
        etCustomFields = findViewById(R.id.etCustomFields);
        actvStatus     = findViewById(R.id.actvStatus);
    }

    /**
     * Configures the Status field as an exposed dropdown menu.
     * Defaults to "Active" when creating a new project to save user time.
     */
    private void setupStatusDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, STATUS_OPTIONS);
        actvStatus.setAdapter(adapter);

        // Only set default value if we are adding a new project
        if (!isEditMode) {
            actvStatus.setText(STATUS_OPTIONS[0], false);
        }
    }

    /**
     * Attaches DatePickerDialog triggers to both date fields.
     * Prevents users from typing invalid dates manually.
     */
    private void setupDatePickers() {
        // Trigger date picker when tapping the text area OR the calendar icon
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate, tilStartDate));
        tilStartDate.setEndIconOnClickListener(v -> showDatePicker(etStartDate, tilStartDate));

        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate, tilEndDate));
        tilEndDate.setEndIconOnClickListener(v -> showDatePicker(etEndDate, tilEndDate));
    }

    /**
     * Opens a native Android DatePickerDialog.
     * On confirmation, formats the date to "dd/MM/yyyy" and updates the UI.
     */
    private void showDatePicker(TextInputEditText targetField, TextInputLayout targetLayout) {
        Calendar cal = Calendar.getInstance(); // Get current date
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    // Month is 0-indexed in Java Calendar, so we add 1
                    targetField.setText(String.format("%02d/%02d/%04d", day, month + 1, year));
                    // Clear any previous validation errors since the user just picked a valid date
                    targetLayout.setError(null);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    /**
     * In EDIT mode, loads the existing project from the database and
     * populates every form field with its current values.
     */
    private void populateFormForEdit() {
        Project p = projectRepo.getProjectById(projectId);
        if (p == null) {
            Toast.makeText(this, "Error: project not found.", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if project doesn't exist
            return;
        }

        // Fill fields with data from SQLite
        etProjectCode.setText(p.getProjectCode());
        etName.setText(p.getName());
        etDescription.setText(p.getDescription());
        etStartDate.setText(p.getStartDate());
        etEndDate.setText(p.getEndDate());
        etManager.setText(p.getManager());
        actvStatus.setText(p.getStatus(), false);
        etBudget.setText(String.valueOf(p.getBudget()));

        // Only fill optional fields if they are not null
        if (p.getSpecialRequirements() != null) etSpecialReq.setText(p.getSpecialRequirements());
        if (p.getClientDepartment()    != null) etClientDept.setText(p.getClientDepartment());
        if (p.getCustomFields()        != null) etCustomFields.setText(p.getCustomFields());
    }

    //  SAVE WORKFLOW
    /**
     * Entry point for the Save button.
     * Step 1: Read all data.
     * Step 2: Validate data.
     * Step 3: Show confirmation dialog.
     */
    private void onSaveButtonClicked() {
        // Read all form values using a helper method
        String projectCode  = getText(etProjectCode);
        String name         = getText(etName);
        String description  = getText(etDescription);
        String startDate    = getText(etStartDate);
        String endDate      = getText(etEndDate);
        String manager      = getText(etManager);
        String status       = getText(actvStatus);
        String budgetStr    = getText(etBudget);
        String specialReq   = getText(etSpecialReq);
        String clientDept   = getText(etClientDept);
        String customFields = getText(etCustomFields);

        // Validate required fields. If false, stop the save process.
        if (!validateInputs(projectCode, name, description, startDate,
                endDate, manager, status, budgetStr)) {
            return;
        }

        double budget = Double.parseDouble(budgetStr);

        // Show confirmation dialog before committing to the database
        showConfirmationDialog(
                projectCode, name, description, startDate, endDate,
                manager, status, budget,
                specialReq.isEmpty()   ? null : specialReq,
                clientDept.isEmpty()   ? null : clientDept,
                customFields.isEmpty() ? null : customFields
        );
    }

    /**
     * Builds and displays an AlertDialog summarising all entered details.
     * This fulfills the strict coursework requirement to review details before saving.
     */
    private void showConfirmationDialog(
            String projectCode, String name, String description,
            String startDate, String endDate, String manager,
            String status, double budget,
            String specialReq, String clientDept, String customFields) {

        // Build a human-readable summary of all entered data
        StringBuilder summary = new StringBuilder();
        summary.append("Please review the project details below.\n\n");
        summary.append("Project Code:  ").append(projectCode).append("\n");
        summary.append("Name:          ").append(name).append("\n");
        summary.append("Description:   ").append(description).append("\n");
        summary.append("Start Date:    ").append(startDate).append("\n");
        summary.append("End Date:      ").append(endDate).append("\n");
        summary.append("Manager:       ").append(manager).append("\n");
        summary.append("Status:        ").append(status).append("\n");
        summary.append("Budget:        £").append(String.format("%,.2f", budget)).append("\n");

        if (specialReq   != null) summary.append("Special Req:   ").append(specialReq).append("\n");
        if (clientDept   != null) summary.append("Client/Dept:   ").append(clientDept).append("\n");
        if (customFields != null) summary.append("Custom Fields: ").append(customFields).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("Confirm Project Details")
                .setMessage(summary.toString())
                // "Confirm" — Call persistProject() to save to SQLite
                .setPositiveButton("Confirm", (dialog, which) ->
                        persistProject(projectCode, name, description, startDate, endDate,
                                manager, status, budget, specialReq, clientDept, customFields))
                // "Edit" — Just close the dialog, user stays on the screen with their data intact
                .setNegativeButton("Edit", (dialog, which) -> dialog.dismiss())
                .setCancelable(false) // Force user to click a button
                .show();
    }

    /**
     * Writes the confirmed project data to the database via the Repository.
     * Handles both ADD and EDIT modes, and catches database-level errors (like duplicates).
     */
    private void persistProject(
            String projectCode, String name, String description,
            String startDate, String endDate, String manager,
            String status, double budget,
            String specialReq, String clientDept, String customFields) {

        // Create a new Project object with the confirmed data
        Project project = new Project(projectCode, name, description, startDate,
                endDate, manager, status, budget, specialReq, clientDept, customFields);

        if (isEditMode) {
            project.setId(projectId); // Keep the same ID for updating
            int result = projectRepo.editProject(project);

            // Check Repository error codes
            if (result == -2) {
                // -2 indicates a validation rule failure in the Repository (e.g. duplicate name)
                tilProjectCode.setError("Project code already exists");
                tilName.setError("Project name already exists");
            } else if (result > 0) {
                Toast.makeText(this, "Project updated successfully.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // Tell the previous screen we succeeded
                finish();             // Close this screen
            } else {
                Toast.makeText(this, "Error: could not update project.", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Adding a new project
            long result = projectRepo.addProject(project);
            if (result == -2) {
                tilProjectCode.setError("Project code already exists");
                tilName.setError("Project name already exists");
            } else if (result > 0) {
                Toast.makeText(this, "Project saved successfully.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error: could not save project.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    //  VALIDATION
    /**
     * Validates all required fields in sequence.
     * Uses `til.setError()` to show inline red error messages.
     * * @return true if ALL fields are valid, false if ANY field fails.
     */
    private boolean validateInputs(String projectCode, String name, String description,
                                   String startDate, String endDate, String manager,
                                   String status, String budgetStr) {
        boolean valid = true;
        clearAllErrors(); // Reset previous errors first

        // Check empty fields
        if (TextUtils.isEmpty(projectCode)) {
            tilProjectCode.setError("Project code is required"); valid = false;
        }
        if (TextUtils.isEmpty(name)) {
            tilName.setError("Project name is required"); valid = false;
        }
        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("Description is required"); valid = false;
        }
        if (TextUtils.isEmpty(startDate)) {
            tilStartDate.setError("Start date is required"); valid = false;
        }
        if (TextUtils.isEmpty(endDate)) {
            tilEndDate.setError("End date is required"); valid = false;
        }
        if (TextUtils.isEmpty(manager)) {
            tilManager.setError("Manager name is required"); valid = false;
        }
        if (TextUtils.isEmpty(status)) {
            tilStatus.setError("Please select a status"); valid = false;
        }

        // Check budget is not empty and is a valid positive number
        if (TextUtils.isEmpty(budgetStr)) {
            tilBudget.setError("Budget is required"); valid = false;
        } else {
            try {
                double budget = Double.parseDouble(budgetStr);
                if (budget < 0) {
                    tilBudget.setError("Budget cannot be negative"); valid = false;
                }
            } catch (NumberFormatException e) {
                tilBudget.setError("Budget must be a valid number"); valid = false;
            }
        }
        return valid;
    }

    /** Helper to remove the red error messages from all input layouts. */
    private void clearAllErrors() {
        tilProjectCode.setError(null);
        tilName.setError(null);
        tilDescription.setError(null);
        tilStartDate.setError(null);
        tilEndDate.setError(null);
        tilManager.setError(null);
        tilStatus.setError(null);
        tilBudget.setError(null);
    }


    //  UTILITY
     /**
     * Safely extracts trimmed text from an EditText to prevent NullPointerExceptions.
     */
    private String getText(android.widget.TextView tv) {
        return (tv == null || tv.getText() == null) ? "" : tv.getText().toString().trim();
    }

    /** Handles the Toolbar back arrow to close this Activity without saving. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}