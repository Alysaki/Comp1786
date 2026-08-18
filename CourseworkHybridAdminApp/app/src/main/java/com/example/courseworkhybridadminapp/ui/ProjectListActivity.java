package com.example.courseworkhybridadminapp.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.FirebaseSyncManager;
import com.example.courseworkhybridadminapp.data.repository.ProjectRepository;
import com.example.courseworkhybridadminapp.model.Project;
import com.example.courseworkhybridadminapp.ui.manager.ProjectManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * ProjectListActivity acts as the main screen (Home) of the Admin App.
 * It displays a list of all projects stored in the local SQLite database,
 * handles user interactions (View, Edit, Delete), and triggers Cloud Synchronization.
 */
public class ProjectListActivity extends AppCompatActivity
        implements ProjectManager.OnProjectActionListener {

    // A unique request code used to identify the result when returning from AddProjectActivity
    private static final int REQUEST_ADD_EDIT = 100;

    // UI Components
    private RecyclerView        recyclerView;
    private TextView            tvEmpty;
    private ProjectManager      projectManager; // The adapter for the RecyclerView

    // Data Handlers
    private ProjectRepository   projectRepo;    // Handles local SQLite operations
    private FirebaseSyncManager syncManager;    // Handles Firebase Cloud synchronization

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_list);

        // Initialize data handlers
        projectRepo = new ProjectRepository(this);
        syncManager = new FirebaseSyncManager(this);

        // Set up the User Interface and load initial data
        initViews();
        setupRecyclerView();
        loadProjects();
    }

    /**
     * Binds XML layout views to Java objects and sets up basic click listeners.
     */
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recyclerViewProjects);
        tvEmpty      = findViewById(R.id.tvEmpty);

        // Set up the Floating Action Button (FAB) to open the Add Project screen
        FloatingActionButton fab = findViewById(R.id.fabAddProject);
        fab.setOnClickListener(v -> navigateToAddProject(null));
    }

    /**
     * Configures the RecyclerView with a vertical layout manager and attaches the custom adapter.
     */
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // 'this' is passed twice: one for Context, one for the OnProjectActionListener interface
        projectManager = new ProjectManager(this, null, this);
        recyclerView.setAdapter(projectManager);
    }

    /**
     * Fetches the latest list of projects from SQLite and updates the UI.
     * Manages the "Empty State" visibility if no projects exist.
     */
    private void loadProjects() {
        List<Project> list = projectRepo.getAllProjects();
        projectManager.updateData(list);

        // Show or hide the RecyclerView/Empty Text based on whether the list is empty
        recyclerView.setVisibility(list.isEmpty() ? View.GONE  : View.VISIBLE);
        tvEmpty.setVisibility(     list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    //  RECYCLERVIEW ITEM CLICK LISTENERS (From OnProjectActionListener)
    /**
     * Triggered when the user taps anywhere on a project card.
     * Navigates to the Detail screen, passing the selected project's ID.
     */
    @Override
    public void onItemClick(Project project) {
        Intent intent = new Intent(this, ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.getId());
        startActivity(intent);
    }

    /**
     * Triggered when the user taps the 'Edit' (pencil) icon on a project card.
     */
    @Override
    public void onEditClick(Project project) {
        navigateToAddProject(project);
    }

    /**
     * Triggered when the user taps the 'Delete' (trash bin) icon on a project card.
     * Shows a confirmation dialog before permanently removing data from SQLite.
     */
    @Override
    public void onDeleteClick(Project project) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Delete project \"" + project.getName() + "\"?\nAll related expenses will also be deleted automatically.")
                .setPositiveButton("Delete", (d, w) -> {
                    // Attempt to remove the project from the database
                    if (projectRepo.removeProject(project.getId())) {
                        Toast.makeText(this, "Project deleted successfully.", Toast.LENGTH_SHORT).show();
                        loadProjects(); // Refresh the list to remove the deleted item
                    } else {
                        Toast.makeText(this, "Error: Cannot delete project.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    //  NAVIGATION & RESULT HANDLING
    /**
     * Opens AddProjectActivity.
     * @param project If null, it opens in "Add" mode. If provided, it opens in "Edit" mode.
     */
    private void navigateToAddProject(Project project) {
        Intent intent = new Intent(this, AddProjectActivity.class);
        if (project != null) {
            intent.putExtra(AddProjectActivity.EXTRA_PROJECT_ID, project.getId());
        }
        // Use startActivityForResult to know when the user finishes adding/editing
        startActivityForResult(intent, REQUEST_ADD_EDIT);
    }

    /**
     * Called automatically when the AddProjectActivity finishes and returns to this screen.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // If the user successfully saved a project, reload the data to show the updates
        if (requestCode == REQUEST_ADD_EDIT && resultCode == RESULT_OK) {
            loadProjects();
        }
    }


    //  TOOLBAR MENU OPTIONS
    /**
     * Inflates the menu XML into the Toolbar (adds Search, Sync, and Reset icons).
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_project_list, menu);
        return true;
    }

    /**
     * Handles clicks on the Toolbar menu items.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        // Open the Advanced Search screen
        if (item.getItemId() == R.id.action_search) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        }

        // Trigger the Cloud Synchronization process (Phase 4 & 7)
        if (item.getItemId() == R.id.action_sync) {
            startSync();
            return true;
        }

        // Dangerous Action: Reset entire SQLite database
        if (item.getItemId() == R.id.action_reset_db) {
            new AlertDialog.Builder(this)
                    .setTitle("⚠️ Warning")
                    .setMessage("Are you sure you want to wipe all local data? This action cannot be undone.")
                    .setPositiveButton("Wipe All", (d, w) -> {
                        if (projectRepo.resetAllData()) {
                            Toast.makeText(this, "Database reset successful.", Toast.LENGTH_SHORT).show();
                            loadProjects(); // Refresh UI (will show empty state)
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    //  CLOUD SYNCHRONIZATION LOGIC
    private void startSync() {
        // Create and show a blocking loading dialog
        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setMessage("Synchronizing with Cloud...");
        progressDialog.setCancelable(false); // Prevent dismissing by tapping outside
        progressDialog.show();

        // Call the SyncManager to push pending records to Firestore
        syncManager.syncAll(new FirebaseSyncManager.SyncCallback() {

            @Override
            public void onSuccess(int projectsSynced, int expensesSynced) {
                // Dismiss loading dialog on the Main UI Thread
                progressDialog.dismiss();

                String msg = "Sync Completed Successfully!\n"
                        + projectsSynced + " project(s) and "
                        + expensesSynced + " expense(s) uploaded to Cloud.";

                new android.app.AlertDialog.Builder(ProjectListActivity.this)
                        .setTitle("✅ Success")
                        .setMessage(msg)
                        .setPositiveButton("OK", null)
                        .show();

                // Reload projects to clear any "Pending Upload" visual indicators
                loadProjects();
            }

            @Override
            public void onFailure(String errorMessage) {
                progressDialog.dismiss();
                new android.app.AlertDialog.Builder(ProjectListActivity.this)
                        .setTitle("❌ Sync Failed")
                        .setMessage(errorMessage)
                        .setPositiveButton("OK", null)
                        .show();
            }

            @Override
            public void onNoConnection() {
                progressDialog.dismiss();
                android.widget.Toast.makeText(
                        ProjectListActivity.this,
                        "No Internet connection. Please check your network and try again.",
                        android.widget.Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}