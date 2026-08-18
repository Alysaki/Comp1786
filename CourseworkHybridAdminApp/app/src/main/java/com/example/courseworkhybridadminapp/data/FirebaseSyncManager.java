package com.example.courseworkhybridadminapp.data;

import android.content.Context;
import android.util.Log;

import com.example.courseworkhybridadminapp.data.repository.ExpenseRepository;
import com.example.courseworkhybridadminapp.data.repository.ProjectRepository;
import com.example.courseworkhybridadminapp.model.Expense;
import com.example.courseworkhybridadminapp.model.Project;
import com.example.courseworkhybridadminapp.utils.NetworkUtils;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * FirebaseSyncManager coordinates two-way data synchronisation between the
 * local SQLite database and Firebase Firestore.
 *
 * Synchronisation strategy (Phase 4 & 7):
 * - Push: Only records with syncStatus == PENDING_UPLOAD are pushed to Cloud.
 * - Pull: Fetches expenses created by the User App (React Native) and saves them locally.
 *
 * Firestore structure:
 * projects/{projectId}                          ← project document
 * projects/{projectId}/expenses/{expenseId}     ← expense sub-document
 */
public class FirebaseSyncManager {

    private static final String TAG = "FirebaseSyncManager";

    // Firestore collection / sub-collection names
    private static final String COL_PROJECTS = "projects";
    private static final String COL_EXPENSES = "expenses";

    private final Context           context;
    private final FirebaseFirestore firestore;
    private final ProjectRepository projectRepo;
    private final ExpenseRepository expenseRepo;

    // =====================================================================
    //  CALLBACK INTERFACE
    // =====================================================================

    public interface SyncCallback {
        void onSuccess(int projectsSynced, int expensesSynced);
        void onFailure(String errorMessage);
        void onNoConnection();
    }

    // =====================================================================
    //  CONSTRUCTOR
    // =====================================================================

    public FirebaseSyncManager(Context context) {
        this.context     = context.getApplicationContext();
        this.firestore   = FirebaseFirestore.getInstance();
        this.projectRepo = new ProjectRepository(context);
        this.expenseRepo = new ExpenseRepository(context);
    }

    // =====================================================================
    //  PUSH API (Local → Cloud)
    // =====================================================================

    public void syncAll(SyncCallback callback) {
        if (!NetworkUtils.isConnected(context)) {
            Log.w(TAG, "syncAll: no internet connection.");
            callback.onNoConnection();
            return;
        }

        List<Project> pendingProjects = projectRepo.getPendingUploadProjects();
        List<Expense> pendingExpenses = expenseRepo.getAllPendingUploadExpenses();

        if (pendingProjects.isEmpty() && pendingExpenses.isEmpty()) {
            callback.onSuccess(0, 0);
            return;
        }

        pushProjects(pendingProjects, pendingExpenses, callback);
    }

    private void pushProjects(List<Project> projects, List<Expense> expenses, SyncCallback callback) {
        if (projects.isEmpty()) {
            pushExpenses(expenses, 0, callback);
            return;
        }

        WriteBatch batch = firestore.batch();

        for (Project project : projects) {
            String docId = String.valueOf(project.getId());
            batch.set(
                    firestore.collection(COL_PROJECTS).document(docId),
                    projectToMap(project)
            );
        }

        batch.commit()
                .addOnSuccessListener(unused -> {
                    for (Project project : projects) {
                        projectRepo.markProjectSynced(project.getId());
                    }
                    pushExpenses(expenses, projects.size(), callback);
                })
                .addOnFailureListener(e -> callback.onFailure("Failed to sync projects: " + e.getMessage()));
    }

    private void pushExpenses(List<Expense> expenses, int projectsSynced, SyncCallback callback) {
        if (expenses.isEmpty()) {
            callback.onSuccess(projectsSynced, 0);
            return;
        }

        WriteBatch batch = firestore.batch();

        for (Expense expense : expenses) {
            String projectDocId = String.valueOf(expense.getProjectId());
            // If the expense has a cloudId, use it to update the same document.
            // Otherwise, use its local SQLite ID.
            String expenseDocId = (expense.getCloudId() != null) ? expense.getCloudId() : String.valueOf(expense.getId());

            batch.set(
                    firestore.collection(COL_PROJECTS)
                            .document(projectDocId)
                            .collection(COL_EXPENSES)
                            .document(expenseDocId),
                    expenseToMap(expense)
            );
        }

        batch.commit()
                .addOnSuccessListener(unused -> {
                    for (Expense expense : expenses) {
                        expenseRepo.markExpenseSynced(expense.getId());
                    }
                    callback.onSuccess(projectsSynced, expenses.size());
                })
                .addOnFailureListener(e -> callback.onFailure("Failed to sync expenses: " + e.getMessage()));
    }

    // =====================================================================
    //  PULL API (Cloud → Local) - Phase 7
    // =====================================================================

    /**
     * Pulls expenses for a specific project from Firestore.
     * Only auto-generated UUID documents (created by User App) are processed.
     */
    public void pullExpensesForProject(int projectId, SyncCallback callback) {
        if (!NetworkUtils.isConnected(context)) {
            callback.onNoConnection();
            return;
        }

        String projectDocId = String.valueOf(projectId);

        firestore.collection(COL_PROJECTS)
                .document(projectDocId)
                .collection(COL_EXPENSES)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int newExpensesCount = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String docId = doc.getId();

                        // SKIP: If document ID is numeric, it was created by Admin App
                        // and is already stored in the local SQLite database.
                        if (docId.matches("\\d+")) {
                            continue;
                        }

                        // PROCESS: It's a UUID from User App. Check if we already pulled it.
                        if (!expenseRepo.doesExpenseExistByCloudId(docId)) {
                            // Extract data safely
                            String title = doc.getString("title");
                            Double amount = doc.getDouble("amount");
                            String date = doc.getString("date");
                            String currency = doc.getString("currency");
                            String expenseType = doc.getString("expenseType");
                            String paymentMethod = doc.getString("paymentMethod");
                            String claimant = doc.getString("claimant");
                            String paymentStatus = doc.getString("paymentStatus");
                            String description = doc.getString("description");
                            String location = doc.getString("location");

                            // Prevent NullPointerExceptions
                            if (title == null) title = "Unknown Expense";
                            if (amount == null) amount = 0.0;
                            if (date == null) date = "01/01/2025";

                            // Create new Expense object
                            Expense newExpense = new Expense(
                                    projectId, title, amount, currency, expenseType, date,
                                    paymentMethod, claimant, paymentStatus, description, location, null
                            );

                            // Mark as synced and link to Cloud ID
                            newExpense.setCloudId(docId);
                            newExpense.setSyncStatus(Expense.SYNC_SYNCED);

                            // Save to SQLite
                            expenseRepo.addExpense(newExpense);
                            newExpensesCount++;
                        }
                    }

                    // Success callback
                    callback.onSuccess(0, newExpensesCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Pull Expenses failed", e);
                    callback.onFailure(e.getMessage());
                });
    }

    // =====================================================================
    //  SERIALISATION — MODEL TO FIRESTORE MAP
    // =====================================================================

    private Map<String, Object> projectToMap(Project project) {
        Map<String, Object> map = new HashMap<>();
        map.put("id",                  project.getId());
        map.put("projectCode",         project.getProjectCode());
        map.put("name",                project.getName());
        map.put("description",         project.getDescription());
        map.put("startDate",           project.getStartDate());
        map.put("endDate",             project.getEndDate());
        map.put("manager",             project.getManager());
        map.put("status",              project.getStatus());
        map.put("budget",              project.getBudget());
        map.put("specialRequirements", project.getSpecialRequirements());
        map.put("clientDepartment",    project.getClientDepartment());
        map.put("customFields",        project.getCustomFields());
        map.put("lastUpdated",         project.getLastUpdated());
        return map;
    }

    private Map<String, Object> expenseToMap(Expense expense) {
        Map<String, Object> map = new HashMap<>();
        map.put("id",            expense.getId());
        map.put("projectId",     expense.getProjectId());
        map.put("title",         expense.getTitle());
        map.put("amount",        expense.getAmount());
        map.put("currency",      expense.getCurrency());
        map.put("expenseType",   expense.getExpenseType());
        map.put("date",          expense.getDate());
        map.put("paymentMethod", expense.getPaymentMethod());
        map.put("claimant",      expense.getClaimant());
        map.put("paymentStatus", expense.getPaymentStatus());
        map.put("description",   expense.getDescription());
        map.put("location",      expense.getLocation());
        map.put("lastUpdated",   expense.getLastUpdated());
        return map;
    }
}