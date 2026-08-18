package com.example.courseworkhybridadminapp.data.repository;

import android.content.Context;
import android.util.Log;

import com.example.courseworkhybridadminapp.data.DatabaseHelper;
import com.example.courseworkhybridadminapp.model.Project;

import java.util.List;

/**
 * ProjectRepository acts as the single source of truth for Project data.
 *
 * This layer sits between the UI and the DatabaseHelper, enforcing
 * business rules (e.g., duplicate name/code checks) so that Activities
 * remain free of data-access logic.
 *
 * Return codes used by add/edit methods:
 *   > 0   : success (value is the new row ID or rows affected)
 *   -1    : generic database error
 *   -2    : business rule violation (duplicate project name or code)
 */
public class ProjectRepository {

    private static final String TAG = "ProjectRepository";
    private final DatabaseHelper dbHelper;

    public ProjectRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }


    //  WRITE OPERATIONS

    /**
     * Validates and inserts a new project.
     *
     * Business rules checked before insertion:
     *   1. Project name must not duplicate an existing project's name.
     *   2. Project code must not duplicate an existing project's code.
     *
     * @param project Project to insert (id field is ignored).
     * @return New row ID on success, -2 if a duplicate is detected, -1 on DB error.
     */
    public long addProject(Project project) {
        try {
            if (isNameDuplicate(project.getName(), -1)) {
                Log.w(TAG, "addProject: duplicate name '" + project.getName() + "'");
                return -2;
            }
            if (isCodeDuplicate(project.getProjectCode(), -1)) {
                Log.w(TAG, "addProject: duplicate code '" + project.getProjectCode() + "'");
                return -2;
            }
            return dbHelper.insertProject(project);
        } catch (Exception e) {
            Log.e(TAG, "addProject error: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Validates and updates an existing project.
     *
     * Duplicate checks exclude the project being edited (identified by its id),
     * so a project may keep its own name/code without triggering a conflict.
     *
     * @param project Project with updated values (must have a valid id).
     * @return Rows updated on success, -2 on duplicate, 0 on DB error.
     */
    public int editProject(Project project) {
        try {
            if (isNameDuplicate(project.getName(), project.getId())) return -2;
            if (isCodeDuplicate(project.getProjectCode(), project.getId())) return -2;
            return dbHelper.updateProject(project);
        } catch (Exception e) {
            Log.e(TAG, "editProject error: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Deletes a project and all its associated expenses (via CASCADE).
     *
     * @param projectId SQLite ID of the project to delete.
     * @return true if deletion succeeded.
     */
    public boolean removeProject(int projectId) {
        try {
            return dbHelper.deleteProject(projectId);
        } catch (Exception e) {
            Log.e(TAG, "removeProject error: " + e.getMessage());
            return false;
        }
    }

    /** Drops all tables and recreates the schema, erasing all data. */
    public boolean resetAllData() {
        return dbHelper.resetDatabase();
    }


    //  READ OPERATIONS
    /** Returns all projects sorted alphabetically by name. */
    public List<Project> getAllProjects() {
        return dbHelper.getAllProjects();
    }

    /** Returns a single project by its SQLite ID, or null if not found. */
    public Project getProjectById(int id) {
        return dbHelper.getProjectById(id);
    }

    /**
     * Searches for projects matching a keyword and/or filter criteria.
     * Any null or empty parameter is treated as "no constraint" for that field.
     */
    public List<Project> searchAdvanced(String keyword, String status,
                                        String manager, String dateFrom, String dateTo) {
        return dbHelper.searchProjectsAdvanced(
                nullIfEmpty(keyword),
                nullIfEmpty(status),
                nullIfEmpty(manager),
                nullIfEmpty(dateFrom),
                nullIfEmpty(dateTo)
        );
    }

    /** Convenience method: keyword-only search across name and description. */
    public List<Project> searchBasic(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllProjects();
        return dbHelper.searchProjectsAdvanced(keyword.trim(), null, null, null, null);
    }


    //  SYNC HELPERS — used by FirebaseSyncManager
    /** Returns all projects that have not yet been pushed to Firebase. */
    public List<Project> getPendingUploadProjects() {
        return dbHelper.getProjectsBySyncStatus(Project.SYNC_PENDING_UPLOAD);
    }

    /** Marks a project as successfully synchronised with Firebase. */
    public void markProjectSynced(int projectId) {
        dbHelper.markProjectSynced(projectId);
    }


    //  PRIVATE BUSINESS RULE HELPERS
    /**
     * Returns true if another project (excluding the one with excludeId)
     * already has the given name (case-insensitive comparison).
     */
    private boolean isNameDuplicate(String name, int excludeId) {
        for (Project p : dbHelper.getAllProjects()) {
            if (p.getId() == excludeId) continue;
            if (p.getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    /**
     * Returns true if another project (excluding the one with excludeId)
     * already uses the given project code (case-insensitive comparison).
     */
    private boolean isCodeDuplicate(String code, int excludeId) {
        if (code == null || code.trim().isEmpty()) return false;
        for (Project p : dbHelper.getAllProjects()) {
            if (p.getId() == excludeId) continue;
            if (p.getProjectCode() != null
                    && p.getProjectCode().equalsIgnoreCase(code)) return true;
        }
        return false;
    }

    /** Converts an empty or whitespace-only string to null. */
    private String nullIfEmpty(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}